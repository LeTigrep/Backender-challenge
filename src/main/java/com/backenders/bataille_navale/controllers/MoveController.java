package com.backenders.bataille_navale.controllers;

import com.backenders.bataille_navale.dto.response.ShotResDTO;
import com.backenders.bataille_navale.services.MoveService;
import com.backenders.bataille_navale.exception.InvalidShotException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/bataille_navale")
@CrossOrigin(originPatterns = {"http://localhost:3000/"})
public class MoveController {
    private final MoveService moveService;
    @Autowired
    public MoveController(MoveService moveService) {
        this.moveService = moveService;
    }
    @PostMapping("/shoot")
    public ResponseEntity<ShotResDTO> shoot(@RequestBody Map<String, String> requestMap) {
        try {
            ShotResDTO shotResult = moveService.shoot(requestMap);
            return ResponseEntity.ok(shotResult);
        } catch (InvalidShotException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(ShotResDTO.builder()
                            .message(e.getMessage())
                            .build());
        } catch (Exception e) {
            // Handle any other unexpected exceptions
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ShotResDTO.builder()
                            .message("Internal Server Error: " + e.getMessage())
                            .build());
        }
    }
}
