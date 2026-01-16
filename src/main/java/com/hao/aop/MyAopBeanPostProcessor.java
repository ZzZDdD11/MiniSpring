package com.hao.aop;

import com.hao.annotation.aop.MyAspect;
import com.hao.utils.jdkProxyUtil;

import java.lang.reflect.Method;

public class MyAopBeanPostProcessor implements MyBeanPostProcessor{
    private Object aspectObj;
    private Method aroundMethod;

    public MyAopBeanPostProcessor(Object aspectObj, Method aroundMethod) {
        this.aspectObj = aspectObj;
        this.aroundMethod = aroundMethod;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) {
        // 判断是否需要代理
        if (aspectObj == null || aroundMethod == null) return bean;
        if (bean.getClass().isAnnotationPresent(MyAspect.class)) return bean;
        if (bean.getClass().getInterfaces().length == 0) return bean;

        // 创建代理
        jdkProxyUtil proxyUtil = new jdkProxyUtil();
        return proxyUtil.createProxy(bean, aspectObj, aroundMethod);
    }
}
