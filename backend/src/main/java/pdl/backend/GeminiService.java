package pdl.backend;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.*;
import java.util.HashMap;
import java.util.Map;

@Service
public class GeminiService {

    private final String API_KEY = "AIzaSyA4HPsp39KupvEO4oYY29nARIZPeuEnXSI";
    private final String ENDPOINT = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash-exp-image-generation:generateContent?key=" + API_KEY;

    public Map<String, String> generateImage(String prompt) throws IOException, InterruptedException {
        HttpClient client = HttpClient.newHttpClient();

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

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(response.body());

        String image = root.findValue("data").asText();
        String text = root.findValue("text") != null ? root.findValue("text").asText() : "";

        Map<String, String> result = new HashMap<>();
        result.put("image", image);
        result.put("text", text);
        return result;
    }
}