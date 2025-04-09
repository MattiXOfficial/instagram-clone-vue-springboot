package pdl.backend.ai;
import java.io.IOException;

import org.json.JSONObject;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class OpenAIGenerator {

    /*
     * Class permettant d'appeler Dall-E de OpenAI pour générer l'image 
     * à partir du prompt envoyé du frontend
     * utilisé avec un appel REST
     * Malheuresement je n'ai pas pu tester réelment car l'API est payante...
     * Du coup normalement c'est censé fonctionné car j'ai bien l'API qui me repond avec un message 
     * d'erreur de type :
     * "code": "billing_hard_limit_reached",
        "message": "Billing hard limit has been reached",
     * Je me suis basée encore sur le code d'example Curl 
     * Documentation : https://platform.openai.com/docs/api-reference/images
     */
    private static final String API_KEY = "VOTRE_CLE_API_OPENAI"; //A MODIFIER AVEC VOTRE CLE API
    private static final String ENDPOINT = "https://api.openai.com/v1/images/generations";

    public String generateImage_OpenAI(String prompt) throws IOException {
        OkHttpClient client = new OkHttpClient();

        //On construit le corps de la requête avec les paramètres pour Dall-E
        JSONObject json = new JSONObject();
        json.put("model", "dall-e-2"); // Ajout du modèle soit Dall-E2 ou 3 
        json.put("prompt", prompt);
        json.put("n", 1);
        json.put("size", "1024x1024"); // definit taille de l'image généré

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
                // gestion des erreurs
                String errorBody = response.body() != null ? response.body().string() : "No error body";
                throw new IOException("API Error: " + response.code() + " - " + errorBody);
            }
            
            String jsonResponse = response.body().string();
            JSONObject jsonObj = new JSONObject(jsonResponse);
            return jsonObj.getJSONArray("data").getJSONObject(0).getString("url");
        }
    }
}