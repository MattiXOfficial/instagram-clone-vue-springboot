package pdl.backend;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final ImageDao imageDao;

    public AuthController(ImageDao imageDao) {
        this.imageDao = imageDao;
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(
            @RequestParam String username, 
            @RequestParam String password) {
        
        try {
            Integer userId = imageDao.getConn().queryForObject(
                "SELECT id FROM users WHERE username = ? AND password = ?",
                new Object[]{username, password},
                Integer.class
            );

            if (userId != null) {
                return ResponseEntity.ok("Connexion réussie");
            }
            return ResponseEntity.status(401).body("Identifiants incorrects");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Erreur serveur");
        }
    }

    @PostMapping("/register")
public ResponseEntity<String> register(
        @RequestParam String username,
        @RequestParam String password) {
    
    try {
        // Vérification existence utilisateur (version alternative)
        List<Integer> results = imageDao.getConn().query(
            "SELECT 1 FROM users WHERE username = ?",
            new Object[]{username},
            (rs, rowNum) -> rs.getInt(1)
        );
        
        if (!results.isEmpty()) {
            return ResponseEntity.badRequest().body("Nom d'utilisateur déjà pris");
        }

        // Insertion
        int rows = imageDao.getConn().update(
            "INSERT INTO users (username, password) VALUES (?, ?)",
            username, password
        );
        
        if (rows == 1) {
            return ResponseEntity.ok("Utilisateur créé avec succès");
        } else {
            return ResponseEntity.badRequest().body("Échec de la création");
        }
    } catch (Exception e) {
        return ResponseEntity.badRequest().body("Erreur lors de la création: " + e.getMessage());
    }
}
}