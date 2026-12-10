package ma.argancoop.modules.travailleurs.data.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "travailleurs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TravailleurJpaEntity {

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

    @Column(name = "taux_journalier", precision = 10, scale = 2, nullable = false)
    private BigDecimal tauxJournalier;

    @Column(name = "tache_principale", length = 30)
    private String tachePrincipale;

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
