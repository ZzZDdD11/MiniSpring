package com.hao.service;

/**
 * 用户服务接口
 * 注意：必须有接口，JDK动态代理才能工作
 */
public interface UserService {
    
    /**
     * 保存用户
     */
    String saveUser(String name, int age);
    
    /**
     * 查询用户
     */
    String findUser(Long id);
    
    /**
     * 删除用户
     */
    void deleteUser(Long id);
}
