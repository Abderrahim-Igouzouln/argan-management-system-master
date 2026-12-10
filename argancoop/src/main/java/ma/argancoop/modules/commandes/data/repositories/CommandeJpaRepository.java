package ma.argancoop.modules.commandes.data.repositories;

import ma.argancoop.modules.commandes.data.entities.CommandeJpaEntity;
import ma.argancoop.modules.commandes.domain.entities.StatutCommande;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CommandeJpaRepository extends JpaRepository<CommandeJpaEntity, UUID> {
    Optional<CommandeJpaEntity> findByNumero(String numero);
    List<CommandeJpaEntity> findByStatut(StatutCommande statut);
    List<CommandeJpaEntity> findByClientId(UUID clientId);
    List<CommandeJpaEntity> findByDateCommandeBetween(LocalDateTime debut, LocalDateTime fin);
    long countByStatut(StatutCommande statut);

    @Query("SELECT MAX(c.numero) FROM CommandeJpaEntity c")
    Optional<String> findMaxNumero();

    @Query("SELECT DISTINCT c FROM CommandeJpaEntity c LEFT JOIN FETCH c.lignes")
    List<CommandeJpaEntity> findAllWithLignes();
}
