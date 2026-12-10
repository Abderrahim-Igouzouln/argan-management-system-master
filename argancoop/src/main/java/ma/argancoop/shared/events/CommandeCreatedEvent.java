package ma.argancoop.shared.events;

import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Getter
public class CommandeCreatedEvent extends AppEvent {
    private final UUID commandeId;
    private final String commandeNumero;
    private final BigDecimal grandTotal;
    private final List<LigneInfo> lignes;

    public CommandeCreatedEvent(UUID commandeId, String commandeNumero, BigDecimal grandTotal, List<LigneInfo> lignes) {
        this.commandeId = commandeId;
        this.commandeNumero = commandeNumero;
        this.grandTotal = grandTotal;
        this.lignes = lignes;
    }

    @Getter
    public static class LigneInfo {
        private final UUID produitId;
        private final int quantite;

        public LigneInfo(UUID produitId, int quantite) {
            this.produitId = produitId;
            this.quantite = quantite;
        }
    }
}
