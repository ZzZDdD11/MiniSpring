package com.hao.annotation.aop;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 3. @MyAround ：标注在【切面类的方法上】，定义「环绕通知」
 * 核心：这是最强大的通知类型，能在「方法执行前、执行后、抛异常时」都做增强，还能处理返回值
 * 手搓AOP只需要实现这个注解就够了，覆盖所有场景，不用写Before/After/AfterReturning
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface MyAround {
}
