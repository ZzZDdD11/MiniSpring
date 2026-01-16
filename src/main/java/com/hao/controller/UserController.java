package com.hao.controller;

import com.hao.annotation.MyController;
import com.hao.annotation.MyRequestMapping;
import com.hao.annotation.MyRequestParam;

/**
 * 测试用的Controller
 */
@MyController
@MyRequestMapping("/user")
public class UserController {
    
    /**
     * 测试方法1：获取用户信息
     * 访问：http://localhost:8080/user/get?id=123
     */
    @MyRequestMapping("/get")
    public String getUser(@MyRequestParam("id") String userId) {
        return "<h1>User Info</h1><p>User ID: " + userId + "</p>";
    }
    
    /**
     * 测试方法2：保存用户
     * 访问：http://localhost:8080/user/save?name=张三&age=25
     */
    @MyRequestMapping("/save")
    public String saveUser(@MyRequestParam("name") String name, 
                          @MyRequestParam("age") String age) {
        return "<h1>Save User</h1><p>Name: " + name + ", Age: " + age + "</p>";
    }
    
    /**
     * 测试方法3：简单的欢迎页面
     * 访问：http://localhost:8080/user/hello
     */
    @MyRequestMapping("/hello")
    public String hello() {
        return "<h1>Hello from MySpring MVC!</h1><p>My MVC framework is working!</p>";
    }
}
