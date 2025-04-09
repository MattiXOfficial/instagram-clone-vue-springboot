package pdl.backend.utils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import pdl.backend.ImageDao;
import pdl.backend.ai.GeminiService;
import pdl.backend.ai.OpenAIGenerator;
import pdl.backend.ai.PromptRequest;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final ImageDao imageDao;
    private final BCryptPasswordEncoder passwordEncoder;
    

    public AuthController(ImageDao imageDao, BCryptPasswordEncoder passwordEncoder ) {
        this.imageDao = imageDao;
        this.passwordEncoder = passwordEncoder;
        
    }

    //Gemini AI generator
   @Autowired
    private GeminiService geminiService;

    @PostMapping("/generate-image-gemini")
    public ResponseEntity<Map<String, String>> generateImage(@RequestBody Map<String, String> body) {
        String prompt = body.get("prompt");
        try {
            Map<String, String> result = geminiService.generateImage(prompt);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    //OpenAI Dall-E generator
    @PostMapping("/generate-image-openai")
    public Map<String, String> generateImage_OpenAI(@RequestBody PromptRequest promptRequest) {
        Map<String, String> response = new HashMap<>();
        try {
            OpenAIGenerator generator = new OpenAIGenerator();
            String imageUrl = generator.generateImage_OpenAI(promptRequest.getPrompt());
            response.put("imageUrl", imageUrl);
        } catch (Exception e) {
            // Meilleure gestion des erreurs
            response.put("error", "Erreur de génération: " + e.getMessage());
            // Log détaillé côté serveur
            System.err.println("Erreur OpenAI: " + e.getMessage());
            e.printStackTrace();
        }
        return response;
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(
        @RequestBody Map<String, String> body,
        @RequestHeader("Authorization") String authHeader) {
        
        String username = body.get("username");
        String clientToken = authHeader.replace("Bearer ", "");
        
        //recupere token pour username pour checker si existe
        String serverToken = userTokens.get(username);
        
        if (serverToken == null || !serverToken.equals(clientToken)) {
            return ResponseEntity.status(401).body("Token invalide");
        }
        
        // supprime token du server
        userTokens.remove(username);
        return ResponseEntity.ok("Déconnexion réussie");
    }

    //creer une map pour stocker en local les token des user pour securise 
private final Map<String, String> userTokens = new ConcurrentHashMap<>();

@PostMapping("/login")
public ResponseEntity<Map<String, String>> login(
        @RequestParam String username,
        @RequestParam String password) {

    try {
        String storedHash = imageDao.getConn().queryForObject(
                "SELECT password FROM users WHERE username = ?",
                new Object[] { username },
                String.class);

        if (storedHash != null && passwordEncoder.matches(password, storedHash)) {
            // genere un token unique encode avec Bcrypt username+time
            String authToken = passwordEncoder.encode(username + System.currentTimeMillis());
            
            // stock dans la map le token
            userTokens.put(username, authToken);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Connexion réussie");
            response.put("username", username);
            response.put("authToken", authToken);
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.status(401).body(Map.of("error", "Identifiants incorrects"));
    } catch (EmptyResultDataAccessException e) {
        return ResponseEntity.status(401).body(Map.of("error", "Identifiants incorrects"));
    } catch (Exception e) {
        return ResponseEntity.status(500).body(Map.of("error", "Erreur serveur"));
    }
}

// test si le token est valide lors d'une requete
@GetMapping("/validate-token")
public ResponseEntity<?> validateToken(
        @RequestParam String username,
        @RequestParam String token) {
    
    String serverToken = userTokens.get(username);
    
    //check si token valide et exists
    if (serverToken != null && serverToken.equals(token)) {
        return ResponseEntity.ok().build();
    }
    
    return ResponseEntity.status(401).build();
}

@PostMapping("/register")
public ResponseEntity<Map<String, String>> register( 
        @RequestParam String username,
        @RequestParam String password) {

    //encode password avecBcrypt dans la BDD
    String hashedPassword = passwordEncoder.encode(password);
    Map<String, String> response = new HashMap<>();

    try {
        // test si user n'existe pas deja dans BDD
        List<Integer> results = imageDao.getConn().query(
                "SELECT 1 FROM users WHERE username = ?",
                new Object[] { username },
                (rs, rowNum) -> rs.getInt(1));

        if (!results.isEmpty()) {
            response.put("error", "Nom d'utilisateur déjà pris");
            return ResponseEntity.badRequest().body(response);
        }

        // sinon on ajoute user = creation compte
        int rows = imageDao.getConn().update(
                "INSERT INTO users (username, password) VALUES (?, ?)",
                username, hashedPassword);

        if (rows == 1) {
            response.put("message", "Utilisateur créé avec succès");
            return ResponseEntity.ok(response);
        } else {
            response.put("error", "Échec de la création");
            return ResponseEntity.badRequest().body(response);
        }
    } catch (Exception e) {
        response.put("error", "Erreur lors de la création: " + e.getMessage());
        return ResponseEntity.badRequest().body(response);
    }
}
}