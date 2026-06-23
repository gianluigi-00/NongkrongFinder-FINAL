package com.nongkrongfinder.util;

import com.nongkrongfinder.entity.User;
import jakarta.servlet.http.HttpSession;

public final class SecurityUtil {

    private SecurityUtil() {
    }

    public static User currentUser(HttpSession session) {
        if (session == null) {
            return null;
        }
        return (User) session.getAttribute("user");
    }

    public static boolean isLoggedIn(HttpSession session) {
        return currentUser(session) != null;
    }

    public static boolean isAdmin(HttpSession session) {
        User user = currentUser(session);
        return user != null && "ADMIN".equals(user.getRole());
    }

    public static boolean isUser(HttpSession session) {
        User user = currentUser(session);
        return user != null && "USER".equals(user.getRole());
    }
}
