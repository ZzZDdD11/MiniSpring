package com.hao.annotation.aop;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 2. @MyPointcut ：标注在【切面类的方法上】，定义「切入点」
 * value：切入点表达式，极简版写【包名+类名规则】即可，比如 com.myspring.service.*
 * 作用：指定「哪些Service类的方法需要被增强」
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface MyPointcut {
    String value();
}
