package com.hao.test;

import com.hao.ioc.MyApplicationContext;
import com.hao.service.UserService;

/**
 * AOP功能测试
 * 演示如何使用自定义的AOP
 */
public class AopTest {
    
    public static void main(String[] args) throws Exception {
        System.out.println("========================================");
        System.out.println("       启动IOC容器，加载AOP切面");
        System.out.println("========================================\n");
        
        // 1. 创建IOC容器，扫描 com.hao 包（会扫描所有子包）
        MyApplicationContext context = new MyApplicationContext("com.hao");
        
        System.out.println("\n========================================");
        System.out.println("       容器启动完成，开始测试AOP");
        System.out.println("========================================\n");
        
        // 2. 查看容器中的Bean
        System.out.println("✅ 容器启动成功！");
        System.out.println("📦 已注册的Bean数量: " + context.getAllBeans().size());
        System.out.println();
        
        // 3. 从容器获取Bean（如果有切面，会返回代理对象）
        // 方式1：用实现类获取
        // UserService userService = context.getBean(com.hao.service.UserServiceImpl.class);
        
        // 方式2：用Bean名称获取（Bean名称是实现类的首字母小写）
        UserService userService = (UserService) context.getBean("userServiceImpl");
        
        // 4. 查看获取到的对象类型
        System.out.println("📦 获取到的Bean类型: " + userService.getClass().getName());
        System.out.println("   是否是代理对象: " + userService.getClass().getName().contains("$Proxy"));
        System.out.println();
        
        // 5. 调用业务方法（会触发AOP增强）
        System.out.println("\n========== 测试1：调用 saveUser 方法 ==========");
        String result1 = userService.saveUser("张三", 25);
        System.out.println("📤 方法返回值: " + result1);
        
        System.out.println("\n\n========== 测试2：调用 findUser 方法 ==========");
        String result2 = userService.findUser(123L);
        System.out.println("📤 方法返回值: " + result2);
        
        System.out.println("\n\n========== 测试3：调用 deleteUser 方法 ==========");
        userService.deleteUser(456L);
        
        System.out.println("\n\n========================================");
        System.out.println("       AOP测试完成");
        System.out.println("========================================");
    }
}
