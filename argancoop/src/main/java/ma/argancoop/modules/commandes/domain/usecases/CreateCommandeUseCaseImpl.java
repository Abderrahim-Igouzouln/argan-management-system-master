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
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class CreateCommandeUseCaseImpl implements CreateCommandeUseCase {

    private final CommandeRepository commandeRepository;
    private final AppEventBus eventBus;

    @Override
    public Commande execute(Input input) {
        String numero = commandeRepository.generateNextNumero();

        List<LigneCommande> lignes = input.lignes().stream()
                .map(l -> LigneCommande.builder()
                        .id(UUID.randomUUID())
                        .produitId(l.produitId())
                        .nomProduitSnapshot(l.nomProduit())
                        .quantite(l.quantite())
                        .prixUnitaire(l.prixUnitaire())
                        .build())
                .toList();

        Commande commande = Commande.builder()
                .id(UUID.randomUUID())
                .numero(numero)
                .clientId(input.clientId())
                .lignes(lignes)
                .statut(StatutCommande.EN_ATTENTE)
                .dateCommande(LocalDateTime.now())
                .remise(input.remise() != null ? input.remise() : BigDecimal.ZERO)
                .fraisLivraison(input.fraisLivraison() != null ? input.fraisLivraison() : BigDecimal.ZERO)
                .notes(input.notes())
                .creePar(input.creePar())
                .build();

        Commande saved = commandeRepository.save(commande);

        var lignesInfo = lignes.stream()
                .map(l -> new CommandeCreatedEvent.LigneInfo(l.getProduitId(), l.getQuantite()))
                .toList();

        eventBus.publish(new CommandeCreatedEvent(
                saved.getId(), saved.getNumero(), saved.getGrandTotal(), lignesInfo
        ));

        return saved;
    }
}
