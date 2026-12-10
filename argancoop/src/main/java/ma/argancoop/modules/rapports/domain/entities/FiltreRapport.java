package ma.argancoop.modules.rapports.domain.entities;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Builder
public class FiltreRapport {
    private TypeRapport typeRapport;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private UUID entityId;
    private String groupePar;
}
