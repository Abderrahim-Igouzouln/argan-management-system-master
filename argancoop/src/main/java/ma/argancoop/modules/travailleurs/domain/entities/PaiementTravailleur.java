package ma.argancoop.modules.travailleurs.domain.entities;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class PaiementTravailleur {
    private final UUID id;
    private UUID travailleurId;
    private BigDecimal montant;
    private LocalDate datePaiement;
    private LocalDate periodeDebut;
    private LocalDate periodeFin;
    private String notes;
    private LocalDateTime createdAt;
}
