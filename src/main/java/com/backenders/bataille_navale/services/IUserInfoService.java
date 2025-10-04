package com.backenders.bataille_navale.services;
import com.backenders.bataille_navale.entities.UserInfo;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;

import java.util.Map;

public interface IUserInfoService {
    ResponseEntity<String> updateEmail(String username,String newEmail);
    ResponseEntity<Map<String, String>> updatePasswd(String aPasswd, String nPasswd, HttpServletRequest request);
    ResponseEntity<String> forgotPassword(Map<String,String> requestMap);

}
