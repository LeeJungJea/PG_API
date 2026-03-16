package com.proa.controller.rest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proa.service.UserService;
import com.proa.model.LoginRequest;
import com.proa.model.User;
import com.proa.utils.JwtUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtils jwtUtils;
    
    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody LoginRequest request) {
        User user = userService.authenticate(request.getEmail(), request.getPassword());

        return ResponseEntity.ok(jwtUtils.generateToken(user.getUsername()));
    }

    @PostMapping("/validate-token")
    public ResponseEntity<String> validateToken(@RequestHeader("Authorization") String token, @RequestBody LoginRequest request) {
        // Authorization 헤더에서 "Bearer "를 제거
        String jwtToken = token.substring(7);
        String userName = request.getUserName();
        
        if (jwtUtils.validateToken(jwtToken, userName)) {
            return ResponseEntity.ok("토큰이 유효합니다.");
        } else {
            return ResponseEntity.status(402).body("토큰이 유효하지 않습니다.");
        }
    }

    @GetMapping("/get-name")
    public ResponseEntity<String> getUsername(@RequestHeader("Authorization") String token) {
        // Authorization 헤더에서 "Bearer " 제거
        String jwtToken = token.substring(7);
        String username = jwtUtils.extractUsername(jwtToken);
        
        return ResponseEntity.ok(username);
    }
}
