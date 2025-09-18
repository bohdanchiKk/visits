package org.example.visits.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "patients", indexes = {@Index(name = "patients_idx", columnList = "firstName,lastName")})
@Data
public class Patient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String firstName;
    @Column(nullable = false)
    private String lastName;

}
