package ma.argancoop.modules.commandes.domain.usecases;

import lombok.RequiredArgsConstructor;
import ma.argancoop.modules.commandes.domain.entities.StatutCommande;
import ma.argancoop.modules.commandes.domain.repositories.CommandeRepository;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AnnulerCommandeUseCaseImpl implements AnnulerCommandeUseCase {

    private final CommandeRepository commandeRepository;

    @Override
    public void execute(Input input) {
        if (input.motif() == null || input.motif().isBlank()) {
            throw new IllegalArgumentException("Le motif d'annulation est requis");
        }
        var commandeOpt = commandeRepository.findByNumero(input.commandeNumero());
        if (commandeOpt.isEmpty()) {
            throw new IllegalArgumentException("Commande introuvable: " + input.commandeNumero());
        }

        var commande = commandeOpt.get();

        if (!commande.isAnnulable()) {
            throw new IllegalStateException(
                    "Impossible d'annuler une commande au statut " + commande.getStatut()
            );
        }

        commande.annuler(input.motif());
        commandeRepository.save(commande);
    }
}
