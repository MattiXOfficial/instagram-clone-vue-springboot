package pdl.backend.ai;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class GeminiService {

    /*
     * Class permettant d'appeler Google Gemini pour générer l'image 
     * à partir du prompt envoyé du frontend
     * utilisé avec un appel REST
     * Ici on utilise Gemini 2.0 Flash Experimental car gratuit
     * Documentation : https://ai.google.dev/gemini-api/docs/image-generation?hl=fr
     *                 https://ai.google.dev/gemini-api/docs/api-key?hl=fr
     */

    private final String API_KEY = "VOTRE_CLE_API"; //A MODIFIER AVEC VOTRE CLE API
    private final String ENDPOINT = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash-exp-image-generation:generateContent?key=" + API_KEY;

    /*
     * Fonction qui envoi requete à Gemini
     * retourne une Map contenant l'image (base64) et texte généré
     * Voir documentation
     */
    public Map<String, String> generateImage(String prompt) throws IOException, InterruptedException {
        HttpClient client = HttpClient.newHttpClient();

        //Corps de la requête
        String requestBody = """
            {
              "contents": [{
                "parts": [
                  {"text": "%s"}
                ]
              }],
              "generationConfig": {
                "responseModalities": ["Text", "Image"]
              }
            }
        """.formatted(prompt);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(ENDPOINT))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        //On "map" le Json renoye par Gemini
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(response.body());

        //On recupére l'image en base64 ainsi que le text
        String image = root.findValue("data").asText();
        String text = root.findValue("text") != null ? root.findValue("text").asText() : "";

        //On renvoie les données sous forme d'une map avec image et text
        Map<String, String> result = new HashMap<>();
        result.put("image", image);
        result.put("text", text);
        return result;
    }
}