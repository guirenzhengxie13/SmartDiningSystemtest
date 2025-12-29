package com.food.utils;

public class ThreadLocalUtil {
    private static final ThreadLocal<String> USER_TYPE_CONTEXT = new ThreadLocal<>();

    public static void set(String userType) {
        USER_TYPE_CONTEXT.set(userType);
    }

    public static String get() {
        return USER_TYPE_CONTEXT.get(); 
    }

    public static void remove() {
        USER_TYPE_CONTEXT.remove();
    }
}