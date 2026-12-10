package ma.argancoop.modules.employes.data.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.argancoop.modules.employes.domain.entities.Poste;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "employes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(length = 100, nullable = false)
    private String nom;

    @Column(length = 100, nullable = false)
    private String prenom;

    @Column(length = 20, unique = true)
    private String cin;

    @Column(length = 20)
    private String telephone;

    @Column(length = 150)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(length = 30, nullable = false)
    private Poste poste;

    @Column(name = "salaire_mensuel", precision = 10, scale = 2, nullable = false)
    private BigDecimal salaireMensuel;

    @Column(name = "date_embauche", nullable = false)
    private LocalDate dateEmbauche;

    @Column(length = 20)
    private String cnss;

    @Column(length = 50)
    private String departement;

    @Column(nullable = false)
    private boolean actif;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
