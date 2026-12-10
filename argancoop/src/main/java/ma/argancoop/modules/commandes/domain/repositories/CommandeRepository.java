package ma.argancoop.modules.commandes.domain.repositories;

import ma.argancoop.modules.commandes.domain.entities.Commande;
import ma.argancoop.modules.commandes.domain.entities.StatutCommande;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CommandeRepository {
    Optional<Commande> findById(UUID id);
    Optional<Commande> findByNumero(String numero);
    List<Commande> findAll();
    List<Commande> findByStatut(StatutCommande statut);
    List<Commande> findByClientId(UUID clientId);
    List<Commande> findByDateBetween(LocalDateTime debut, LocalDateTime fin);
    Commande save(Commande commande);
    void delete(Commande commande);
    long count();
    long countByStatut(StatutCommande statut);
    String generateNextNumero();
}
