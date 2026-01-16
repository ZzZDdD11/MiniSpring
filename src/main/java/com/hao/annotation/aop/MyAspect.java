package com.hao.annotation.aop;

import com.hao.annotation.MyComponent;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@MyComponent // 核心！切面类本身也是IOC容器的Bean
@Target(ElementType.TYPE)
public @interface MyAspect {

}
