package ma.argancoop.modules.inventaire.domain.usecases;

import lombok.RequiredArgsConstructor;
import ma.argancoop.modules.inventaire.domain.entities.Inventaire;
import ma.argancoop.modules.inventaire.domain.entities.LigneInventaire;
import ma.argancoop.modules.inventaire.domain.entities.StatutInventaire;
import ma.argancoop.modules.inventaire.domain.repositories.InventaireRepository;
import ma.argancoop.modules.produits.data.repositories.ProduitJpaRepository;
import ma.argancoop.shared.events.AppEventBus;
import ma.argancoop.shared.events.InventaireCreatedEvent;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class LancerInventaireUseCaseImpl implements LancerInventaireUseCase {

    private final InventaireRepository inventaireRepository;
    private final ProduitJpaRepository produitRepo;
    private final AppEventBus eventBus;

    @Override
    public Inventaire execute(Input input) {
        List<LigneInventaire> lignes = produitRepo.findAll().stream()
                .map(p -> LigneInventaire.builder()
                        .id(UUID.randomUUID())
                        .produitId(p.getId())
                        .stockTheorique(p.getStockActuel())
                        .nomProduitSnapshot(p.getNomFr() != null ? p.getNomFr() : "Produit")
                        .build())
                .toList();

        Inventaire inventaire = Inventaire.builder()
                .id(UUID.randomUUID())
                .dateDebut(LocalDateTime.now())
                .statut(StatutInventaire.EN_COURS)
                .notes(input.notes())
                .creePar(input.creePar())
                .createdAt(LocalDateTime.now())
                .lignes(lignes)
                .build();

        Inventaire saved = inventaireRepository.save(inventaire);
        eventBus.publish(new InventaireCreatedEvent(saved.getId()));
        return saved;
    }
}
