package org.example.visits.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "doctors", indexes = {@Index(name = "doctors_idx", columnList = "firstName,lastName")})
@Data
public class Doctor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String firstName;
    @Column(nullable = false)
    private String lastName;
    @Column(nullable = false)
    private String timezone;
}
