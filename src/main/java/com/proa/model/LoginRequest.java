package com.proa.model;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class LoginRequest {
    private String id;
    private String userName;
    private String password; // 패스워드
    private String email; // 아이디
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
