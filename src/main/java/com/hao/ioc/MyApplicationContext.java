package com.hao.ioc;

import com.hao.annotation.MyAutowired;
import com.hao.annotation.MyScope;
import com.hao.annotation.aop.MyAround;
import com.hao.annotation.aop.MyAspect;
import com.hao.aop.MyAopBeanPostProcessor;
import com.hao.aop.MyBeanPostProcessor;
import com.hao.aop.ObjectFactory;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 根据扫描到的带有注解的类，
 * 对他们进行创建、销毁等管理操作
 */
public class MyApplicationContext {
    //初始化 BeanScanner，调用扫描方法，拿到所有合法的 Bean 的 Class 集合；
    private final MyBeanScanner myBeanScanner = new MyBeanScanner();
    // Bean的定义注册表，记录所有Bean的元信息，存储内容：key = Bean名称，value = Bean对应的Class对象；
    private final ConcurrentHashMap<String, Class<?>> beanDefinitionMap = new ConcurrentHashMap<>();
    //  单例 Bean 池 ，key = Bean名称，value = Bean的单例实例对象；
    private final ConcurrentHashMap<String, Object> singletonObjects = new ConcurrentHashMap<>();
    // 存储早起的 单例Bean，尚未注入依赖，避免出现循环依赖
    private final ConcurrentHashMap<String,Object> earlySingletonObjects = new ConcurrentHashMap<>();
    // 后置处理器
    private final List<MyBeanPostProcessor> beanPostProcessors = new ArrayList<>();
    /**
     * 三级缓存：singletonFactories 【工厂池】 核心 ✔ 解决AOP循环依赖的灵魂！
     * 存储：「Bean名称 → Bean的工厂对象(ObjectFactory)」，工厂的作用是：按需生成「代理对象」
     * 特点：懒加载，只有在「遇到循环依赖」时，才会调用工厂生成代理对象，无循环依赖则永不调用
     */
    private final ConcurrentHashMap<String, ObjectFactory<?>> singletonFactories = new ConcurrentHashMap<>();
    // 切面相关的成员变量
    private Object aspectObj;
    private Method aroundMethod;

