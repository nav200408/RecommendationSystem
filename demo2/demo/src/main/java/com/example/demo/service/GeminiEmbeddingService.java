package com.example.demo.service;

import com.google.genai.Client;
import com.google.genai.types.Content;
import com.google.genai.types.ContentEmbedding;
import com.google.genai.types.EmbedContentConfig;
import com.google.genai.types.EmbedContentResponse;
import com.google.genai.types.Part;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;

@Service
public class GeminiEmbeddingService {

    // --- Configuration Constants ---
    // The standard Gemini Embedding model
    private static final String MODEL = "gemini-embedding-001";
    // Recommended dimension for the SOTA model (can be lowered to 768 or 1536 for storage efficiency)
    private static final int OUTPUT_DIM = 256;

    private final Client client;

    /**
     * Initializes the Gemini Client using the API key.
     * The API key can be set in application.properties and injected via @Value.
     * @param apiKey The Gemini API key from application.properties.
     */
    public GeminiEmbeddingService(@Value("${gemini.api.key}") String apiKey) {
        // Instantiate the client explicitly with the API key
        this.client = Client.builder().apiKey(apiKey).build();
    }

    /**
     * Generates a double array embedding for the given text using the standard Gemini API.
     * This method is specifically structured to embed a single string of text.
     *
     * @param text The input text to embed (e.g., a sentence, paragraph, or document).
     * @return A double array representing the embedding vector.
     */
    public double[] getEmbedding(String text) throws IOException {

        // 1. Create a Content object representing the single input text (sentence)
        Content singleContent = Content.fromParts(
                Part.fromText(text)
        );

        // 2. Configure the embedding request
        EmbedContentConfig config = EmbedContentConfig.builder()
                .outputDimensionality(OUTPUT_DIM)
                .build();

        // 3. Call the API
        EmbedContentResponse response = client.models.embedContent(
                MODEL,
                List.of(text), // Passing a list containing only the single sentence
                config
        );

        // 4. Extract the embedding vector (we know there will be exactly one result)
        if (response.embeddings().isEmpty()) {
            throw new IOException("API did not return any embeddings for the input text.");
        }

        // Get the single ContentEmbedding object from the response list
        ContentEmbedding embedding = response.embeddings().get().get(0);

        // Use the standard Java getter method (getValues()) to access the vector list.
        List<Float> embeddingValues = embedding.values().get();

        int size = embeddingValues.size();

        // Convert List<Double> to a primitive double[] array using a traditional loop
        double[] embeddingArray = new double[size];
        for (int i = 0; i < size; i++) {
            embeddingArray[i] = embeddingValues.get(i);
        }

        return embeddingArray;
    }



}