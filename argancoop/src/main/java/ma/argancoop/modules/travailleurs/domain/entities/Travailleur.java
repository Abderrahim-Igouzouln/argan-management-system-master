package ma.argancoop.modules.travailleurs.domain.entities;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class Travailleur {
    private final UUID id;
    private String nom;
    private String prenom;
    private String cin;
    private String telephone;
    private BigDecimal tauxJournalier;
    private String tachePrincipale;
    private boolean actif;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
