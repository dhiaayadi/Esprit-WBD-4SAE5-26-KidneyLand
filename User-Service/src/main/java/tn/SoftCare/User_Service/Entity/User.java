package tn.SoftCare.User_Service.Entity;

import jakarta.persistence.*;
import lombok.*;
import tn.SoftCare.User_Service.Entity.Enum.Role;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;

    @Column(unique = true)
    private String email;

    private String password;

    @Enumerated(EnumType.STRING)
    private Role role;
}