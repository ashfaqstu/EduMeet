package com.example.edumeet;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

import com.example.edumeet.models.*;

import com.example.edumeet.models.User;

class UnauthorizedAccessException extends Exception {
    public UnauthorizedAccessException(String message) {
        super(message);
    }
}

public class ServerHandler {
    // try (
    //         Socket socket = new Socket("localhost", 9999);
    //         BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
    //         PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
    //     ) {
    //         // You can convert a Map to JSONObject like this:
    //         Map<String, Object> map;

    //         map = Map.of(
    //             "action", "getUser",
    //             "data", Map.of(
    //                 "userId", "user_ragib"
    //             )
    //         );
    //         map = Map.of(
    //             "action", "register",
    //             "data", Map.of(
    //                 "userId", "2305102",
    //                 "name", "Ashfaq",
    //                 "email", "ashfaq@example.com",
    //                 "password", "securepassword123",
    //                 "role", "student"
    //             )
    //         );

    //         map = Map.of(
    //             "action", "login",
    //             "data", Map.of(
    //                 "userId", "2305101",
    //                 "password", "123456"
    //             )
    //         );

    //         map = Map.of(
    //             "action", "getUser",
    //             "sessionId", "23051021751228444933aa4a9fc7-5c95-41f2-8ab8-85cebdae1191",
    //             "data", Map.of()
    //         );
    //         map = Map.of(
    //             "action", "getUser",
    //             "sessionId", "230510117518689134926bbad7d8-0a23-4b67-ad00-68ac1a12b574",
    //             "data", Map.of()
    //         );
    //         map = Map.of(
    //             "action", "createCourse",
    //             "sessionId", "230510117518689134926bbad7d8-0a23-4b67-ad00-68ac1a12b574",
    //             "data", Map.of(
    //                 "courseName", "Data Structures and Algorithms",
    //                 "courseCode", "CSE-106",
    //                 "courseType", "Sessional",
    //                 "year", "2025",
    //                 "month", "October"
    //             )
    //         );


    //         map = Map.of(
    //             "action", "getAllCourses",
    //             "sessionId", "230510117518689134926bbad7d8-0a23-4b67-ad00-68ac1a12b574",
    //             "data", Map.of(
                    
    //             )
    //         );
            
            
    //         JSONObject req = new JSONObject(map);
            

    //         System.out.println("Sending: " + req.toString());
    //         out.println(req.toString());

    //         String responseLine = in.readLine();
    //         JSONObject res = new JSONObject(responseLine);

    //         System.out.println("Response: " + res.toString(4));

    //     } catch (IOException e) {
    //         e.printStackTrace();
    //     }
    // }

