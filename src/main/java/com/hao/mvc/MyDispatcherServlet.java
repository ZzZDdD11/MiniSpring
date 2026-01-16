package com.hao.mvc;

import com.hao.annotation.MyController;
import com.hao.annotation.MyRequestMapping;
import com.hao.annotation.MyRequestParam;
import com.hao.ioc.MyApplicationContext;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * 浏览器发请求 → MyDispatcherServlet接收 → 从映射表找对应方法 → 从MyApplicationContext拿Controller实例 → 反射调用方法 → 返回结果
 */
public class MyDispatcherServlet {

    // 存储「请求路径 → Controller方法」的映射关系
    private Map<String, HandlerMethod> handlerMapping = new HashMap<>();


    // ✔ 阶段 1：【初始化阶段】—— 启动时执行一次，加载「请求路径 ↔ Controller 方法」的映射关系
    public MyDispatcherServlet() throws InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        // 扫描controller包，找到所有Controller
        MyApplicationContext context = new MyApplicationContext("com/hao/controller");
        Collection<Object> allBeans = context.getAllBeans();

        for(Object bean : allBeans){
            if(bean.getClass().isAnnotationPresent(MyController.class)){// 从所有的bean中找出带有Mycontroller注解的实例
                // 获取Controller类上的跟路径
                // 1. 获取类上的@MyRequestMapping注解
                MyRequestMapping requestMapping = bean.getClass().getAnnotation(MyRequestMapping.class);
                // 2. 获取前缀路径（如果类上没有注解，默认为空字符串）
                String basePath = "";
                if(requestMapping != null){
                    basePath = requestMapping.value();
                }
                // 3. 处理路径格式：确保basePath不以'/'结尾（方便后续拼接）
                // 比如："/user/" → "/user"
                if(basePath.endsWith("/")){
                    basePath = basePath.substring(0, basePath.length() - 1);
                }
                // 遍历每个Controller的每个方法，拼接根路径，存储每个路径对应的每个方法
                for(Method method : bean.getClass().getDeclaredMethods()){
                    // 1. 获取方法上的@MyRequestMapping注解
                    MyRequestMapping methodAnnotation = method.getAnnotation(MyRequestMapping.class);
                    // 2. 如果方法上没有注解，跳过（不是请求处理方法）
                    if(methodAnnotation == null){
                        continue;
                    }
                    // 3. 获取方法上的路径
                    String methodPath = methodAnnotation.value();
                    // 4. 确保methodPath以'/'开头
                    if(!methodPath.startsWith("/")){
                        methodPath = "/" + methodPath;
                    }
                    // 5. 拼接完整路径
                    String fullPath = basePath + methodPath;
                    // 6. 去掉结尾的'/'（如果有）
                    if(fullPath.endsWith("/")){
                        fullPath = fullPath.substring(0, fullPath.length() - 1);
                    }
                    // 把每个路径对应的每个方法存储在存入映射表里
                    // 7. 创建HandlerMethod对象
                    HandlerMethod handlerMethod = new HandlerMethod(bean, method);
                    // 8. 存入映射表
                    handlerMapping.put(fullPath, handlerMethod);
                }
            }
        }



    }

    // ✔ 阶段 2：【运行阶段】—— 接收 HTTP 请求，分发执行，返回结果
    public void doDispatch(HttpServletRequest request, HttpServletResponse response) {
        try {
            // 1. 获取请求的URI路径（如 /user/get）
            String uri = request.getRequestURI();
            // 2. 从映射表中找到对应的HandlerMethod
            HandlerMethod handlerMethod = handlerMapping.get(uri);
            // 3. 如果找不到对应的处理方法，返回404
            if(handlerMethod == null){
                response.setStatus(404);  // 设置HTTP状态码为404
                response.setContentType("text/html;charset=UTF-8");
                response.getWriter().write("404 Not Found: " + uri);
                return;  // 结束方法执行
            }
            // 4. 获取Controller方法对象
            Method method = handlerMethod.getMethod();
            // 5. 解析请求参数，根据@MyRequestParam注解给方法参数赋值
            Parameter[] parameters = method.getParameters();  // 获取方法的所有参数
            Object[] args = new Object[parameters.length];    // 创建参数数组，用于存储参数值
            
            // 遍历每个方法参数
            for(int i = 0; i < parameters.length; i++){
                Parameter parameter = parameters[i];
                
                // 判断每个参数上是否有@MyRequestParam注解
                if(parameter.isAnnotationPresent(MyRequestParam.class)){
                    // 获取注解对象
                    MyRequestParam annotation = parameter.getAnnotation(MyRequestParam.class);
                    // 获取注解中指定的参数名（如 "id"）
                    String paramName = annotation.value();
                    // 从HTTP请求中获取对应的参数值
                    String paramValue = request.getParameter(paramName);
                    // 将参数值存入参数数组
                    args[i] = paramValue;
                }
            }
            
            // 6. 通过反射调用Controller的对应方法，传入参数，得到返回结果
            Object controller = handlerMethod.getController();  // 获取Controller实例
            Object result = method.invoke(controller, args);    // 反射调用方法
            
            // 7. 把返回结果写入HTTP响应，返回给前端
            response.setContentType("text/html;charset=UTF-8");  // 设置响应类型
            response.getWriter().write(result.toString());       // 写入响应结果
            
        } catch (Exception e) {
            // 异常处理：返回500错误
            try {
                response.setStatus(500);
                response.setContentType("text/html;charset=UTF-8");
                response.getWriter().write("500 Internal Server Error: " + e.getMessage());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

}
