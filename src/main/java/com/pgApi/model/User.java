package com.pgApi.model;

import javax.persistence.*;

import lombok.Getter;
import lombok.Setter;

@Entity
@Setter
@Getter
@Table(name = "users") // ?Œì´ë¸??´ë¦„??"users"ë¡??¤ì •
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private String id;

    private String email;

    private String username;
    private String password;

    // getters and setters
}
