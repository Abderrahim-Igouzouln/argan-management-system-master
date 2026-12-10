package ma.argancoop.modules.employes.data.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "fiches_paie")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FichePaieJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "employe_id", nullable = false)
    private UUID employeId;

    @Column(nullable = false)
    private int mois;

    @Column(nullable = false)
    private int annee;

    @Column(name = "salaire_base", precision = 10, scale = 2, nullable = false)
    private BigDecimal salaireBase;

    @Column(precision = 10, scale = 2)
    private BigDecimal primes;

    @Column(precision = 10, scale = 2)
    private BigDecimal deductions;

    @Column(name = "salaire_net", precision = 10, scale = 2, nullable = false)
    private BigDecimal salaireNet;

    @Column(name = "date_generation")
    private LocalDateTime dateGeneration;

    @Column(name = "pdf_generer", nullable = false)
    private boolean pdfGenerer;

    @PrePersist
    protected void onCreate() {
        dateGeneration = LocalDateTime.now();
    }
}
