package pdl.backend;
import okhttp3.*;
import org.json.JSONObject;
import java.io.IOException;

public class OpenAIGenerator {
    private static final String API_KEY = "VOTRE_CLE_API_OPENAI"; //Changer avec votre clé
    private static final String ENDPOINT = "https://api.openai.com/v1/images/generations";

    public String generateImage_OpenAI(String prompt) throws IOException {
        OkHttpClient client = new OkHttpClient();

        JSONObject json = new JSONObject();
        json.put("model", "dall-e-2"); // Ajout du modèle
        json.put("prompt", prompt);
        json.put("n", 1);
        json.put("size", "1024x1024"); // Taille requise pour DALL-E 3

        RequestBody body = RequestBody.create(
            json.toString(), 
            MediaType.get("application/json")
        );

        Request request = new Request.Builder()
            .url(ENDPOINT)
            .post(body)
            .addHeader("Authorization", "Bearer " + API_KEY)
            .addHeader("Content-Type", "application/json")
            .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                // Meilleure gestion des erreurs
                String errorBody = response.body() != null ? response.body().string() : "No error body";
                throw new IOException("API Error: " + response.code() + " - " + errorBody);
            }
            
            String jsonResponse = response.body().string();
            JSONObject jsonObj = new JSONObject(jsonResponse);
            return jsonObj.getJSONArray("data").getJSONObject(0).getString("url");
        }
    }
}