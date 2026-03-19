package com.pgApi.controller.rest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pgApi.service.UserService;
import com.pgApi.model.LoginRequest;
import com.pgApi.model.User;
import com.pgApi.utils.JwtUtils;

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
        // Authorization ?§Îçî?êÏÑú "Bearer "Î•??úÍ±∞
        String jwtToken = token.substring(7);
        String userName = request.getUserName();
        
        if (jwtUtils.validateToken(jwtToken, userName)) {
            return ResponseEntity.ok("?†ÌÅ∞???†Ìö®?©Îãà??");
        } else {
            return ResponseEntity.status(402).body("?†ÌÅ∞???†Ìö®?òÏ? ?äÏäµ?àÎã§.");
        }
    }

    @GetMapping("/get-name")
    public ResponseEntity<String> getUsername(@RequestHeader("Authorization") String token) {
        // Authorization ?§Îçî?êÏÑú "Bearer " ?úÍ±∞
        String jwtToken = token.substring(7);
        String username = jwtUtils.extractUsername(jwtToken);
        
        return ResponseEntity.ok(username);
    }
}
