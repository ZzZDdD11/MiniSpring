package com.hao.aop;

public interface MethodInvocation {
    Object proceed() throws Throwable;
    Object getTarget();
    Object[] getArguments();
}
