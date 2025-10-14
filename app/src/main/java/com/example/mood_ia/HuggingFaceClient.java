package com.example.mood_ia;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class HuggingFaceClient {

    // ✅ Lien vers le modèle public Hugging Face
    private static final String API_URL = "https://api-inference.huggingface.co/models/nlptown/bert-base-multilingual-uncased-sentiment";

    // 🔐 À remplacer par ton vrai token Hugging Face (ex: "Bearer hf_abc123...")
    private static final String API_TOKEN = "Bearer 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";

    // ✅ Interface pour gérer le retour asynchrone
    public interface EmotionCallback {
        void onSuccess(String sentiment);
        void onFailure(Exception e);
    }

    // ✅ Méthode d’analyse via l’API
    public static void analyzeText(String text, EmotionCallback callback) {
        OkHttpClient client = new OkHttpClient();

        // Préparation du JSON envoyé à l’API
        String json = "{\"inputs\": \"" + text.replace("\"", "\\\"") + "\"}";

        Request request = new Request.Builder()
                .url(API_URL)
                .addHeader("Authorization", API_TOKEN)
                .post(RequestBody.create(json, MediaType.parse("application/json")))
                .build();

        // Envoi de la requête asynchrone
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                // ✅ Cast obligatoire car interface attend Exception
                callback.onFailure((Exception) e);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) {
                    callback.onFailure(new Exception("Réponse inattendue : " + response));
                    return;
                }

                String responseBody = response.body().string();

                try {
                    // ✅ Parsing du JSON de retour
                    JsonArray array = JsonParser.parseString(responseBody).getAsJsonArray();
                    JsonObject topPrediction = array.get(0).getAsJsonArray().get(0).getAsJsonObject();
                    String label = topPrediction.get("label").getAsString();

                    // ✅ Renvoi du label (ex: "5 stars", "2 stars", etc.)
                    callback.onSuccess(label);

                } catch (Exception e) {
                    callback.onFailure(e);
                }
            }
        });
    }
}
