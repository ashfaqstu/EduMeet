package com.example.edumeet;

public class SessionTracker {
    public static String sessionId = "23051011752150726407233cf478-2ef6-45a9-b2b2-de151f5550b9";
    // public static String sessionId = "";

    public static String getSessionId() {
        return sessionId;
    }

    public static void setSessionId(String sessionId) {
        SessionTracker.sessionId = sessionId;
    }
    public static void clearSession() {
        sessionId = null;
    }
}
