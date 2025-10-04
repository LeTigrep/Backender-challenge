package com.backenders.bataille_navale;

import com.backenders.bataille_navale.entities.User;
import com.backenders.bataille_navale.entities.UserInfo;
import com.backenders.bataille_navale.repositories.IUserInfoRepository;
import com.backenders.bataille_navale.repositories.IUserRepository;
import com.backenders.bataille_navale.services.CustomUserDetailsService;
import com.backenders.bataille_navale.services.JwtService;
import com.backenders.bataille_navale.services.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

public class UserServiceTest {
    @Mock
    private CustomUserDetailsService customUserDetailsService;

    @Mock
    private IUserRepository userRepository;

    @Mock
    private IUserInfoRepository userInfoRepository;

    @Mock
    private PasswordEncoder encoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this); // Initialize mocks
    }

    //testing the login service
    @Test
    void Login_Authentication_OK() {
        String username = "Hicham";
        String password = "hicham";
        Map<String, String> requestMap = Map.of("username", username, "password", password);
        Authentication mockAuthentication = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(mockAuthentication);
        when(jwtService.generateToken(username)).thenReturn("mockToken");
        User mockUser = mock(User.class);
        when(mockUser.getId()).thenReturn(1);
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(mockUser));
        ResponseEntity<Map<String, String>> response = userService.login(requestMap);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().containsKey("token"));
        assertEquals("mockToken", response.getBody().get("token"));
        assertEquals("1", response.getBody().get("userId"));  // Verify the user ID is returned
    }


    @Test
    void Login_InvalidPassword() {
        String username = "Hicham";
        String password = "Hicham123";
        Map<String, String> requestMap = Map.of("username", username, "password", password);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new AuthenticationException("Invalid username or password") {
                });
        ResponseEntity<Map<String, String>> response = userService.login(requestMap);
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertTrue(response.getBody().containsKey("error"));
        assertEquals("Invalid username or password!", response.getBody().get("error"));
    }

    @Test
    void Login_InvalidUsername() {
        String username = "Hichame";
        String password = "Hicham";
        Map<String, String> requestMap = Map.of("username", username, "password", password);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new AuthenticationException("Invalid username or password") {
                });
        ResponseEntity<Map<String, String>> response = userService.login(requestMap);
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertTrue(response.getBody().containsKey("error"));
        assertEquals("Invalid username or password!", response.getBody().get("error"));
    }

    @Test
    void Login_MissingPassword() {
        String username = "Hicham";
        Map<String, String> requestMap = Map.of("username", username);
        ResponseEntity<Map<String, String>> response = userService.login(requestMap);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().containsKey("error"));
        assertEquals("Username and password must be provided.", response.getBody().get("error"));
    }

    @Test
    void Login_MissingUsername() {
        String password = "Hicham";
        Map<String, String> requestMap = Map.of("password", password);
        ResponseEntity<Map<String, String>> response = userService.login(requestMap);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().containsKey("error"));
        assertEquals("Username and password must be provided.", response.getBody().get("error"));
    }

    @Test
    void Login_MissingCredentials() {
        Map<String, String> requestMap = new HashMap<>();
        ResponseEntity<Map<String, String>> response = userService.login(requestMap);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().containsKey("error"));
        assertEquals("Username and password must be provided.", response.getBody().get("error"));
    }

    @Test
    void Login_InternalServerError() {
        String username = "Bouchra";
        String password = "herPassword";
        Map<String, String> requestMap = Map.of("username", username, "password", password);
        when(authenticationManager.authenticate(any())).thenThrow(new RuntimeException("Mocked exception"));
        ResponseEntity<Map<String, String>> response = userService.login(requestMap);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().containsKey("message"));
        assertEquals("Something went wrong during login.", response.getBody().get("message"));
    }

    @Test
    void Register_UsernameInvalid() {
        String username = "";
        String password = "herPassword";
        String email = "Bouchraaaaaaaaaaaaaaaa@gmail.com";
        Map<String, String> requestMap = Map.of("username", username, "email", email, "password", password);
        ResponseEntity<Map<String, String>> response = userService.register(requestMap);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().containsKey("message"));
        assertEquals("Invalid UserName!", response.getBody().get("message"));
    }

    @Test
    void Register_UsernameNotProvided() {
        String password = "herPassword";
        String email = "Bouchraaaaaaaaaaaaaaaa@gmail.com";
        Map<String, String> requestMap = Map.of("email", email, "password", password);
        ResponseEntity<Map<String, String>> response = userService.register(requestMap);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().containsKey("message"));
        assertEquals("Invalid UserName!", response.getBody().get("message"));
    }

    @Test
    void Register_UsernameTaken() {
        String username = "Hicham";
        String password = "herPassword";
        String email = "Bouchraaaaaaaaaaaaaaaa@gmail.com";
        Map<String, String> requestMap = Map.of("username", username, "email", email, "password", password);
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(new User()));
        ResponseEntity<Map<String, String>> response = userService.register(requestMap);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().containsKey("message"));
        assertEquals("Username already exists!", response.getBody().get("message"));
    }

    @Test
    void Register_EmailEmpty() {
        String username = "Bouchra";
        String password = "herPassword";
        String email = "";
        Map<String, String> requestMap = Map.of("username", username, "email", email, "password", password);
        ResponseEntity<Map<String, String>> response = userService.register(requestMap);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().containsKey("message"));
        assertEquals("Invalid Email!", response.getBody().get("message"));
    }

    @Test
    void Register_EmailNotProvided() {
        String username = "Bouchra";
        String password = "herPassword";
        Map<String, String> requestMap = Map.of("username", username, "password", password);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new RuntimeException("Unexpected error"));
        ResponseEntity<Map<String, String>> response = userService.register(requestMap);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().containsKey("message"));
        assertEquals("Invalid Email!", response.getBody().get("message"));
    }

    @Test
    void Register_EmailInvalid() {
        String username = "Bouchra";
        String password = "herPassword";
        String email = "thisIsMyEmail";
        Map<String, String> requestMap = Map.of("username", username, "email", email, "password", password);
        ResponseEntity<Map<String, String>> response = userService.register(requestMap);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().containsKey("message"));
        assertEquals("Invalid email format!", response.getBody().get("message"));
    }

    @Test
    void Register_EmailTaken() {
        String username = "Bouchra";
        String password = "herPassword";
        String email = "hicham20359@gmail.com";
        Map<String, String> requestMap = Map.of("username", username, "email", email, "password", password);
        when(userInfoRepository.findByEmail(email)).thenReturn(Optional.of(new UserInfo()));
        ResponseEntity<Map<String, String>> response = userService.register(requestMap);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().containsKey("message"));
        assertEquals("Email already exists!", response.getBody().get("message"));
    }

    @Test
    void Register_PasswordInvalid() {
        String username = "Bouchra";
        String password = "her";
        String email = "Bouchraaaaaaaaaaaaaaaaaaa@gmail.com";
        Map<String, String> requestMap = Map.of("username", username, "email", email, "password", password);
        ResponseEntity<Map<String, String>> response = userService.register(requestMap);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().containsKey("message"));
        assertEquals("Invalid Password: password is at least 8 characters.", response.getBody().get("message"));
    }

    @Test
    void Register_PasswordEmpty() {
        String username = "Bouchra";
        String password = "";
        String email = "Bouchraaaaaaaaaaaaaaaaaaa@gmail.com";
        Map<String, String> requestMap = Map.of("username", username, "email", email, "password", password);
        ResponseEntity<Map<String, String>> response = userService.register(requestMap);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().containsKey("message"));
        assertEquals("Invalid Password: password is at least 8 characters.", response.getBody().get("message"));
    }

    @Test
    void Register_PasswordNotProvided() {
        String username = "Bouchra";
        String email = "Bouchraaaaaaaaaaaaaaaaaaa@gmail.com";
        Map<String, String> requestMap = Map.of("username", username, "email", email);
        ResponseEntity<Map<String, String>> response = userService.register(requestMap);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().containsKey("message"));
        assertEquals("Invalid Password: password is at least 8 characters.", response.getBody().get("message"));
    }
}
