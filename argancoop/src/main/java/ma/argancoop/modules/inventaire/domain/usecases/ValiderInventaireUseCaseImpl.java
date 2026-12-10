package ma.argancoop.modules.inventaire.domain.usecases;

import lombok.RequiredArgsConstructor;
import ma.argancoop.modules.inventaire.domain.entities.Inventaire;
import ma.argancoop.modules.inventaire.domain.entities.LigneInventaire;
import ma.argancoop.modules.inventaire.domain.repositories.InventaireRepository;
import ma.argancoop.modules.produits.data.repositories.ProduitJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class ValiderInventaireUseCaseImpl implements ValiderInventaireUseCase {

    private final InventaireRepository inventaireRepository;
    private final ProduitJpaRepository produitRepo;

    @Override
    @Transactional
    public Result execute(Input input) {
        Inventaire inventaire = inventaireRepository.findById(input.inventaireId())
                .orElseThrow(() -> new IllegalArgumentException("Inventaire introuvable : " + input.inventaireId()));

        if (!inventaire.isTerminable() && !inventaire.isValidable()) {
            throw new IllegalStateException("L'inventaire ne peut pas être traité (statut : " + inventaire.getStatut() + ")");
        }

        if (input.autoRemlirNonSaisies()) {
            inventaire.getLignes().stream()
                    .filter(l -> !l.isSaisie())
                    .forEach(LigneInventaire::autoRemplir);
        }

        if (inventaire.isTerminable()) {
            inventaire.terminer();
        }

        if (input.notes() != null && !input.notes().isBlank()) {
            String existing = inventaire.getNotes();
            inventaire = Inventaire.builder()
                    .id(inventaire.getId())
                    .dateDebut(inventaire.getDateDebut())
                    .dateFin(inventaire.getDateFin())
                    .statut(inventaire.getStatut())
                    .notes(existing != null ? existing + "\n" + input.notes() : input.notes())
                    .creePar(inventaire.getCreePar())
                    .createdAt(inventaire.getCreatedAt())
                    .lignes(inventaire.getLignes())
                    .build();
        }

        inventaireRepository.save(inventaire);
        return new Result(inventaire, 0);
    }
}
