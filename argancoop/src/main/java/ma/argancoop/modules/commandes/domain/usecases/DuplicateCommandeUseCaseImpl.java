package ma.argancoop.modules.commandes.domain.usecases;

import lombok.RequiredArgsConstructor;
import ma.argancoop.modules.commandes.domain.entities.Commande;
import ma.argancoop.modules.commandes.domain.entities.LigneCommande;
import ma.argancoop.modules.commandes.domain.entities.StatutCommande;
import ma.argancoop.modules.commandes.domain.repositories.CommandeRepository;
import ma.argancoop.shared.events.AppEventBus;
import ma.argancoop.shared.events.CommandeCreatedEvent;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class DuplicateCommandeUseCaseImpl implements DuplicateCommandeUseCase {

    private final CommandeRepository commandeRepository;
    private final AppEventBus eventBus;

    @Override
    public Commande execute(Input input) {
        Commande src = commandeRepository.findById(input.commandeId())
                .orElseThrow(() -> new IllegalArgumentException("Commande introuvable: " + input.commandeId()));

        String newNum = commandeRepository.generateNextNumero();

        List<LigneCommande> clonedLignes = src.getLignes().stream()
                .map(l -> LigneCommande.builder()
                        .id(UUID.randomUUID())
                        .produitId(l.getProduitId())
                        .nomProduitSnapshot(l.getNomProduitSnapshot())
                        .quantite(l.getQuantite())
                        .prixUnitaire(l.getPrixUnitaire())
                        .build())
                .toList();

        Commande clone = Commande.builder()
                .id(UUID.randomUUID())
                .numero(newNum)
                .clientId(src.getClientId())
                .lignes(clonedLignes)
                .statut(StatutCommande.EN_ATTENTE)
                .dateCommande(LocalDateTime.now())
                .remise(src.getRemise() != null ? src.getRemise() : BigDecimal.ZERO)
                .fraisLivraison(src.getFraisLivraison() != null ? src.getFraisLivraison() : BigDecimal.ZERO)
                .notes("Dupliqué de " + src.getNumero())
                .creePar(input.creePar())
                .build();

        Commande saved = commandeRepository.save(clone);

        var lignesInfo = clonedLignes.stream()
                .map(l -> new CommandeCreatedEvent.LigneInfo(l.getProduitId(), l.getQuantite()))
                .toList();

        eventBus.publish(new CommandeCreatedEvent(
                saved.getId(), saved.getNumero(), saved.getGrandTotal(), lignesInfo
        ));

        return saved;
    }
}
