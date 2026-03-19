package com.pgApi.controller.rest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pgApi.model.LoginRequest;
import com.pgApi.utils.JwtUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/event")
@RequiredArgsConstructor
public class EventController {

    @Autowired
    private JwtUtils jwtUtils;
    
    @GetMapping("/join")
    public ResponseEntity<String> login(@RequestHeader("Authorization") String authorizationHeader, @RequestBody LoginRequest request) {
        String token = authorizationHeader.substring(7); // "Bearer " 부분을 ?�거
        String userName = request.getUserName();
        if (jwtUtils.validateToken(token, userName)) {
            String username = jwtUtils.extractUsername(token);
            return ResponseEntity.ok("Hello, " + username);
        } else {
            return ResponseEntity.status(401).body("Unauthorized");
        }
    }
}
