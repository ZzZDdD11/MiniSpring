package com.hao.mvc;

import java.lang.reflect.Method;

/**
 * 封装Controller实例和对应的方法
 * 用于存储"请求路径 → Controller方法"的映射关系
 */
public class HandlerMethod {
    // Controller实例（如 UserController对象）
    private Object controller;
    
    // Controller中的方法（如 getUser方法）
    private Method method;
    
    public HandlerMethod(Object controller, Method method) {
        this.controller = controller;
        this.method = method;
    }
    
    public Object getController() {
        return controller;
    }
    
    public Method getMethod() {
        return method;
    }
    
    @Override
    public String toString() {
        return "HandlerMethod{" +
                "controller=" + controller.getClass().getSimpleName() +
                ", method=" + method.getName() +
                '}';
    }
}
