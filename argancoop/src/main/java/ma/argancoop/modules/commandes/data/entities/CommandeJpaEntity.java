package ma.argancoop.modules.commandes.data.entities;

import jakarta.persistence.*;
import lombok.*;
import ma.argancoop.modules.commandes.domain.entities.StatutCommande;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "commandes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommandeJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 20)
    private String numero;

    @Column(name = "client_id", nullable = false)
    private UUID clientId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutCommande statut;

    @Column(name = "date_commande", nullable = false)
    private LocalDateTime dateCommande;

    @Column(name = "date_livraison")
    private LocalDateTime dateLivraison;

    @Column(precision = 10, scale = 2)
    private BigDecimal remise;

    @Column(name = "frais_livraison", precision = 10, scale = 2)
    private BigDecimal fraisLivraison;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "cree_par")
    private UUID creePar;

    @Column(name = "motif_annulation", columnDefinition = "TEXT")
    private String motifAnnulation;

    @Column(name = "mode_paiement", length = 30)
    @Builder.Default
    private String modePaiement = "ESPECES";

    @Column(name = "statut_paiement", length = 20)
    @Builder.Default
    private String statutPaiement = "EN_ATTENTE";

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "commande_id")
    @Builder.Default
    private List<LigneCommandeJpaEntity> lignes = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() { createdAt = LocalDateTime.now(); }

    @PreUpdate
    protected void onUpdate() { updatedAt = LocalDateTime.now(); }
}
