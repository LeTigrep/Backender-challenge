package com.backenders.bataille_navale.services;

import com.backenders.bataille_navale.entities.User;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

public interface IUserService {
    public ResponseEntity<Map<String, String>> login(Map<String,String> requestMap);
    public ResponseEntity<Map<String, String>> register(Map<String,String> requestMap);
    ResponseEntity<Map<String, String>> deleteUser(HttpServletRequest request);
    public ResponseEntity<User> getUserById(Integer id);
    public ResponseEntity<String> updateUsername(String oldUsername,String newUsername);
    // to test token authentication to allow access to protected data
    public ResponseEntity<String> getAuthorizedMessage() ;

}
