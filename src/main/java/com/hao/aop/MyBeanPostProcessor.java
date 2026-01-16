package com.hao.aop;

public interface MyBeanPostProcessor {
    /**
     * Bean初始化【后】的回调方法
     * @param bean 容器创建的原生Bean实例（比如UserServiceImpl）
     * @param beanName Bean的名称（比如userServiceImpl）
     * @return 加工后的Bean实例（可以是原生对象，也可以是代理对象）
     */
    Object postProcessAfterInitialization(Object bean, String beanName);
}