    public MyApplicationContext(String packagePath) throws InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        // 1.调用扫描方法，拿到所有合法的 Bean 的 Class 集合；
        myBeanScanner.scan(packagePath);
        Set<Class<?>> beanClassSet = myBeanScanner.getBeanClassSet();
        // 2. 进行注册Bean定义，记录「Bean 名称 ↔ Class 对象」的映射关系；
        registerBeanDefinitions(beanClassSet);
        // 3.扫描切面类，找到环绕通知方法
        scanAspectAndRegisterPostProcessor(beanClassSet);
        // 4.实例化单例
        instantiateSingletonBeans();

    }

    //对所有单例 Bean，在容器启动时一次性创建实例，并存入容器的单例池；
    //对所有原型 Bean，不提前创建，只记录定义，等调用getBean()时再创建；
    //对外提供getBean()方法，根据 Bean 名称 / 类型，返回对应的 Bean 实例（区分单例 / 原型）。

    /**
     * 进行Bean注册
     * @param beanClassSet
     */
    private void registerBeanDefinitions(Set<Class<?>> beanClassSet){
        // 2. 对扫描到的每一个 Bean 类，注册 Bean 定义：给 Bean 分配唯一名称，记录「Bean 名称 ↔ Class 对象」的映射关系；
        for(Class<?> bean : beanClassSet){
            // 获取bean名称
            String beanName = generateBeanName(bean);  // "test1"
            // 建议映射关系
            beanDefinitionMap.putIfAbsent(beanName, bean);
        }
    }
    /**
     * 获取bean名称,头字母变小
     * @param clazz
     * @return
     */
    private String generateBeanName(Class<?> clazz) {
        String simpleName = clazz.getSimpleName();
        return Character.toLowerCase(simpleName.charAt(0)) + simpleName.substring(1);
    }

    /**
     * 初始化所有单例Bean（使用三级缓存解决循环依赖）
     */
    private void instantiateSingletonBeans() throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException {
        // 逐个创建Bean
        for(Map.Entry<String,Class<?>> entry : beanDefinitionMap.entrySet()){
            String beanName = entry.getKey();
            String beanScope = getBeanScope(entry.getValue());
            
            if("singleton".equals(beanScope)){
                // 调用getBean创建Bean（会自动处理三级缓存和循环依赖）
                getBean(beanName);
            }
        }
    }

    /**
     * 获取当前 Bean 的作用域，返回singleton或prototype；
     * @param clazz
     * @return
     */
    private String getBeanScope(Class<?> clazz){
        // 核心逻辑：
        //判断当前类上是否有@MyScope注解；
        //如果有 → 取注解的value()属性，返回这个值；
        //如果没有 → 返回默认值 singleton；

        MyScope myScopeAnnotation = clazz.getAnnotation(MyScope.class);
        if(myScopeAnnotation != null){
            return myScopeAnnotation.value();
        }
        return "singleton";
    }

    /**
     * 应用所有后置处理器
     * @param bean
     * @param beanName
     * @return
     */
    private Object applyBeanPostProcessors(Object bean, String beanName) {
        Object result = bean;
        for (MyBeanPostProcessor processor : beanPostProcessors) {
            result = processor.postProcessAfterInitialization(result, beanName);
        }
        return result;
    }

    /**
     * 获取Bean的核心逻辑（三级缓存 + 循环依赖处理）
     * @param beanName
     * @return
     */
    private Object doGetBean(String beanName) throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException {
        // 1️⃣ 从一级缓存获取（成品Bean）
        Object bean = singletonObjects.get(beanName);
        if(bean != null){
            System.out.println("  ✓ 从一级缓存获取: " + beanName);
            return bean;
        }
        
        // 2️⃣ 从二级缓存获取（早期Bean，可能是代理对象）
        bean = earlySingletonObjects.get(beanName);
        if(bean != null){
            System.out.println("  ✓ 从二级缓存获取: " + beanName);
            return bean;
        }
        
        // 3️⃣ 从三级缓存获取（Bean工厂）
        ObjectFactory<?> factory = singletonFactories.get(beanName);
        if(factory != null){
            try {
                // 调用工厂创建早期Bean（可能是代理对象）
                bean = factory.getObject();
                System.out.println("🔄 [循环依赖] 从三级缓存提前创建Bean: " + beanName);
                // 放入二级缓存
                earlySingletonObjects.put(beanName, bean);
                // 从三级缓存移除
                singletonFactories.remove(beanName);
                return bean;
            } catch (Exception e) {
                throw new RuntimeException("创建早期Bean失败: " + beanName, e);
            }
        }
        
        // 4️⃣ Bean不存在，需要创建
        if(!beanDefinitionMap.containsKey(beanName)){
            throw new RuntimeException("Bean不存在: " + beanName);
        }
        
        // 5️⃣ 创建新Bean
        Class<?> beanClass = beanDefinitionMap.get(beanName);
        String beanScope = getBeanScope(beanClass);
        
        if("singleton".equals(beanScope)){
            // 单例：调用createBean创建
            return createBean(beanName);
        } else {
            // 原型：每次都创建新实例
            return beanClass.getDeclaredConstructor().newInstance();
        }
    }
    
    /**
     * 创建Bean的完整流程（核心方法）
     */
    private Object createBean(String beanName) throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException {
        Class<?> beanClass = beanDefinitionMap.get(beanName);
        
        System.out.println("📦 [创建Bean] 开始创建: " + beanName);
        
        // 1️⃣ 实例化
        Object instance = beanClass.getDeclaredConstructor().newInstance();
        System.out.println("  ✓ 实例化完成");
        
        // 2️⃣ 放入三级缓存（关键！提前暴露Bean工厂）
        // 使用final变量避免Lambda闭包陷阱
        final Object finalInstance = instance;
        final String finalBeanName = beanName;
        
        singletonFactories.put(beanName, () -> {
            // 这个工厂函数只有在发生循环依赖时才会被调用
            System.out.println("  🏭 [工厂调用] 为循环依赖提前创建代理: " + beanName);
            return getEarlyBeanReference(finalInstance, finalBeanName);
        });
        System.out.println("  ✓ 放入三级缓存");
        
        // 3️⃣ 依赖注入
        autowireDependencies(instance);
        System.out.println("  ✓ 依赖注入完成");
        
        // 4️⃣ 初始化（应用BeanPostProcessor）
        Object exposedObject = instance;
        
        // 检查是否已经从三级缓存提前暴露（发生了循环依赖）
        if (earlySingletonObjects.containsKey(beanName)) {
            // 已经提前暴露了，使用提前暴露的对象（可能是代理对象）
            exposedObject = earlySingletonObjects.get(beanName);
            System.out.println("  ⚠️  检测到循环依赖，使用提前暴露的Bean");
        } else {
            // 没有循环依赖，正常创建代理
            exposedObject = applyBeanPostProcessors(instance, beanName);
            System.out.println("  ✓ 后置处理完成");
        }
        
        // 5️⃣ 放入一级缓存
        singletonObjects.put(beanName, exposedObject);
        System.out.println("  ✓ 放入一级缓存");
        
        // 6️⃣ 清理二级和三级缓存
        earlySingletonObjects.remove(beanName);
        singletonFactories.remove(beanName);
        
        System.out.println("✅ [创建完成] " + beanName);
        return exposedObject;
    }
    
    /**
     * 提前创建代理对象（用于解决循环依赖）
     */
    private Object getEarlyBeanReference(Object bean, String beanName) {
        Object exposedObject = bean;
        
        // 应用所有BeanPostProcessor，创建代理
        for (MyBeanPostProcessor processor : beanPostProcessors) {
            exposedObject = processor.postProcessAfterInitialization(exposedObject, beanName);
        }
        
        return exposedObject;
    }

    /**
     * 扫描切面类的方法
      */
    private void scanAspectAndRegisterPostProcessor(Set<Class<?>> beanClassSet) {
        for(Class<?> clazz : beanClassSet){
            if(clazz.isAnnotationPresent(MyAspect.class)){
                try {
                    // 创建切面实例
                    Object aspectObj = clazz.getDeclaredConstructor().newInstance();
                    // 找到 @MyAround 方法
                    for(Method method : clazz.getDeclaredMethods()){
                        if(method.isAnnotationPresent(MyAround.class)){
                            //关键：创建后置处理器并注册
                            MyAopBeanPostProcessor aopBeanPostProcessor = new MyAopBeanPostProcessor(aspectObj, method);
                            beanPostProcessors.add(aopBeanPostProcessor);
                            return;
                        }
                    }
                } catch (Exception e) {
                    throw new RuntimeException("创建切面失败: " + clazz.getName(), e);
                }
            }
        }
    }

    /**
     * 依赖注入的核心方法
     */
    private void autowireDependencies(Object instance) throws InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        // 1. 获取当前实例的Class对象
        Class<?> clazz = instance.getClass();
        // 2. 遍历所有字段（包括私有字段）
        Field[] fields = clazz.getDeclaredFields();
        for (Field field : fields) {
            // 3. 判断字段是否有@MyAutowired注解
            if (field.isAnnotationPresent(MyAutowired.class)) {
                MyAutowired autowired = field.getAnnotation(MyAutowired.class);
                // 4. 获取字段的类型（Class对象（运行时的元信息））（比如 UserService.class）
                Class<?> fieldType = field.getType();
                // 5. 从容器中获取该类型的Bean实例，若没有就创建
                Object dependency = getBean(fieldType);
                // 6. 处理required属性
                if (dependency == null && autowired.required()) {
                    throw new RuntimeException("无法找到 " + fieldType.getName() + " 类型的Bean");
                }
                // 7. 突破私有字段访问限制
                field.setAccessible(true);
                // 8. 给字段赋值
                try {
                    field.set(instance, dependency);
                } catch (IllegalAccessException e) {
                    throw new RuntimeException("依赖注入失败", e);
                }
            }
        }
    }


    /**
     * 对外提供的获取Bean方法（按名称获取）
     * @param beanName
     * @return
     */
    public Object getBean(String beanName) throws InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        return doGetBean(beanName);
    }
    

    /**
     * 对外提供的获取Bean方法（按类型获取）
     * @param clazz
     * @return
     */
    public <T> T getBean(Class<T> clazz) throws InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        String beanName = generateBeanName(clazz);
        return (T) doGetBean(beanName);
    }

        /**
     * 对外提供的获取所有Bean的方法
     * @param
     * @return
     */
    public Collection<Object> getAllBeans() throws InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        return singletonObjects.values();
    }
}
