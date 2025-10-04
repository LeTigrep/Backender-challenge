package com.backenders.bataille_navale.controllers;

import com.backenders.bataille_navale.repositories.IUserInfoRepository;
import com.backenders.bataille_navale.services.IUserInfoService;
import com.backenders.bataille_navale.services.IUserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/bataille_navale")
public class UserInfoController {
    private final IUserInfoService userInfoService;
    private final IUserService userService;

    public UserInfoController(IUserInfoService userInfoService,IUserService userService) {
        this.userInfoService = userInfoService;
        this.userService = userService;
    }
    //Update email
    @PutMapping("/email")
    public ResponseEntity<String> updateEmail(@RequestBody Map<String, String> request) {
        return userInfoService.updateEmail(request.get("username"),request.get("newEmail"));
    }

    //Update mot de passe
    @PutMapping("/passwd")
    public ResponseEntity<Map<String, String>> updatePasswd(@RequestBody Map<String, String> passwords, HttpServletRequest request) {
        // Ancien mot de passe
        String aPasswd = passwords.get("aPassWord");
        // Nouveau mot de passe
        String nPasswd = passwords.get("nPassWord");
        return userInfoService.updatePasswd(aPasswd, nPasswd, request);
    }

    @PostMapping(path = "/forgotPassword")
    public ResponseEntity<String> forgotPassword(@RequestBody(required = true) Map<String,String> requestMap){
        try{
            return userInfoService.forgotPassword(requestMap);
        }catch(Exception e){
            e.getStackTrace();
        }
        return new ResponseEntity<String>("Something went wrong.", HttpStatus.BAD_REQUEST);
    }

    @PutMapping(path = "/changeUsername")
    public ResponseEntity<String> changeUsername(@RequestBody Map<String, String> requestMap){
        return userService.updateUsername(requestMap.get("oldUsername"), requestMap.get("newUsername"));
    }
}