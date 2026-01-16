package com.hao.aop;

@FunctionalInterface
public interface ObjectFactory<T> {
    T getObject() throws Exception;

}
