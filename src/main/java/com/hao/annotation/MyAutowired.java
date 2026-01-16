package com.hao.annotation;

import java.lang.annotation.*;
// 该注解只能标注在字段上
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface MyAutowired {
    // 是否强制注入：true 表示容器中没有对应 Bean 就抛异常；false 表示没有就忽略（默认 true）
    boolean required() default true;
}