    public static JSONObject sendRequest(String action, String sessionId, Map<String, Object> data) {
        try (
            Socket socket = new Socket("localhost", 9999);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            Map<String, Object> map = Map.of(
                "action", action,
                "sessionId", sessionId,
                "data", data
            );

            JSONObject req = new JSONObject(map);
            out.println(req.toString());

            String responseLine = in.readLine();
            JSONObject res = new JSONObject(responseLine);

            return res;

        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static JSONObject sendRequest(String action, Map<String, Object> data) {
        return sendRequest(action, null, data);
    }

    public static JSONObject sendRequest(String action) {
        return sendRequest(action, null, Map.of());
    }

    public static JSONObject sendRequest(String action, String sessionId) {
        return sendRequest(action, sessionId, Map.of());
    }

    
    public static User getUser(String sessionId) throws UnauthorizedAccessException, RuntimeException{
        JSONObject response = sendRequest("getUser", sessionId);
        if (response == null || !response.optString("status").equals("ok")) {
            if(response != null && response.optString("message").equals("Unauthorized")) {
                throw new UnauthorizedAccessException("Unauthorized access");
            } else {
                throw new RuntimeException("Failed to get user: " + (response != null ? response.optString("message") : "No response from server"));
            }
        }
        User user = new User(response.optString("userId"));
        user.setName(response.optString("name"));
        user.setEmail(response.optString("email"));
        user.setRole(response.optString("role"));
        
        return user;
    }

    
    public static String registerUser(String userId, String name, String email, String password) throws RuntimeException {
        Map<String, Object> data = Map.of(
            "userId", userId,
            "name", name,
            "email", email,
            "password", password,
            "role", "student"
        );
        JSONObject response = sendRequest("register", data);
        JSONObject datajson = response.optJSONObject("data");

        if (datajson.optString("status").equals("ok")) {
            return datajson.getString("sessionId"); // Return the sessionId and other user data
        } else {
            throw new RuntimeException("Failed to register user: " + response.optString("message"));
        }
    }

    public static String loginUser(String userId, String password) {
        Map<String, Object> data = Map.of(
            "userId", userId,
            "password", password
        );
        JSONObject response = sendRequest("login", data);
        JSONObject datajson = response.optJSONObject("data");
        if (response.optString("status").equals("ok") && datajson != null && datajson.has("sessionId")) {
            return datajson.getString("sessionId"); // Return the sessionId and other user data
        } else {
            if(response.optString("message").equals("Unauthorized")) {
                throw new RuntimeException("Unauthorized access: Invalid userId or password");
            }else {
                throw new RuntimeException("Login failed: " + response.optString("message"));
            }
        }
    }   

    public static List<Course> getAllCourses(String sessionId) {
        JSONObject response = sendRequest("getAllCourses", sessionId);
        System.out.println(response.toString(4));

        JSONObject data = response != null ? response.optJSONObject("data") : null;

        if (data != null && data.get("courses") instanceof JSONArray) {
            System.out.println("Received courses data.");
            JSONArray coursesArray = data.getJSONArray("courses");
            List<Course> courses = new ArrayList<>();
            for (int i = 0; i < coursesArray.length(); i++) {
                JSONObject courseJson = coursesArray.getJSONObject(i);
                Course course = new Course(
                    courseJson.getString("courseName"),
                    courseJson.getString("courseCode"),
                    courseJson.getString("courseMonth"),
                    courseJson.getString("courseYear")
                );
                course.setCourseId(courseJson.getString("courseId")); // Assuming courseId is present in the JSON
                courses.add(course);
            }
            System.out.println(courses.size() + " courses found.");
            return courses;
        }
        return Collections.emptyList();
    }

    public static List<Course> getMyCourses(String sessionId) throws UnauthorizedAccessException, RuntimeException {
        JSONObject response = sendRequest("getMyCourses", sessionId);
        if (response == null || !response.optString("status").equals("ok")) {
            if(response != null && response.optString("message").equals("Unauthorized")) {
                throw new UnauthorizedAccessException("Unauthorized access");
            } else {
                throw new RuntimeException("Failed to get courses: " + (response != null ? response.optString("message") : "No response from server"));
            }
        }
        JSONObject datajson = response.optJSONObject("data");
        JSONArray coursesArray = datajson.optJSONArray("courses");
        
        List<Course> courses = new ArrayList<>();
        for (int i = 0; i < coursesArray.length(); i++) {
            JSONObject courseJson = coursesArray.getJSONObject(i);
            Course course = new Course(
                courseJson.getString("courseName"),
                courseJson.getString("courseCode"),
                courseJson.getString("courseMonth"),
                courseJson.getString("courseYear")
            );
            course.setCourseId(courseJson.getString("courseId")); // Assuming courseId is present in the JSON
            courses.add(course);
        }
        return courses;
    }

    public static String createCourse(String sessionId, String courseName, String courseCode, String courseType, String year, String month) throws UnauthorizedAccessException, RuntimeException {
        Map<String, Object> data = Map.of(
            "courseName", courseName,
            "courseCode", courseCode,
            "courseType", courseType,
            "year", year,
            "month", month
        );
        JSONObject response = sendRequest("createCourse", sessionId, data);

        if(response.optString("status").equals("ok")){
            JSONObject datajson = response.optJSONObject("data");
            if(datajson != null && datajson.has("courseId")) {
                return datajson.getString("courseId");
            } else {
                throw new RuntimeException("Course creation failed: No course ID returned.");
            }
            
        } else {
            if(response.optString("message").equals("Unauthorized")){
                throw new UnauthorizedAccessException("Unauthorized access");
            } else {
                throw new RuntimeException("Failed to create course: " + response.optString("message"));
            }
        }
    }

    public static String createCourse(String sessionId, Course course) throws UnauthorizedAccessException, RuntimeException {
        return createCourse(sessionId, course.getCourseName(), course.getCourseCode(), "Sessional", course.getCourseYear(), course.getCourseMonth());
    }

}
