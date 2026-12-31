package tn.esprit.student_service.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;

import java.time.LocalDate;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le prénom est obligatoire")
    @Size(max = 100, message = "Le prénom ne doit pas dépasser 100 caractères")
    private String firstName;

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères")
    private String lastName;

    @NotBlank(message = "L'adresse email est obligatoire")
    @Email(message = "L'adresse email doit être valide")
    @Column(unique = true, nullable = false)
    private String email;

    @Pattern(
        regexp = "^$|^(\\+216)?[0-9]{8}$",
        message = "Le téléphone doit contenir 8 chiffres, éventuellement précédés de +216"
    )
    private String phone;

    @Past(message = "La date de naissance doit être dans le passé")
    private LocalDate dateOfBirth;

    @NotBlank(message = "Le numéro d'inscription est obligatoire")
    @Size(max = 50, message = "Le numéro d'inscription est trop long")
    @Column(unique = true, nullable = false)
    private String registrationNumber;

    private String status;

    @JsonIgnore
    @OneToMany(mappedBy = "student")
    private Set<Enrollment> enrollments;
}
