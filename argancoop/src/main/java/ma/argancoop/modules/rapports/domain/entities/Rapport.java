package ma.argancoop.modules.rapports.domain.entities;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Getter
@Builder
public class Rapport {
    private final UUID id;
    private TypeRapport typeRapport;
    private String titre;
    private LocalDateTime dateGeneration;
    private Map<String, Object> donnees;

    public int getNombreLignes() {
        if (donnees == null) return 0;
        Object lignes = donnees.get("lignes");
        if (lignes instanceof java.util.Collection) {
            return ((java.util.Collection<?>) lignes).size();
        }
        return 0;
    }
}
