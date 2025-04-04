package pdl.backend;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final ImageDao imageDao;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthController(ImageDao imageDao, BCryptPasswordEncoder passwordEncoder) {
        this.imageDao = imageDao;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpServletRequest request) {

        return ResponseEntity.ok("Déconnexion réussie");
    }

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
                Map<String, String> response = new HashMap<>();
                response.put("message", "Connexion réussie");
                response.put("username", username); // Ajout du nom d'utilisateur
                return ResponseEntity.ok(response);
            }
            return ResponseEntity.status(401).body(Map.of("error", "Identifiants incorrects"));
        } catch (EmptyResultDataAccessException e) {
            return ResponseEntity.status(401).body(Map.of("error", "Identifiants incorrects"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Erreur serveur"));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(
            @RequestParam String username,
            @RequestParam String password) {

        String hashedPassword = passwordEncoder.encode(password);

        try {
            // Vérification existence utilisateur (version alternative)
            List<Integer> results = imageDao.getConn().query(
                    "SELECT 1 FROM users WHERE username = ?",
                    new Object[] { username },
                    (rs, rowNum) -> rs.getInt(1));

            if (!results.isEmpty()) {
                return ResponseEntity.badRequest().body("Nom d'utilisateur déjà pris");
            }

            // Insertion
            int rows = imageDao.getConn().update(
                    "INSERT INTO users (username, password) VALUES (?, ?)",
                    username, hashedPassword);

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