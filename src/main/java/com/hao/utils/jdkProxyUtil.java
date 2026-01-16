package com.hao.utils;

import com.hao.aop.MethodInvocation;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

public class jdkProxyUtil {
    /**
     * 创建类的代理
     * @param targetObj
     * @return
     */
    public static Object createProxy(Object targetObj,Object aspectObj, Method aroundMethod){

       return Proxy.newProxyInstance(
               targetObj.getClass().getClassLoader(),
               targetObj.getClass().getInterfaces(),
               new InvocationHandler() {
                   @Override
                   public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                       // 1. 创建 MethodInvocation 匿名实现类
                       MethodInvocation invocation = new MethodInvocation() {
                           // 实现 proceed() - 执行原始方法
                           @Override
                           public Object proceed() throws Throwable {
                               return method.invoke(targetObj, args);
                           }

                           // 实现 getTarget() - 返回目标对象
                           @Override
                           public Object getTarget() {
                               return targetObj;
                           }

                           // 实现 getArguments() - 返回方法参数
                           @Override
                           public Object[] getArguments() {
                               return args;
                           }
                       };

                       // 2. 调用切面的环绕通知方法，传入 invocation
                       return aroundMethod.invoke(aspectObj, invocation);
                       // 3. 返回结果
                    
                   }
               }
       );
    }

}
