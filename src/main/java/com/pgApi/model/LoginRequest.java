package com.pgApi.model;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class LoginRequest {
    private String id;
    private String userName;
    private String password; // ?¨ìŠ¤?Œë“œ
    private String email; // ?„ì´??
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
