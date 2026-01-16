package com.hao.test;

import com.hao.ioc.MyBeanScanner;

import java.util.Set;

public class BeanScannerTest {
    public static void main(String[] args) {
        MyBeanScanner scanner = new MyBeanScanner();
        // 传入你的业务包路径，比如 com.myspring.demo
        scanner.scan("com/hao/test");
        Set<Class<?>> beanClassSet = scanner.getBeanClassSet();

        // 打印扫描结果
        System.out.println("扫描到的合法Bean类有：");
        for (Class<?> clazz : beanClassSet) {
            System.out.println(clazz.getName());
        }
    }
}