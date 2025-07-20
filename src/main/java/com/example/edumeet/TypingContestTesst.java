package com.example.edumeet;

import com.google.gson.Gson;

import java.io.*;
import java.net.*;
import java.util.*;

class apiResponse {
    public List<String> words;
    void fetchWordsFromAPI() {
        words = new ArrayList<>();

        try {

            URL url = new URL("https://random-word-api.herokuapp.com/word?number=10");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();


            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);


            int statusCode = connection.getResponseCode();
            if (statusCode != 200) {
                System.out.println("Error: Unable to fetch data. HTTP status code: " + statusCode);
                return;
            }


            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            String line;
            StringBuilder response = new StringBuilder();
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();


          //  System.out.println("API Response: " + response.toString());


            Gson gson = new Gson();
            String[] wordsArray = gson.fromJson(response.toString(), String[].class);
            words.addAll(Arrays.asList(wordsArray));


        } catch (ProtocolException e) {
            throw new RuntimeException(e);
        } catch (MalformedURLException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }
}


public class TypingContestTesst {



    public static void main(String[] args) {
        apiResponse apiResponse = new apiResponse();
        apiResponse.fetchWordsFromAPI();
        List<String> words = apiResponse.words;

        System.out.println(words);
    }





}
