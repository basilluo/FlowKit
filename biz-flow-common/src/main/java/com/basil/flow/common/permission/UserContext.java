package com.basil.flow.common.permission;

public class UserContext {

    private static final ThreadLocal<User> CURRENT_USER = new ThreadLocal<>();

    public static void setUser(User user) {
        CURRENT_USER.set(user);
    }

    public static User getUser() {
        User user = CURRENT_USER.get();
        if (user == null){
            user = new User();
            user.setUserCode("unknow");
            user.setUserName("unknow");
        }
        return user;
    }

    public static void clear() {
        CURRENT_USER.remove();
    }
}
