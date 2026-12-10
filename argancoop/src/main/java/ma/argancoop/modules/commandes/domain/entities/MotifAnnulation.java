package ma.argancoop.modules.commandes.domain.entities;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class MotifAnnulation {
    private final UUID id;
    private final UUID commandeId;
    private final UUID annulePar;
    private final String raison;
    private final LocalDateTime dateAnnulation;
}
