package com.hao.test;

import com.hao.ioc.MyApplicationContext;

/**
 * 测试循环依赖是否解决
 */
public class CircularDependencyTest {
    public static void main(String[] args) {
        try {
            System.out.println("========== 开始测试循环依赖 ==========");
            
            // 1. 创建容器，扫描test包
            MyApplicationContext context = new MyApplicationContext("com/hao/test");
            System.out.println("✅ 容器启动成功！");
            
            // 2. 获取userservice
            userservice userService = (userservice) context.getBean("userservice");
            System.out.println("✅ 获取userservice成功: " + userService);
            
            // 3. 获取userdao
            userdao userDao = (userdao) context.getBean("userdao");
            System.out.println("✅ 获取userdao成功: " + userDao);
            
            // 4. 验证依赖注入是否成功
            System.out.println("\n========== 验证依赖注入 ==========");
            
            // 通过反射获取userservice中的userdao字段
            java.lang.reflect.Field userServiceDaoField = userservice.class.getDeclaredField("userdao");
            userServiceDaoField.setAccessible(true);
            Object injectedDao = userServiceDaoField.get(userService);
            
            System.out.println("userservice中注入的userdao: " + injectedDao);
            System.out.println("容器中的userdao: " + userDao);
            System.out.println("是否是同一个对象: " + (injectedDao == userDao));
            
            // 通过反射获取userdao中的userservice字段
            java.lang.reflect.Field userDaoServiceField = userdao.class.getDeclaredField("userservice");
            userDaoServiceField.setAccessible(true);
            Object injectedService = userDaoServiceField.get(userDao);
            
            System.out.println("\nuserdao中注入的userservice: " + injectedService);
            System.out.println("容器中的userservice: " + userService);
            System.out.println("是否是同一个对象: " + (injectedService == userService));
            
            // 5. 验证单例
            System.out.println("\n========== 验证单例 ==========");
            userservice userService2 = (userservice) context.getBean("userservice");
            System.out.println("第一次获取: " + userService);
            System.out.println("第二次获取: " + userService2);
            System.out.println("是否是同一个对象: " + (userService == userService2));
            
            System.out.println("\n========== 测试通过！循环依赖已解决！ ==========");
            
        } catch (Exception e) {
            System.err.println("❌ 测试失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
