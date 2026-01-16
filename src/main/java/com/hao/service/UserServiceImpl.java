package com.hao.service;

import com.hao.annotation.MyComponent;

/**
 * 用户服务实现类
 * 这个类会被AOP增强
 */
@MyComponent
public class UserServiceImpl implements UserService {
    
    @Override
    public String saveUser(String name, int age) {
        System.out.println("💾 [业务方法] 正在保存用户: " + name + ", 年龄: " + age);
        
        // 模拟业务处理
        try {
            Thread.sleep(100);  // 模拟数据库操作
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        return "用户保存成功: " + name;
    }
    
    @Override
    public String findUser(Long id) {
        System.out.println("🔍 [业务方法] 正在查询用户: ID=" + id);
        
        // 模拟业务处理
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        return "用户信息: {id=" + id + ", name=张三}";
    }
    
    @Override
    public void deleteUser(Long id) {
        System.out.println("🗑️  [业务方法] 正在删除用户: ID=" + id);
        
        // 模拟业务处理
        try {
            Thread.sleep(80);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}
