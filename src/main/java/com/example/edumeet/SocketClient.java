package com.example.edumeet;

import java.io.*;
import java.net.*;
import java.util.Map;

import org.json.JSONObject;

public class SocketClient {

    public static JSONObject retriever(Map<String,Object> map) {
        try (
                Socket socket = new Socket("localhost", 9999);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {
                    

                    JSONObject req = new JSONObject(map);
                    //System.out.println("Sending: " + req.toString());
            out.println(req.toString());

            String responseLine = in.readLine();
            JSONObject res = new JSONObject(responseLine);
            return res;
           // System.out.println("Response: " + res.toString(4));

        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
