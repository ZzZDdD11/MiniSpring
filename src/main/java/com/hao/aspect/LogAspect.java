package com.hao.aspect;

import com.hao.annotation.aop.MyAround;
import com.hao.annotation.aop.MyAspect;
import com.hao.aop.MethodInvocation;

/**
 * 日志切面类
 * 用于给所有方法添加日志功能
 */
@MyAspect
public class LogAspect {
    
    /**
     * 环绕通知：在方法执行前后打印日志
     * @param invocation 方法调用信息
     * @return 方法执行结果
     * @throws Throwable 方法执行过程中的异常
     */
    @MyAround
    public Object around(MethodInvocation invocation) throws Throwable {
        // 1. 方法执行前：打印日志
        System.out.println("========================================");
        System.out.println("【AOP日志】方法开始执行");
        System.out.println("【AOP日志】目标对象: " + invocation.getTarget().getClass().getSimpleName());
        System.out.println("========================================");
        
        // 记录开始时间
        long startTime = System.currentTimeMillis();
        
        // 2. 执行原始方法（关键！）
        Object result = invocation.proceed();
        
        // 记录结束时间
        long endTime = System.currentTimeMillis();
        
        // 3. 方法执行后：打印日志
        System.out.println("========================================");
        System.out.println("【AOP日志】方法执行结束");
        System.out.println("【AOP日志】执行耗时: " + (endTime - startTime) + "ms");
        System.out.println("【AOP日志】返回结果: " + result);
        System.out.println("========================================");
        
        // 4. 返回结果
        return result;
    }
}
