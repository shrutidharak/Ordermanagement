package com.automovill.ordermanagement.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users") //  FIX: avoid reserved keyword "user"
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;
}