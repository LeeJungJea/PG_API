package com.pgApi.model;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class LoginRequest {
    private String id;
    private String userName;
    private String password; // ?�스?�드
    private String email; // ?�이??
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
