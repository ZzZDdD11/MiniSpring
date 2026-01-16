package com.hao.annotation;

import java.lang.annotation.*;

// 标注在类上
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface MyScope {
    // 作用域类型，默认单例
    // 可选值：singleton（单例）、prototype（原型）
    String value() default "singleton";
}