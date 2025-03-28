package pdl.backend.controllers;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import pdl.backend.models.User;
import pdl.backend.service.UserService;

import java.util.Map;

@RestController
@RequestMapping("/auth") 
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService){
        this.userService = userService;
    } 

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> userMap){
        String username = userMap.get("username");
        String password = userMap.get("password");
        User user = userService.registUser(username, password);
        return ResponseEntity.ok("User register OK !");
    }  
}