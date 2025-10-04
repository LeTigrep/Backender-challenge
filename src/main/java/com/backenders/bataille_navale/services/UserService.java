package com.backenders.bataille_navale.services;

import com.backenders.bataille_navale.entities.User;
import com.backenders.bataille_navale.entities.UserInfo;
import com.backenders.bataille_navale.enums.Rank;
import com.backenders.bataille_navale.repositories.IUserInfoRepository;
import com.backenders.bataille_navale.repositories.IUserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.UserDetails;

import javax.swing.text.html.Option;
import java.sql.Date;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Map;
import java.util.Optional;

@Service
public class UserService implements IUserService {
    @Autowired
    private CustomUserDetailsService customUserDetailsService;
    @Autowired
    private IUserRepository userRepository;
    @Autowired
    private IUserInfoRepository userInfoRepository;
    @Autowired
    private PasswordEncoder encoder;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private JwtService jwtService;

    private static final String EMAIL_REGEX = "^[a-zA-Z0-9_!#$%&'*+/=?`{|}~^.-]+@[a-zA-Z0-9.-]+$";

    @Override
    public ResponseEntity<Map<String, String>> login(Map<String, String> requestMap) {
        try {
            // Vérifier la présence des clés "username" et "password"
            if (!requestMap.containsKey("username") || !requestMap.containsKey("password")) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Username and password must be provided."));
            }

            String username = requestMap.get("username");
            String password = requestMap.get("password");

            // Log in using username and password
            UsernamePasswordAuthenticationToken authRequest = new UsernamePasswordAuthenticationToken(username, password);
            Authentication authentication = authenticationManager.authenticate(authRequest);

            // Si l'authentification réussit, générer le token
            String token = jwtService.generateToken(username);
            User user = userRepository.findByUsername(username).orElse(null);
            assert user != null;
            return ResponseEntity.ok()
                    .body(Map.of("token", token,"userId",user.getId().toString()));

        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid username or password!"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Something went wrong during login."));
        }
    }

    @Override
    public ResponseEntity<Map<String, String>> register(Map<String, String> requestMap) {
        try {
            String username = requestMap.get("username");
            String email = requestMap.get("email");
            String password = requestMap.get("password");
            // Username
            if (username == null || username.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Invalid UserName!"));
            }
            if (userRepository.findByUsername(username).isPresent()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Username already exists!"));
            }
            // Email
            if (email == null || email.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Invalid Email!"));
            }
            Pattern pattern = Pattern.compile(EMAIL_REGEX);
            Matcher matcher = pattern.matcher(email);
            if (!matcher.matches()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Invalid email format!"));
            }
            if (userInfoRepository.findByEmail(email).isPresent()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Email already exists!"));
            }
            // Password
            if (password == null || password.length() < 8) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Invalid Password: password is at least 8 characters."));
            }
            String hashedPassword = encoder.encode(password);

            // User object
            User user = new User();
            user.setUsername(username);
            user.setRegistrationDate(new Date(System.currentTimeMillis()));
            user.setUserRank(Rank.unrated);
            user.setScore(0.0);
            user.setBot(false);
            userRepository.save(user);

            // UserInfo object
            UserInfo userInfo = new UserInfo();
            userInfo.setUser(user);
            userInfo.setEmail(email);
            userInfo.setPassword(hashedPassword);
            userInfoRepository.save(userInfo);

            String token = jwtService.generateToken(username);
            User userExists = userRepository.findByUsername(username).orElse(null);
            assert userExists != null;
            return ResponseEntity.ok()
                    .body(Map.of("token", token,"userId",userExists.getId().toString()));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Something went wrong during registration."));
        }
    }

    //to test authenticated access to protected data only logged in should be able to access
    public ResponseEntity<String> getAuthorizedMessage() {
        return ResponseEntity.ok()
                .body("Authorized access granted!");
    }
    @Override
    public ResponseEntity<Map<String, String>> deleteUser(HttpServletRequest request) {
        // Vérification de l'en-tête Authorization
        String authHeader = request.getHeader("Authorization");
        String token = null;
        String username = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
            username = jwtService.extractUsername(token);

            // Charger les données de l'utilisateur
            UserDetails userDetails = customUserDetailsService.loadUserByUsername(username);

            // Vérifier si le token est valide
            if (!jwtService.validateToken(token, userDetails)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Invalid token."));
            }

        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Authorization header missing or invalid."));
        }

        // Récupérer l'utilisateur à partir de l'identifiant
        Optional<User> userOptional = userRepository.findByUsername(username);
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            userRepository.delete(user);
            return ResponseEntity.ok(Map.of("message", "User account deleted successfully."));
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found."));
        }
    }

    @Override
    public ResponseEntity<User> getUserById(Integer id) {
        Optional<User> userOptional = userRepository.findById(id);

        if (userOptional.isPresent()) {
            User user = userOptional.get();

            if (user.getUserInfo() == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
            }
            return ResponseEntity.ok(user);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

    @Override
    public ResponseEntity<String> updateUsername(String oldUsername, String newUsername) {
        try{
            Optional<User> user = userRepository.findByUsername(oldUsername);
            if(user.isPresent()) {
                user.get().setUsername(newUsername);
                userRepository.save(user.get());
                return ResponseEntity.ok("{\"message\": \"Username updated successfully.\"}");
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("{\"message\": \"User not found.\"}");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    public boolean isUsernamePresent(String username) {
        return userRepository.findByUsername(username).isPresent();
    }
}