package com.custempmanag.oauth2.Model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "users")
@Data
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String provider; // "google" or "github"
    private String providerId; // unique ID from provider
    private String email;
    private String name;
    private String picture;
}
