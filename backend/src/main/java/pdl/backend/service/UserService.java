package pdl.backend.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import pdl.backend.models.User;
import pdl.backend.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserService(UserRepository userRepository){
        this.userRepository = userRepository;
    } 

    public User registUser(String username, String password){
        if(userRepository.findByUsername(username).isPresent()){
            throw new RuntimeException("l'Username existe déjà !");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        return userRepository.save(user);
    } 

    public User findbyUsername(String username){
        return userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found !"));
    }
}  