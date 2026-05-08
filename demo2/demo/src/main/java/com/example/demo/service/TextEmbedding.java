package com.example.demo.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.springframework.stereotype.Service;


import java.io.IOException;
@Service
public class TextEmbedding {
    public double[] getEmbedding(String text) throws IOException {
        OkHttpClient client = new OkHttpClient();
        MediaType JSON = MediaType.get("application/json; charset=utf-8");
        String json = "{\"texts\":[\"" + text + "\"]}";
        RequestBody body = RequestBody.create(json, JSON);
        Request request = new Request.Builder()
                .url("http://localhost:5000/embed")
                .post(body)
                .build();
        Response response = client.newCall(request).execute();
        String respBody = response.body().string();
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(respBody);

        // Extract embeddings[0]
        JsonNode arr = root.get("embeddings").get(0);

        double[] vector = new double[arr.size()];
        for (int i = 0; i < arr.size(); i++) {
            vector[i] = arr.get(i).asDouble();
        }

        return vector;
    }
}
