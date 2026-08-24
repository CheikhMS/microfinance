package sn.iage.isi.microfinance.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "clients")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String prenom;

    private LocalDate dateNaissance;

    @Column(nullable = false)
    private String telephone;

    private String email;

    private String adresse;

    private String numeroPiece;

    private LocalDate dateCreation;

    private String statut;

    @OneToMany(mappedBy = "client")
    private List<Account> accounts = new ArrayList<>();
}