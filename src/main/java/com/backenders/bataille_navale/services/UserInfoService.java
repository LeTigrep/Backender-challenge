package com.backenders.bataille_navale.services;
import com.backenders.bataille_navale.entities.UserInfo;
import com.backenders.bataille_navale.entities.User;
import io.jsonwebtoken.lang.Strings;
import lombok.Data;
import lombok.Getter;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AuthenticationManager;
import com.backenders.bataille_navale.repositories.IUserInfoRepository;
import com.backenders.bataille_navale.repositories.IUserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Data
public class UserInfoService implements IUserInfoService{

    @Autowired
    private IUserInfoRepository userInfoRepository;
    @Autowired
    private JwtService jwtService;
    @Autowired
    private CustomUserDetailsService customUserDetailsService;
    @Autowired
    private IUserRepository userRepository;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private PasswordEncoder encoder ;// Injection du PasswordEncoder
    @Autowired
    private EmailsUtils emailsUtils;
    @Autowired
    private PasswordEncoder passwordEncoder;

    public boolean isEmailPresent(String email){
        return userInfoRepository.findByEmail(email).isPresent();
    }


    private static final String EMAIL_REGEX = "^[a-zA-Z0-9_!#$%&'*+/=?`{|}~^.-]+@[a-zA-Z0-9.-]+$";



    @Override
    public ResponseEntity<String> updateEmail(String username,String newEmail) {
        try{
            Optional<User> user = userRepository.findByUsername(username);
            if(user.isPresent()){
                UserInfo userInfo = user.get().getUserInfo();
                userInfo.setEmail(newEmail);
                userInfoRepository.save(userInfo);
                return ResponseEntity.ok().body("User updated successfully");
            }
            return new ResponseEntity<>("{\"message\": \"Fail to update the email.!\"}",HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public ResponseEntity<Map<String, String>> updatePasswd(String aPasswd, String nPasswd, HttpServletRequest request) {
        // Vérification de l'en-tête Authorization
        String authHeader = request.getHeader("Authorization");
        String token = null;
        String username = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
            username = jwtService.extractUsername(token);
            // Charger les données de l'utilisateur
            UserDetails userDetails = customUserDetailsService.loadUserByUsername(username);


            if (!jwtService.validateToken(token, userDetails)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Invalid token."));
            }
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Authorization header missing or invalid."));
        }

        // Vérifier l'ancien mot de passe
        try {
            // Vérifier la longueur du nouveau mot de passe
            if (nPasswd.length() < 8) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "New password must be at least 8 characters long."));
            }
            if (aPasswd.equals(nPasswd)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "New password must be different from the current password."));
            }
            UsernamePasswordAuthenticationToken authRequest = new UsernamePasswordAuthenticationToken(username, aPasswd);
            Authentication authentication = authenticationManager.authenticate(authRequest);

            Optional<User> userOptional = userRepository.findByUsername(username);
            if (userOptional.isPresent()) {
                User user = userOptional.get();
                UserInfo userInfo = user.getUserInfo();


                String hashedNewPassword = encoder.encode(nPasswd);
                userInfo.setPassword(hashedNewPassword);
                userInfoRepository.save(userInfo);


                String newToken = jwtService.generateToken(username);


                return ResponseEntity.ok(Map.of(
                        "message", "Password updated successfully.",
                        "token", newToken
                ));
            } else {
                // Si l'utilisateur n'existe pas, renvoie un statut 404
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found."));
            }
        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", "Invalid current password."));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("message", "Something went wrong during password update."));
        }
    }

    @Override
    public ResponseEntity<String> forgotPassword(Map<String, String> requestMap) {
        try{
            UserInfo userInfo = userInfoRepository.findByEmail(requestMap.get("email")).orElse(null);
            if(!Objects.isNull(userInfo) && !userInfo.getEmail().isEmpty()) {
                String password = PasswordGenerator.generateRandomPassword();
                emailsUtils.forgotMail(userInfo.getEmail(), "Your new password by Bataille Navale is : ", password);
                userInfo.setPassword(encoder.encode(password));
                userInfoRepository.save(userInfo);
                return new ResponseEntity<>("{\"message\": \"The email was sent!\"}",HttpStatus.OK);
            }
            return new ResponseEntity<>("{\"message\": \"Check your email for credentials please!\"}",HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}




