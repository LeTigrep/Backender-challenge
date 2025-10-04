package com.backenders.bataille_navale.controllers;

import com.backenders.bataille_navale.services.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/bataille_navale")
@CrossOrigin(originPatterns = {"http://localhost:3000/"})
public class UserController {
    private final IUserService userService;
    @Autowired
    public UserController(IUserService userService) {
        this.userService = userService;
    }
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody Map<String, String> requestMap) {
        return userService.login(requestMap);
    }
    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(@RequestBody Map<String, String> requestMap) {
        return userService.register(requestMap);
    }


    //for testing access using token
    @GetMapping("/authorized")
    public ResponseEntity<String> getAuthorizedMessage() {
        return userService.getAuthorizedMessage();
    }
}