package ma.argancoop.shared.events;

import lombok.Getter;

import java.util.UUID;

@Getter
public class InventaireCreatedEvent extends AppEvent {
    private final UUID inventaireId;

    public InventaireCreatedEvent(UUID inventaireId) {
        this.inventaireId = inventaireId;
    }
}
