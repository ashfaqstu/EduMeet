package com.example.edumeet;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;
import org.lwjgl.system.CallbackI.S;

import com.example.edumeet.models.*;


class UnauthorizedAccessException extends Exception {
    public UnauthorizedAccessException(String message) {
        super(message);
    }
}
class CouldNotConnectToServer extends Exception{
    public CouldNotConnectToServer(String message){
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

    private static String serverIp = "localhost";
    public static void setServerIp(String ipAddress){
        ServerHandler.serverIp = ipAddress;
        // try {
        //     File variableFile = new File("src/main/java/com/example/edumeet/variables.json");
        //     org.json.JSONObject jsonObject;
        //     if (variableFile.exists()) {
        //         try (java.io.FileReader reader = new java.io.FileReader(variableFile)) {
        //             char[] buffer = new char[(int) variableFile.length()];
        //             reader.read(buffer);
        //             String jsonString = new String(buffer);
        //             jsonObject = new org.json.JSONObject(jsonString);
        //         }
        //     } else {
        //         jsonObject = new org.json.JSONObject();
        //     }
        //     jsonObject.put("serverIp", ipAddress);
        //     try (java.io.FileWriter writer = new java.io.FileWriter(variableFile)) {
        //         writer.write(jsonObject.toString());
        //     }
        // } catch (Exception e) {
        //     e.printStackTrace();
        // }
    
    }

    public static String getServerIp(){
        // if (serverIp == null) {
        //     // Load serverIp from a persistent storage or configuration file
            
        //     File variableFile = new File("src/main/java/com/example/edumeet/variables.json");
        //     System.out.println("Entered");
        //     if (variableFile.exists()) {
        //         System.out.println("Entered 2");
        //         try (java.io.FileReader reader = new java.io.FileReader(variableFile)) {
        //             char[] buffer = new char[(int) variableFile.length()];
        //             reader.read(buffer);
        //             String jsonString = new String(buffer);
        //             org.json.JSONObject jsonObject = new org.json.JSONObject(jsonString);
        //             serverIp = jsonObject.has("serverIp") ? jsonObject.getString("serverIp") : null;
        //         } catch (Exception e) {
        //             e.printStackTrace();
        //         }
        //         if(serverIp == null || serverIp.isEmpty()) {
        //             setServerIp("localhost"); // Default to localhost if no server IP is found
        //         }
                
        //         System.out.println("Server IP loaded: " + serverIp);
        //         System.out.println(serverIp);
        //         return serverIp;
        //     }else{
        //         System.out.println("variables.json file not found, serverIp is localhost.");
        //         setServerIp("localhost"); // Default to localhost if no file is found
        //     }
        // }
        return serverIp;
    }



    private static JSONObject sendRequest(String action, String sessionId, Map<String, Object> data) throws CouldNotConnectToServer {
        try (
            Socket socket = new Socket(getServerIp(), 9999);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            System.out.println("into sendRequest");
            System.out.println(data.toString());
            System.out.println("action: " + action);
            System.out.println("sessionId: " + sessionId);
            System.out.println("hello");
            Map<String, Object> map = new java.util.HashMap<>();
            if(action!=null){
                map.put("action", action);
            }
            if (sessionId != null) {
                map.put("sessionId", sessionId);
            } 
            if(data != null) {
                map.put("data", data);
            }

            System.out.println("world");
            System.out.println(map.toString());

            JSONObject req = new JSONObject(map);
            System.out.println("Sending: " + req.toString());
            out.println(req.toString());

            String responseLine = in.readLine();
            JSONObject res = new JSONObject(responseLine);

            System.out.println("Response: " + res.toString(4));

            return res;

        } catch (IOException e) {
            e.printStackTrace();
            throw new CouldNotConnectToServer("Failed to connect to server: " + e.getMessage());
        }
        // return null;
    }

    private static JSONObject sendRequest(String action, Map<String, Object> data) throws CouldNotConnectToServer {
        return sendRequest(action, null, data);
    }

    private static JSONObject sendRequest(String action) throws CouldNotConnectToServer {
        return sendRequest(action, null, Map.of());
    }

    private static JSONObject sendRequest(String action, String sessionId) throws CouldNotConnectToServer {
        return sendRequest(action, sessionId, Map.of());
    }

    
    
    
    
    public static List<User> getAllUsers(String sessionId) throws UnauthorizedAccessException, RuntimeException, CouldNotConnectToServer {
        JSONObject response = sendRequest("getAllUsers", sessionId);
        if (response == null || !response.optString("status").equals("ok")) {
            if (response != null && response.optString("message").equals("Unauthorized")) {
                throw new UnauthorizedAccessException("Unauthorized access");
            } else {
                throw new RuntimeException("Failed to get users: " + (response != null ? response.optString("message") : "No response from server"));
            }
        }

        JSONArray usersArray = response.optJSONObject("data").optJSONArray("users");
        List<User> users = new ArrayList<>();
        for (int i = 0; i < usersArray.length(); i++) {
            JSONObject u = usersArray.getJSONObject(i);
            User user = new User(u.getString("userId"));
            user.setName(u.optString("name"));
            
            users.add(user);
        }
        return users;
    }
    
    // takes sessionId and returns a User object containing userId, name, email, and role
    public static User getUser(String sessionId) throws UnauthorizedAccessException, RuntimeException, CouldNotConnectToServer {
        JSONObject response = sendRequest("getUser", sessionId);
        JSONObject datajson = response.optJSONObject("data");
        if (response == null || !response.optString("status").equals("ok")) {
            if(response != null && response.optString("message").equals("Unauthorized")) {
                throw new UnauthorizedAccessException("Unauthorized access");
            } else {
                throw new RuntimeException("Failed to get user: " + (response != null ? response.optString("message") : "No response from server"));
            }
        }
        User user = new User(datajson.optString("userId"));
        user.setName(datajson.optString("name"));
        user.setEmail(datajson.optString("email"));
        user.setRole(datajson.optString("role"));
        
        return user;
    }



    // Registers a new user and returns the sessionId
    public static String registerUser(String userId, String name, String email, String password) throws RuntimeException, CouldNotConnectToServer {
        Map<String, Object> data = Map.of(
            "userId", userId,
            "name", name,
            "email", email,
            "password", password,
            "role", "student"
        );
        JSONObject response = sendRequest("register", data);
        JSONObject datajson = response.optJSONObject("data");

        if (response.optString("status").equals("ok")) {
            return datajson.getString("sessionId"); // Return the sessionId and other user data
        } else {
            throw new RuntimeException(response.optString("message"));
        }
    }



    // Logs in a user and returns the sessionId
    // If the login fails, it throws a RuntimeException with an appropriate message
    // If the userId or password is incorrect, it throws a RuntimeException with "Unauthorized access: Invalid userId or password"
    public static String loginUser(String userId, String password) throws RuntimeException, CouldNotConnectToServer {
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



    // Retrieves all courses from the server and returns a list of Course objects
    // If sessionId is invalid or unauthorized, it throws an UnauthorizedAccessException
    // If the request fails for any other reason, it throws a RuntimeException with an appropriate message
    // If no courses are found, it returns an empty list
    public static List<Course> getAllCourses(String sessionId) throws UnauthorizedAccessException, RuntimeException, CouldNotConnectToServer {
        JSONObject response = sendRequest("getAllCourses", sessionId);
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


    // Retrieves the courses of the user from the server and returns a list of Course objects
    // If sessionId is invalid or unauthorized, it throws an UnauthorizedAccessException
    // If the request fails for any other reason, it throws a RuntimeException with an appropriate message
    // If no courses are found, it returns an empty list
    public static List<Course> getMyCourses(String sessionId) throws UnauthorizedAccessException, RuntimeException, CouldNotConnectToServer {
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

    public static void courseEnroll(String sessionId, String requestId) throws UnauthorizedAccessException, RuntimeException,CouldNotConnectToServer {
        Map<String, Object> data = Map.of("requestId", requestId);
        JSONObject response = sendRequest("courseEnroll", sessionId, data);
        if (!response.optString("status").equals("ok")) {
            if (response.optString("message").equals("Unauthorized"))
                throw new UnauthorizedAccessException("Unauthorized access");
            else
                throw new RuntimeException("Course enrollment failed: " + response.optString("message"));
        }
    }

    public static void deleteEnrollRequest(String sessionId, String requestId) throws UnauthorizedAccessException, RuntimeException,CouldNotConnectToServer {
        Map<String, Object> data = Map.of("requestId", requestId);
        JSONObject response = sendRequest("deleteEnrollRequest", sessionId, data);
        if (!response.optString("status").equals("ok")) {
            if (response.optString("message").equals("Unauthorized"))
                throw new UnauthorizedAccessException("Unauthorized access");
            else
                throw new RuntimeException("Course enrollment failed: " + response.optString("message"));
        }
    }
    
    public static List<EnrollRequest> getEnrollRequests(String sessionId) throws UnauthorizedAccessException, RuntimeException,CouldNotConnectToServer {
        Map<String, Object> data = Map.of();
        JSONObject response = sendRequest("getEnrollRequests", sessionId, data);
        if (!response.optString("status").equals("ok")) {
            if (response.optString("message").equals("Unauthorized"))
                throw new UnauthorizedAccessException("Unauthorized access");
            else
                throw new RuntimeException("Failed to get enroll requests: " + response.optString("message"));
        }

        JSONArray requestsArray = response.optJSONObject("data").optJSONArray("requests");
        List<EnrollRequest> enrollRequests = new ArrayList<>();
        for (int i = 0; i < requestsArray.length(); i++) {
            JSONObject req = (JSONObject)requestsArray.get(i);
            EnrollRequest enrollRequest = new EnrollRequest(req.optString("requestId"));

            Course course = new Course(
                req.optString("courseName"),
                req.optString("courseCode"),
                req.optString("courseMonth"),
                req.optString("courseYear")
            );

            User user = new User(req.optString("userId"));
            user.setName(req.optString("userName"));
            enrollRequest.setCourse(course);
            enrollRequest.setUser(user);
            enrollRequest.setRequestedAt(LocalDateTime.parse(req.optString("requestedAt")));
            enrollRequests.add(enrollRequest);
        }
        return enrollRequests;
    }

    public static void sendEnrollRequest(String sessionId, String courseId) throws UnauthorizedAccessException, RuntimeException,CouldNotConnectToServer {
        Map<String, Object> data = Map.of("courseId", courseId);
        JSONObject response = sendRequest("sendEnrollRequest", sessionId, data);
        if (!response.optString("status").equals("ok")) {
            if (response.optString("message").equals("Unauthorized"))
                throw new UnauthorizedAccessException("Unauthorized access");
            else
                throw new RuntimeException("Enroll request failed: " + response.optString("message"));
        }
    }

    public static void sendUnenrollRequest(String sessionId, String courseId) throws UnauthorizedAccessException, RuntimeException,CouldNotConnectToServer {
        Map<String, Object> data = Map.of("courseId", courseId);
        JSONObject response = sendRequest("sendUnenrollRequest", sessionId, data);
        if (!response.optString("status").equals("ok")) {
            if (response.optString("message").equals("Unauthorized"))
                throw new UnauthorizedAccessException("Unauthorized access");
            else
                throw new RuntimeException("Unenroll request failed: " + response.optString("message"));
        }
    }




    public static String createCourse(String sessionId, String courseName, String courseCode, String courseType, String year, String month) throws UnauthorizedAccessException, RuntimeException,CouldNotConnectToServer {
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

    public static String createCourse(String sessionId, Course course) throws UnauthorizedAccessException, RuntimeException,CouldNotConnectToServer {
        return createCourse(sessionId, course.getCourseName(), course.getCourseCode(), course.getCourseType(), course.getCourseYear(), course.getCourseMonth());
    }


    
    
    public static Course getCourse(String sessionId, String courseId) throws UnauthorizedAccessException, RuntimeException,CouldNotConnectToServer {
        Map<String, Object> data = Map.of("courseId", courseId);
        JSONObject response = sendRequest("getCourse", sessionId, data);
        if (!response.optString("status").equals("ok")) {
            if (response.optString("message").equals("Unauthorized"))
                throw new UnauthorizedAccessException("Unauthorized access");
            else
                throw new RuntimeException("Failed to get course: " + response.optString("message"));
        }

        JSONObject c = response.optJSONObject("data");
        Course course = new Course(c.getString("courseName"), c.getString("courseCode"), c.getString("courseMonth"), c.getString("courseYear"));
        course.setCourseId(c.getString("courseId"));

        JSONArray lessonsArray = c.optJSONArray("lessons");
        List<Lesson> lessons = new ArrayList<>();
        if (lessonsArray != null) {
            for (int i = 0; i < lessonsArray.length(); i++) {
                JSONObject lessonJson = lessonsArray.optJSONObject(i);
                if (lessonJson != null) {
                    Lesson lesson = new Lesson(lessonJson.optString("lessonId"));
                    lesson.setLessonName(lessonJson.optString("lessonName"));
                    lesson.setCreatedBy(lessonJson.optString("createdBy"));
                    lessons.add(lesson);
                }
            }
        }
        course.setLessons(lessons);


        JSONArray examScriptsArray = c.optJSONArray("examScripts");
        List<ExamScript> examScripts = new ArrayList<>();
        if (examScriptsArray != null) {
            for (int i = 0; i < examScriptsArray.length(); i++) {
                JSONObject examScriptJson = examScriptsArray.optJSONObject(i);
                if (examScriptJson != null) {
                    ExamScript examScript = new ExamScript(examScriptJson.optString("examScriptId"));
                    examScript.setTopicName(examScriptJson.optString("topicName"));
                    examScript.setCreatedBy(examScriptJson.optString("createdBy"));
                    examScript.setScheduledFor(examScriptJson.optString("scheduledFor") != null ? LocalDateTime.parse(examScriptJson.optString("scheduledFor")) : null);
                    examScript.setExamDurationInMinutes(examScriptJson.optInt("examDurationInMinutes", 0));
                    examScript.setPublic(examScriptJson.optBoolean("isPublic", false));
                    examScript.setExamAllowed(examScriptJson.optBoolean("isExamAllowed", false));
                    examScript.setResultPublished(examScriptJson.optBoolean("isResultPublished", false));
                    examScripts.add(examScript);
                }
            }
        }

        course.setExamScriptList(examScripts);

        return course;
    }


    public static String createExamScript(String sessionId, String courseId, ExamScript examScript) throws UnauthorizedAccessException, RuntimeException,CouldNotConnectToServer {

        Map<String, Object> data = Map.of("courseId", courseId, 
            "topicName", examScript.getTopicName(),
            "isPublic", examScript.isPublic(),
            "isExamAllowed", examScript.isExamAllowed(),
            "isResultPublished", examScript.isResultPublished(),
            "scheduledFor", examScript.getScheduledFor().toString(),
            "examDurationInMinutes", examScript.getExamDurationInMinutes(),
            "questions", examScript.getQuestions().stream().map(q -> {
                Map<String, Object> questionData = new HashMap<>();
                questionData.put("questionText", q.getQuestion());
                questionData.put("options", q.getOptions());
                questionData.put("correctOptionIndex", q.getCorrectOptionIndex());
                questionData.put("explanation", q.getExplanation());
                return questionData;
            }).toList()
        );
        JSONObject response = sendRequest("createExamScript", sessionId, data);
        if (!response.optString("status").equals("ok")) {
            if (response.optString("message").equals("Unauthorized"))
                throw new UnauthorizedAccessException("Unauthorized access");
            else
                throw new RuntimeException("Failed to create exam script: " + response.optString("message"));
        }
        return response.optJSONObject("data").getString("examScriptId");
    }

    public static void updateExamScript(String SessionId, ExamScript examScript) throws UnauthorizedAccessException, RuntimeException, CouldNotConnectToServer {
        Map<String, Object> data = Map.of(
            "examScriptId", examScript.getExamScriptId(),
            "topicName", examScript.getTopicName(),
            "isPublic", examScript.isPublic(),
            "isExamAllowed", examScript.isExamAllowed(),
            "isResultPublished", examScript.isResultPublished(),
            "scheduledFor", examScript.getScheduledFor().toString(),
            "examDurationInMinutes", examScript.getExamDurationInMinutes(),
            "questions", examScript.getQuestions().stream().map(q -> {
                Map<String, Object> questionData = new HashMap<>();
                questionData.put("questionId", q.getQuestionId()==null ? "" : q.getQuestionId());
                questionData.put("questionText", q.getQuestion());
                questionData.put("options", q.getOptions());
                questionData.put("correctOptionIndex", q.getCorrectOptionIndex());
                questionData.put("explanation", q.getExplanation());
                return questionData;
            }).toList()
        );
        JSONObject response = sendRequest("updateExamScript", SessionId, data);
        if (!response.optString("status").equals("ok")) {
            if (response.optString("message").equals("Unauthorized"))
                throw new UnauthorizedAccessException("Unauthorized access");
            else
                throw new RuntimeException("Failed to update exam script: " + response.optString("message"));
        }
        
    }

    public static void addQuestionToExamScript(String sessionId, String scriptId, String question) throws UnauthorizedAccessException, RuntimeException ,CouldNotConnectToServer{
        Map<String, Object> data = Map.of("examScriptId", scriptId, "question", question);
        JSONObject response = sendRequest("addQuestionToExamScript", sessionId, data);
        if (!response.optString("status").equals("ok")) {
            if (response.optString("message").equals("Unauthorized"))
                throw new UnauthorizedAccessException("Unauthorized access");
            else
                throw new RuntimeException("Failed to add question: " + response.optString("message"));
        }
    }

    public static ExamScript getExamScript(String sessionId, String scriptId) throws UnauthorizedAccessException, RuntimeException ,CouldNotConnectToServer{
        Map<String, Object> data = Map.of("examScriptId", scriptId);
        JSONObject response = sendRequest("getExamScript", sessionId, data);
        if (!response.optString("status").equals("ok")) {
            if (response.optString("message").equals("Unauthorized"))
                throw new UnauthorizedAccessException("Unauthorized access");
            else
                throw new RuntimeException("Failed to get exam script: " + response.optString("message"));
        }
        JSONObject examScriptJson = response.optJSONObject("data");
        ExamScript examScript = new ExamScript(examScriptJson.getString("examScriptId"));
        examScript.setTopicName(examScriptJson.getString("topicName"));
        examScript.setCreatedBy(examScriptJson.getString("createdBy"));
        JSONArray questionsArray = examScriptJson.optJSONArray("questions");
        List<Question> questions = new ArrayList<>();
        if (questionsArray != null) {
            for (int i = 0; i < questionsArray.length(); i++) {
                JSONObject questionJson = questionsArray.optJSONObject(i);
                if (questionJson != null) {
                    Question question = new Question(questionJson.optString("questionId"));
                    question.setQuestion(questionJson.optString("questionText"));
                    JSONArray optionsArray = questionJson.optJSONArray("options");
                    List<String> options = new ArrayList<>();
                    if (optionsArray != null) {
                        for (int j = 0; j < optionsArray.length(); j++) {
                            options.add(optionsArray.optString(j));
                        }
                    }
                    question.setOptions(options);
                    question.setCorrectOptionIndex(questionJson.optInt("correctOptionIndex", -1));
                    question.setExplanation(questionJson.optString("explanation"));
                    questions.add(question);
                }
            }
        }
        examScript.setQuestions(questions);
        examScript.setPublic(examScriptJson.optBoolean("isPublic", false));
        examScript.setExamAllowed(examScriptJson.optBoolean("isExamAllowed", false));
        examScript.setResultPublished(examScriptJson.optBoolean("isResultPublished", false));
        examScript.setScheduledFor(examScriptJson.optString("scheduledFor") != null ? LocalDateTime.parse(examScriptJson.optString("scheduledFor")) : null);
        examScript.setExamDurationInMinutes(examScriptJson.optInt("examDurationInMinutes", 60)); // Default to 60 minutes if not specified

        return examScript;
    }

    
    public static void takeExam(String sessionId, String examScriptId, Map<String, Integer> answers) throws UnauthorizedAccessException, RuntimeException ,CouldNotConnectToServer{
        Map<String, Object> data = new HashMap<>();
        data.put("examScriptId", examScriptId);
        data.put("answers", answers);
        JSONObject response = sendRequest("takeExam", sessionId, data);
        if (!response.optString("status").equals("ok")) {
            if (response.optString("message").equals("Unauthorized"))
                throw new UnauthorizedAccessException("Unauthorized access");
            else
                throw new RuntimeException(response.optString("message"));
        }
    }

    public static Exam viewResult(String sessionId, String examScriptId) throws UnauthorizedAccessException, RuntimeException ,CouldNotConnectToServer{
        Map<String, Object> data = Map.of("examScriptId", examScriptId);
        JSONObject response = sendRequest("viewResult", sessionId, data);
        if (!response.optString("status").equals("ok")) {
            if (response.optString("message").equals("Unauthorized"))
                throw new UnauthorizedAccessException("Unauthorized access");
            else
                throw new RuntimeException("Failed to view result: " + response.optString("message"));
        }
        JSONObject datajson = response.optJSONObject("data");
        Exam exam = new Exam(datajson.getString("examId"));
        exam.setExamScriptId(datajson.getString("examScriptId"));
        exam.setUserId(datajson.getString("userId"));
        exam.setTotalQuestions(datajson.optInt("totalQuestions", 0));
        exam.setCorrectAnswersCount(datajson.optInt("correctAnswerCount", 0));
        exam.setSkippedQuestionsCount(datajson.optInt("skippedCount", 0));
        exam.setWrongAnswersCount(datajson.optInt("wrongAnswerCount", 0));

        JSONArray resultJsonArray = datajson.optJSONArray("results");
        List<Question> questions = new ArrayList<>();
        for(int i = 0; i < resultJsonArray.length(); i++) {
            JSONObject resultJson = resultJsonArray.getJSONObject(i);
            Question question = new Question(resultJson.getString("questionId"));
            question.setQuestion(resultJson.getString("questionText"));
            JSONArray optionsArray = resultJson.optJSONArray("options");
            List<String> options = new ArrayList<>();
            if (optionsArray != null) {
                for (int j = 0; j < optionsArray.length(); j++) {
                    options.add(optionsArray.optString(j));
                }
            }
            question.setUserSelectedOptionIndex(resultJson.optInt("userAnswer", -1));
            question.setCorrectOptionIndex(resultJson.optInt("correctOptionIndex", -1));
            question.setExplanation(resultJson.optString("explanation", ""));
            question.setOptions(options);
            questions.add(question);
            exam.addAnswer(question, question.getUserSelectedOptionIndex());
            
        }
        exam.setQuestions(questions);
        return exam;
    }


    
    public static String addLessonToCourse(String sessionId, Lesson lesson, String courseId) throws UnauthorizedAccessException, RuntimeException,CouldNotConnectToServer {
        Map<String, Object> data = Map.of(
            "courseId", courseId,
            "lessonName", lesson.getLessonName(),
            "lessonContent", lesson.getLessonContent(),
            "isPublic", lesson.isPublic()
        );
        JSONObject response = sendRequest("addLessonToCourse", sessionId, data);

        if(response.optString("status").equals("ok")){
            JSONObject datajson = response.optJSONObject("data");
            if(datajson != null && datajson.has("lessonId")) {
                lesson.setLessonId(datajson.getString("lessonId"));
                return datajson.getString("lessonId");
            } else {
                throw new RuntimeException("Lesson add failed: No Lesson ID returned.");
            }
            
        } else {
            if(response.optString("message").equals("Unauthorized")){
                throw new UnauthorizedAccessException("Unauthorized access");
            } else {
                throw new RuntimeException("Failed to create course: " + response.optString("message"));
            }
        }
    }


    public static Lesson getLesson(String sessionId, String lessonId) throws UnauthorizedAccessException, RuntimeException ,CouldNotConnectToServer{
        Map<String, Object> data = Map.of("lessonId", lessonId);
        JSONObject response = sendRequest("getLesson", sessionId, data);
        if (!response.optString("status").equals("ok")) {
            if (response.optString("message").equals("Unauthorized"))
                throw new UnauthorizedAccessException("Unauthorized access");
            else
                throw new RuntimeException("Failed to get lesson: " + response.optString("message"));
        }

        JSONObject l = response.optJSONObject("data");
        Lesson lesson = new Lesson(l.getString("lessonId"));
        lesson.setLessonName(l.getString("lessonName"));
        lesson.setCreatedBy(l.getString("createdBy"));
        lesson.setLessonContent(l.getString("lessonContent"));
        lesson.setPublic(l.getBoolean("isPublic"));

        JSONArray attachments = l.optJSONArray("attachedFiles");
        List<FileContent> files = new ArrayList<>();
        if(attachments!=null){
            for(int i = 0; i<attachments.length(); i++){
                JSONObject attFile = attachments.getJSONObject(i);
                FileContent newfile = new FileContent(attFile.getString("fileId"));
                newfile.setFileName(attFile.getString("fileName"));
                files.add(newfile);
            }
        }
        lesson.setFiles(files);
        
        return lesson;
    }

        
    public static void editLesson(String sessionId, Lesson lesson) throws UnauthorizedAccessException, RuntimeException,CouldNotConnectToServer {
        Map<String, Object> data = Map.of(
            "lessonId", lesson.getLessonId(),
            "lessonName", lesson.getLessonName(),
            "lessonContent", lesson.getLessonContent(),
            "isPublic", lesson.isPublic()
        );
        JSONObject response = sendRequest("editLesson", sessionId, data);

        if(response.optString("status").equals("ok")){
            JSONObject datajson = response.optJSONObject("data");
            return;
            
        } else {
            if(response.optString("message").equals("Unauthorized")){
                throw new UnauthorizedAccessException("Unauthorized access");
            } else {
                throw new RuntimeException("Failed to edit lesson: " + response.optString("message"));
            }
        }
    }

    public static void deleteAttachmentsByFileIdInLesson(String sessionId, String lessonId, List<String> fileIds) throws UnauthorizedAccessException, RuntimeException, CouldNotConnectToServer {
        Map<String, Object> data = Map.of("lessonId", lessonId, "fileIds", fileIds);
        JSONObject response = sendRequest("deleteAttachmentsByFileIdInLesson", sessionId, data);
        if (!response.optString("status").equals("ok")) {
            if (response.optString("message").equals("Unauthorized"))
                throw new UnauthorizedAccessException("Unauthorized access");
            else
                throw new RuntimeException("Failed to delete attachments: " + response.optString("message"));
        }
    }

    public static void addAttachmentsByFileIdInLesson(String sessionId, String lessonId, List<String> fileIds) throws UnauthorizedAccessException, RuntimeException, CouldNotConnectToServer {
        Map<String, Object> data = Map.of("lessonId", lessonId, "fileIds", fileIds);
        JSONObject response = sendRequest("addAttachmentsByFileIdInLesson", sessionId, data);
        if (!response.optString("status").equals("ok")) {
            if (response.optString("message").equals("Unauthorized"))
                throw new UnauthorizedAccessException("Unauthorized access");
            else
                throw new RuntimeException("Failed to add attachments: " + response.optString("message"));
        }
    }

    public static String createBlog(String sessionId, String title, String content) throws UnauthorizedAccessException, RuntimeException ,CouldNotConnectToServer{
        Map<String, Object> data = Map.of("blogTitle", title, "blogContent", content);
        JSONObject response = sendRequest("createBlog", sessionId, data);
        if (!response.optString("status").equals("ok")) {
            if (response.optString("message").equals("Unauthorized"))
                throw new UnauthorizedAccessException("Unauthorized access");
            else
                throw new RuntimeException("Failed to create blog: " + response.optString("message"));
        }
        return response.optJSONObject("data").getString("blogId");
    }

    public static Comment commentInBlog(String sessionId, String blogId, String commentText, String parentCommentId) throws UnauthorizedAccessException, RuntimeException ,CouldNotConnectToServer{
        Map<String, Object> data = Map.of("blogId", blogId, "commentText", commentText, "parentCommentId", parentCommentId);
        JSONObject response = sendRequest("commentInBlog", sessionId, data);
        if (!response.optString("status").equals("ok")) {
            if (response.optString("message").equals("Unauthorized"))
                throw new UnauthorizedAccessException("Unauthorized access");
            else
                throw new RuntimeException("Failed to comment: " + response.optString("message"));
        }else{
            JSONObject commentJson = response.optJSONObject("data");
            Comment comment = new Comment(commentJson.getString("commentId"));
            comment.setCommentText(commentJson.getString("commentText"));
            comment.setCreatedBy(commentJson.getString("createdBy"));
            comment.setCreatedAt(LocalDateTime.parse(commentJson.getString("createdAt")));
            comment.setParentCommentId(commentJson.optString("parentCommentId", null));
            return comment;
        }
    }

    public static List<Blog> getBlogList(String sessionId) throws UnauthorizedAccessException, RuntimeException ,CouldNotConnectToServer{
        JSONObject response = sendRequest("getBlogList", sessionId);
        if (!response.optString("status").equals("ok")) {
            if (response.optString("message").equals("Unauthorized"))
                throw new UnauthorizedAccessException("Unauthorized access");
            else
                throw new RuntimeException("Failed to get blogs: " + response.optString("message"));
        }
        JSONArray blogsJson = response.optJSONObject("data").optJSONArray("blogs");
        List<Blog> blogList = new ArrayList<>();
        for (int i = 0; i < blogsJson.length(); i++) {
            Blog blog = new Blog(blogsJson.getJSONObject(i).optString("blogId"));
            blog.setBlogTitle(blogsJson.getJSONObject(i).optString("blogTitle"));
            blog.setCreatedBy(blogsJson.getJSONObject(i).optString("createdBy"));
            blog.setCreatedAt(LocalDateTime.parse(blogsJson.getJSONObject(i).optString("createdAt")));
            blogList.add(blog);
        }
        return blogList;
    }

    public static Blog getBlog(String sessionId, String blogId) throws UnauthorizedAccessException, RuntimeException ,CouldNotConnectToServer{
        Map<String, Object> data = Map.of("blogId", blogId);
        JSONObject response = sendRequest("getBlog", sessionId, data);
        if (!response.optString("status").equals("ok")) {
            if (response.optString("message").equals("Unauthorized"))
                throw new UnauthorizedAccessException("Unauthorized access");
            else
                throw new RuntimeException("Failed to get blog: " + response.optString("message"));
        }
        JSONObject blogJson = response.optJSONObject("data");
        Blog blog = new Blog(blogJson.getString("blogId"));
        blog.setBlogTitle(blogJson.getString("blogTitle"));
        blog.setBlogContent(blogJson.getString("blogContent"));
        blog.setCreatedBy(blogJson.getString("createdBy"));
        blog.setCreatedAt(LocalDateTime.parse(blogJson.getString("createdAt")));

        JSONArray commentsArray = blogJson.optJSONArray("comments");
        List<Comment> comments = new ArrayList<>();
        if (commentsArray != null) {
            for (int i = 0; i < commentsArray.length(); i++) {
                JSONObject commentJson = commentsArray.optJSONObject(i);
                Comment comment = new Comment(commentJson.optString("commentId"));
                comment.setCommentText(commentJson.optString("commentText"));
                comment.setCreatedBy(commentJson.optString("createdBy"));
                comment.setCreatedAt(LocalDateTime.parse(commentJson.optString("createdAt")));
                comment.setParentCommentId(commentJson.optString("parentCommentId", null));
                comments.add(comment);
            }
        }
        blog.setComments(comments);
        
        return blog;
    }


    public static byte[] getFile(String sessionId, String fileId) throws UnauthorizedAccessException, RuntimeException, CouldNotConnectToServer {
        Map<String, Object> data = Map.of("fileId", fileId);
        JSONObject response = sendRequest("getFile", sessionId, data);
        if (!response.optString("status").equals("ok")) {
            if (response.optString("message").equals("Unauthorized"))
                throw new UnauthorizedAccessException("Unauthorized access");
            else
                throw new RuntimeException("Failed to get file: " + response.optString("message"));
        }

        String fileContentBase64 = response.optJSONObject("data").optString("fileContent");
        return java.util.Base64.getDecoder().decode(fileContentBase64);
    }

    public static String uploadFile(String sessionId, String fileName, byte[] fileContent) throws UnauthorizedAccessException, RuntimeException, CouldNotConnectToServer {
        String fileContentBase64 = java.util.Base64.getEncoder().encodeToString(fileContent);
        
        Map<String, Object> data = Map.of(
            "fileName", fileName,
            "fileContent", fileContentBase64
        );
        JSONObject response = sendRequest("uploadFile", sessionId, data);

        if (response.optString("status").equals("ok")) {
            JSONObject datajson = response.optJSONObject("data");
            if (datajson != null && datajson.has("fileId")) {
                return datajson.getString("fileId");
            } else {
                throw new RuntimeException("File upload failed: No file ID returned.");
            }
        } else {
            if (response.optString("message").equals("Unauthorized")) {
                throw new UnauthorizedAccessException("Unauthorized access");
            } else {
                throw new RuntimeException("Failed to upload file: " + response.optString("message"));
            }
        }
    }



    public static void scheduleClass(String sessionId, ScheduledClass scheduledClass) throws UnauthorizedAccessException, RuntimeException, CouldNotConnectToServer {
        Map<String, Object> data = Map.of(
            "className", scheduledClass.getClassName(),
            "courseId", scheduledClass.getCourseId(),
            "scheduledFor", scheduledClass.getScheduledFor()
        );
        JSONObject response = sendRequest("scheduleClass", sessionId, data);
        if (!response.optString("status").equals("ok")) {
            if (response.optString("message").equals("Unauthorized"))
                throw new UnauthorizedAccessException("Unauthorized access");
            else
                throw new RuntimeException("Failed to schedule class: " + response.optString("message"));
        }
        scheduledClass.setClassId(response.optJSONObject("data").getString("classId"));
    }

    public static List<ScheduledClass> getScheduledClassesTeacher(String sessionId) throws UnauthorizedAccessException, RuntimeException, CouldNotConnectToServer {
        JSONObject response = sendRequest("getScheduledClassesTeacher", sessionId);
        if (!response.optString("status").equals("ok")) {
            if (response.optString("message").equals("Unauthorized"))
                throw new UnauthorizedAccessException("Unauthorized access");
            else
                throw new RuntimeException("Failed to get scheduled classes: " + response.optString("message"));
        }
        JSONObject data = response.optJSONObject("data");
        JSONArray scheduledClassesJsonArray =  data.optJSONArray("scheduledClasses");
        List<ScheduledClass> scheduledClasses = new ArrayList<>();
        for (Object obj : scheduledClassesJsonArray) {
            JSONObject classJson = (JSONObject) obj;
            ScheduledClass scheduledClass = new ScheduledClass(classJson.optString("classId"));
            scheduledClass.setClassName(classJson.optString("className"));
            scheduledClass.setClassId(classJson.optString("scheduledClassId"));
            scheduledClass.setCourseId(classJson.optString("courseId"));
            scheduledClass.setCreatedBy(classJson.optString("createdBy"));
            scheduledClass.setCourseCode(classJson.optString("courseCode"));
            scheduledClass.setScheduledFor(LocalDateTime.parse(classJson.optString("scheduledFor")));
            scheduledClasses.add(scheduledClass);
        }
        return scheduledClasses;
    }


    public static List<ScheduledClass> getScheduledClassesStudent(String sessionId) throws UnauthorizedAccessException, RuntimeException, CouldNotConnectToServer {
        JSONObject response = sendRequest("getScheduledClassesStudent", sessionId);
        if (!response.optString("status").equals("ok")) {
            if (response.optString("message").equals("Unauthorized"))
                throw new UnauthorizedAccessException("Unauthorized access");
            else
                throw new RuntimeException("Failed to get scheduled classes: " + response.optString("message"));
        }
        JSONObject data = response.optJSONObject("data");
        List<ScheduledClass> scheduledClasses = new ArrayList<>();
        for (Object obj : data.optJSONArray("scheduledClasses")) {
            JSONObject classJson = (JSONObject) obj;
            ScheduledClass scheduledClass = new ScheduledClass(classJson.optString("classId"));
            scheduledClass.setClassName(classJson.optString("className"));
            scheduledClass.setCourseId(classJson.optString("courseId"));
            scheduledClass.setCreatedBy(classJson.optString("createdBy"));
            scheduledClass.setCourseCode(classJson.optString("courseCode"));
            scheduledClass.setScheduledFor(LocalDateTime.parse(classJson.optString("scheduledFor")));
            scheduledClasses.add(scheduledClass);
        }
        return scheduledClasses;
    }

    public static List<LiveClass> getLiveClasses(String sessionId) throws UnauthorizedAccessException, RuntimeException, CouldNotConnectToServer {
        JSONObject response = sendRequest("getLiveClasses", sessionId);
        if (!response.optString("status").equals("ok")) {
            if (response.optString("message").equals("Unauthorized"))
                throw new UnauthorizedAccessException("Unauthorized access");
            else
                throw new RuntimeException("Failed to get live classes: " + response.optString("message"));
        }
        JSONObject data = response.optJSONObject("data");
        JSONArray liveClassesJsonArray = data.optJSONArray("liveClasses");
        List<LiveClass> liveClasses = new ArrayList<>();
        for (Object obj : liveClassesJsonArray) {
            JSONObject classJson = (JSONObject) obj;
            LiveClass liveClass = new LiveClass(classJson.optString("liveClassId"));
            ScheduledClass scheduledClass = new ScheduledClass(classJson.optString("scheduledClassId"));
            
            scheduledClass.setClassName(classJson.optString("className"));
            scheduledClass.setCourseId(classJson.optString("courseId"));
            scheduledClass.setCreatedBy(classJson.optString("createdBy"));
            scheduledClass.setCourseCode(classJson.optString("courseCode"));
            scheduledClass.setScheduledFor(LocalDateTime.parse(classJson.optString("scheduledFor")));
            liveClass.setScheduledClass(scheduledClass);

            liveClass.setLiveClassId(classJson.optString("liveClassId"));
            liveClass.setTeacherIp(classJson.optString("teacherIp"));
            liveClass.setTeacherVideoPort(classJson.optInt("teacherVideoPort"));
            liveClass.setTeacherAudioPort(classJson.optInt("teacherAudioPort"));
            liveClass.setTeacherScreenPort(classJson.optInt("teacherScreenPort"));
            
            liveClasses.add(liveClass);
        }
        return liveClasses;
    }


    public static LiveClass startClass(String sessionId, ScheduledClass scheduledClass, String teacherIp, int teacherVideoPort, int teacherAudioPort, int teacherScreenPort) throws UnauthorizedAccessException, RuntimeException, CouldNotConnectToServer {
        Map<String, Object> data = Map.of(
                "scheduledClassId", scheduledClass.getClassId(),
                "teacherIp", teacherIp,
                "teacherVideoPort", teacherVideoPort,
                "teacherAudioPort", teacherAudioPort,
                "teacherScreenPort", teacherScreenPort
        );
        JSONObject response = sendRequest("startClass", sessionId, data);
        if (!response.optString("status").equals("ok")) {
            if (response.optString("message").equals("Unauthorized"))
                throw new UnauthorizedAccessException("Unauthorized access");
            else
                throw new RuntimeException("Failed to start live class: " + response.optString("message"));
        }
        JSONObject liveClassJson = response.optJSONObject("data");
        LiveClass liveClass = new LiveClass(liveClassJson.getString("liveClassId"));
        
        return liveClass;
    }

    public static void pingClass(String sessionId, LiveClass liveClass) throws UnauthorizedAccessException, RuntimeException, CouldNotConnectToServer {
        Map<String, Object> data = Map.of(
                "liveClassId", liveClass.getLiveClassId()
        );
        JSONObject response = sendRequest("pingClass", sessionId, data);
        if (!response.optString("status").equals("ok")) {
            if (response.optString("message").equals("Unauthorized"))
                throw new UnauthorizedAccessException("Unauthorized access");
            else
                throw new RuntimeException("Failed to ping live class: " + response.optString("message"));
            
        }
    }


    public static void joinClass(String sessionId, LiveClass liveClass) throws UnauthorizedAccessException, RuntimeException, CouldNotConnectToServer {
        Map<String, Object> data = Map.of(
                "liveClassId", liveClass.getLiveClassId()
        );
        JSONObject response = sendRequest("joinClass", sessionId, data);
        if (!response.optString("status").equals("ok")) {
            if (response.optString("message").equals("Unauthorized"))
                throw new UnauthorizedAccessException("Unauthorized access");
            else
                throw new RuntimeException("Failed to join live class: " + response.optString("message"));
        }
        JSONObject dataJson = response.optJSONObject("data");
        liveClass.setTeacherIp(dataJson.optString("teacherIp"));
        liveClass.setTeacherVideoPort(dataJson.optInt("teacherVideoPort"));
        liveClass.setTeacherAudioPort(dataJson.optInt("teacherAudioPort"));
        liveClass.setTeacherScreenPort(dataJson.optInt("teacherScreenPort"));
        
    }


    public static List<ScheduledClass> getScheduledClassesOfThisMonth(String sessionId) throws UnauthorizedAccessException, RuntimeException, CouldNotConnectToServer {
        JSONObject response = sendRequest("getScheduledClassesOfThisMonth", sessionId);
        if (!response.optString("status").equals("ok")) {
            if (response.optString("message").equals("Unauthorized"))
                throw new UnauthorizedAccessException("Unauthorized access");
            else
                throw new RuntimeException("Failed to get scheduled classes of this month: " + response.optString("message"));
        }
        JSONObject dataJson = response.optJSONObject("data");
        JSONArray scheduledClassesJsonArray = dataJson.optJSONArray("scheduledClasses");
        List<ScheduledClass> scheduledClasses = new ArrayList<>();
        for (Object obj : scheduledClassesJsonArray) {
            JSONObject classJson = (JSONObject) obj;
            ScheduledClass scheduledClass = new ScheduledClass(classJson.optString("classId"));
            scheduledClass.setClassName(classJson.optString("className"));
            scheduledClass.setClassId(classJson.optString("classId"));
            scheduledClass.setScheduledFor(LocalDateTime.parse(classJson.optString("scheduledFor")));
            scheduledClasses.add(scheduledClass);
        }
        return scheduledClasses;
    }


    public static List<ExamScript> getScheduledExamsOfThisMonth(String sessionId) throws UnauthorizedAccessException, RuntimeException, CouldNotConnectToServer {
        JSONObject response = sendRequest("getScheduledExamsOfThisMonth", sessionId);
        if (!response.optString("status").equals("ok")) {
            if (response.optString("message").equals("Unauthorized"))
                throw new UnauthorizedAccessException("Unauthorized access");
            else
                throw new RuntimeException("Failed to get scheduled exams of this month: " + response.optString("message"));
        }
        JSONObject dataJson = response.optJSONObject("data");
        JSONArray examScriptsJsonArray = dataJson.optJSONArray("scheduledExams");
        List<ExamScript> examScripts = new ArrayList<>();
        for (Object obj : examScriptsJsonArray) {
            JSONObject examScriptJson = (JSONObject) obj;
            ExamScript examScript = new ExamScript(examScriptJson.optString("examScriptId"));
            examScript.setTopicName(examScriptJson.optString("topicName"));
            examScript.setScheduledFor(LocalDateTime.parse(examScriptJson.optString("scheduledFor")));
            examScripts.add(examScript);
        }
        return examScripts;
    }


    public static void changeUserRole(String sessionId, String userId, String newRole) throws UnauthorizedAccessException, RuntimeException, CouldNotConnectToServer {
        Map<String, Object> data = Map.of("targetUserId", userId, "newRole", newRole);
        JSONObject response = sendRequest("changeUserRole", sessionId, data);
        if (!response.optString("status").equals("ok")) {
            if (response.optString("message").equals("Unauthorized"))
                throw new UnauthorizedAccessException("Unauthorized access");
            else
                throw new RuntimeException("Failed to change user role: " + response.optString("message"));
        }
    }
}





    




