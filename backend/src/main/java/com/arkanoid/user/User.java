package com.arkanoid.user;

import jakarta.persistence.*;

@Entity
@Table(name="users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false,length=20)
    private String username;
    @Column(nullable=false,length=30)
    private String nickname;
    @Column(name="password_hash",length=255,nullable=false)
    private String passwordHash;

    protected User() {}
    public User(String username, String nickname, String passwordHash) {
        this.username = username;
        this.nickname = nickname;
        this.passwordHash = passwordHash;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }
    public String getNickname() {
        return nickname;
    }
    public String getPasswordHash() {
        return passwordHash;
    }

}


