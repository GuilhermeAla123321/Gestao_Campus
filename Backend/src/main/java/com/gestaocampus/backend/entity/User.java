package com.gestaocampus.backend.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "Utilizadores")
@Data
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nome;
    @Column(unique = true)
    private String email;
    private String password;
}