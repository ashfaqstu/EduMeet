package com.example.edumeet;

import java.io.File;

public class SessionTracker {
    public static String sessionId = null;
//     public static String sessionId = "";

    public static String getSessionId() {
        if (sessionId == null) {
            // Load sessionId from a persistent storage or configuration file
            // For example, you can read it from a JSON file or environment variable

//            File variableFile = new File(Router.class.getResource("variables.json").getFile());
            File variableFile = new File("src/main/java/com/example/edumeet/variables.json");
            System.out.println("Entered");
            if (variableFile.exists()) {
                System.out.println("Entered 2");
                try (java.io.FileReader reader = new java.io.FileReader(variableFile)) {
                    char[] buffer = new char[(int) variableFile.length()];
                    reader.read(buffer);
                    String jsonString = new String(buffer);
                    org.json.JSONObject jsonObject = new org.json.JSONObject(jsonString);
                    sessionId = jsonObject.has("sessionId") ? jsonObject.getString("sessionId") : null;
                } catch (Exception e) {
                    e.printStackTrace();
                }
                System.out.println("Session ID loaded: " + sessionId);
                System.out.println(sessionId);
                return sessionId;
            }else{
                System.out.println("variables.json file not found, sessionId is null.");
            
            }
        }
        return sessionId;

    }

    public static void setSessionId(String sessionId) {
        SessionTracker.sessionId = sessionId;
        try {
            File variableFile = new File("src/main/java/com/example/edumeet/variables.json");
            org.json.JSONObject jsonObject;
            if (variableFile.exists()) {
                try (java.io.FileReader reader = new java.io.FileReader(variableFile)) {
                    char[] buffer = new char[(int) variableFile.length()];
                    reader.read(buffer);
                    String jsonString = new String(buffer);
                    jsonObject = new org.json.JSONObject(jsonString);
                }
            } else {
                jsonObject = new org.json.JSONObject();
            }
            jsonObject.put("sessionId", sessionId);
            try (java.io.FileWriter writer = new java.io.FileWriter(variableFile)) {
                writer.write(jsonObject.toString());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public static void clearSession() {
        sessionId = null;
        setSessionId("");
    }
}
