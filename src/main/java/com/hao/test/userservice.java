package com.hao.test;


import com.hao.annotation.MyAutowired;
import com.hao.annotation.MyComponent;

@MyComponent
public class userservice {
    @MyAutowired
    private userdao userdao;
}
