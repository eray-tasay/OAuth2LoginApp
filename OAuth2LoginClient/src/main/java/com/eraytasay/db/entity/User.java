package com.eraytasay.db.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    public int id;

    public String username;
    public String nickname;
    public String password;
    public String provider;
}
