package com.street.pong.config.security;

import com.street.pong.config.SessionData;

public class UserContext {

    private UserContext() {
    }

    private static final ThreadLocal<SessionData> SESSION = new ThreadLocal<>();

    public static SessionData getSessionData() {
        return SESSION.get();
    }

    public static void setSessionData(SessionData sessionData) {
        SESSION.set(sessionData);
    }

    public static void clear() {
        SESSION.remove();
    }
}
