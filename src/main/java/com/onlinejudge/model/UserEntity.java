package com.onlinejudge.model;

import com.onlinejudge.security.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
@Setter
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(unique = true)
    private String username;
    private String password;
    private String provider; // google, github, local

    @Enumerated(EnumType.STRING)
    private Role role;
}
