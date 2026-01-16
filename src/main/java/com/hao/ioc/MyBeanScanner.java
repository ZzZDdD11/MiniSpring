package com.hao.ioc;

import com.hao.annotation.MyComponent;

import java.io.File;
import java.lang.annotation.Annotation;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;

/**
 * 扫描包，找到注解标记的类，以便进行Bean创建
 */
public class MyBeanScanner {
    // 输入：开发者指定的基础包路径（如 com.myspring.demo）
    // 输出：一个存储符合条件的 Class 对象的集合（Set<Class<?>>）
    // 核心：存储扫描到的所有合法Bean的Class对象

    private final Set<Class<?>> beanClassSet = new HashSet<>();
    // ====================== 对外核心入口方法 ======================

    public void scan(String basePackage)  {
        try{
            // 1.路径转换
            // 把包名的 . 替换成 /（如 com.myspring.demo → com/myspring/demo），因为类加载器读取资源时用的是文件路径格式。
            String packagePath = convertPackageToPath(basePackage);
            // 2.获取线程上下文类加载器，通过类加载器获取资源
            ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
            // 3.通过加载器来读取指定路径下的所有资源
            Enumeration<URL> resources = classLoader.getResources(packagePath);
            // 4. 遍历资源，递归扫描
            traverseResources(resources, basePackage);

        } catch(Exception e){
            throw new RuntimeException("Bean扫描失败！包路径：" + basePackage, e);
        }

    }
    // ====================== 对外提供扫描结果 ======================
    public Set<Class<?>> getBeanClassSet() {
        return beanClassSet;
    }


    // 3.过滤 Bean 类
    // 4.收集结果

    private String convertPackageToPath(String basePackage){
        return basePackage.replace('.','/');
    }



    /**
     * 步骤2：遍历资源，递归处理文件/目录（核心扫描逻辑，你卡壳的地方）
     * @param resources 类加载器读取到的包下所有资源URL
     * @param basePackage 当前要扫描的包路径（如com.myspring.demo）
     */
    private void traverseResources(Enumeration<URL> resources, String basePackage) throws Exception {
        // 1. 遍历Enumeration枚举中的每一个资源URL
        while (resources.hasMoreElements()) {
            URL resourceUrl = resources.nextElement();
            // 2. 核心转换：把URL地址 转为 Java的File文件对象，才能判断是文件/目录
            File file = new File(resourceUrl.toURI());

            // 3. 判断当前File是【目录】还是【文件】
            if (file.isDirectory()) {
                // ====== 情况1：是目录 → 说明是【子包】，遍历目录下的所有文件和子目录 ======
                scanDirectory(file, basePackage);

            } else {
                // ====== 情况2：是文件 → 判断是否是我们需要的.class文件 ======
                String fileName = file.getName();
                // 只处理 .class 结尾的文件，其他文件（如配置文件）直接跳过
                if (fileName.endsWith(".class")) {
                    // 加载当前.class文件为Class对象
                    Class<?> clazz = loadClass(basePackage, file);
                    // 筛选是否是合法的Bean类，如果是 → 加入集合
                    if (isLegalBeanClass(clazz)) {
                        beanClassSet.add(clazz);
                    }
                }
            }
        }
    }
    /**
     * 步骤3：处理单个.class文件，加载为Class对象（配套方法，必须实现）
     * @param basePackage 当前包路径
     * @param classFile .class文件对象
     */
    private Class<?> loadClass(String basePackage, File classFile) throws ClassNotFoundException {
        // 1. 获取.class文件名 比如 UserService.class → 截取为 UserService
        String className = classFile.getName().replace(".class", "");
        // 2. 拼接【类的全限定名】 比如 com.myspring.demo + . + UserService → com.myspring.demo.UserService
        String fullClassName = basePackage + "." + className;
        // 3. 核心：通过全限定名，加载类为Class对象，后续反射操作都靠它
        return Class.forName(fullClassName);
    }

    /**
     * 步骤4：核心筛选：判断是否是合法的Bean类
     */
    private boolean isLegalBeanClass(Class<?> clazz) {
        // 条件1：不是接口、不是抽象类、不是枚举、不是注解、不是数组 → 必须是可实例化的普通类
        boolean isNormalClass = !clazz.isInterface()
                && !Modifier.isAbstract(clazz.getModifiers())
                && !clazz.isEnum()
                && !clazz.isAnnotation()
                && !clazz.isArray();
        if (!isNormalClass) {
            return false;
        }
        // 条件2：有@MyComponent注解 或 其派生注解
        return hasComponentAnnotation(clazz);
    }

    /**
     * 步骤5：注解校验核心方法：判断类上是否有@Component相关注解
     */
    private boolean hasComponentAnnotation(Class<?> clazz) {
        // 1. 优先判断：类上是否直接标注了@MyComponent
        if (clazz.isAnnotationPresent(MyComponent.class)) {
            return true;
        }
        // 2. 遍历类上的所有注解，判断是否是派生注解（如@MyService）
        Annotation[] annotations = clazz.getAnnotations();
        for (Annotation annotation : annotations) {
            // 判断「注解本身」是否标注了@MyComponent → 派生注解的核心判断逻辑
            if (annotation.annotationType().isAnnotationPresent(MyComponent.class)) {
                return true;
            }
        }
        // 3. 都没有 → 不是Bean类
        return false;
    }
    // 新增方法：递归扫描目录
    private void scanDirectory(File dir, String basePackage) throws Exception {
        File[] files = dir.listFiles();
        if (files == null) return;

        for (File file : files) {
            if (file.isDirectory()) {
                // 子目录 → 递归
                String subPackage = basePackage + "." + file.getName();
                scanDirectory(file, subPackage);
            } else if (file.getName().endsWith(".class")) {
                // .class 文件 → 加载并判断
                Class<?> clazz = loadClass(basePackage, file);
                if (isLegalBeanClass(clazz)) {
                    beanClassSet.add(clazz);
                }
            }
        }
    }

}
