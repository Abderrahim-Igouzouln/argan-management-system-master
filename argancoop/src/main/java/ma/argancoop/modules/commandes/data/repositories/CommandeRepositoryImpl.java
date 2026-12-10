package ma.argancoop.modules.commandes.data.repositories;

import lombok.RequiredArgsConstructor;
import ma.argancoop.modules.commandes.data.entities.CommandeJpaEntity;
import ma.argancoop.modules.commandes.data.mappers.CommandeMapper;
import ma.argancoop.modules.commandes.domain.entities.Commande;
import ma.argancoop.modules.commandes.domain.entities.StatutCommande;
import ma.argancoop.modules.commandes.domain.repositories.CommandeRepository;

import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class CommandeRepositoryImpl implements CommandeRepository {

    private final CommandeJpaRepository jpaRepository;
    private final CommandeMapper mapper;

    @Override
    public Optional<Commande> findById(UUID id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Commande> findByNumero(String numero) {
        return jpaRepository.findByNumero(numero).map(mapper::toDomain);
    }

    @Override
    public List<Commande> findAll() {
        return jpaRepository.findAllWithLignes().stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Commande> findByStatut(StatutCommande statut) {
        return jpaRepository.findByStatut(statut).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Commande> findByClientId(UUID clientId) {
        return jpaRepository.findByClientId(clientId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Commande> findByDateBetween(LocalDateTime debut, LocalDateTime fin) {
        return jpaRepository.findByDateCommandeBetween(debut, fin).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Commande save(Commande commande) {
        CommandeJpaEntity entity = mapper.toJpa(commande);
        if (commande.getId() != null) {
            entity.setId(commande.getId());
        }
        CommandeJpaEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public void delete(Commande commande) {
        jpaRepository.deleteById(commande.getId());
    }

    @Override
    public long count() {
        return jpaRepository.count();
    }

    @Override
    public long countByStatut(StatutCommande statut) {
        return jpaRepository.countByStatut(statut);
    }

    @Override
    public String generateNextNumero() {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        var maxOpt = jpaRepository.findMaxNumero();
        if (maxOpt.isEmpty() || maxOpt.get().isBlank()) {
            return "CMD-" + today + "-0001";
        }
        String[] parts = maxOpt.get().split("-");
        int nextNum = Integer.parseInt(parts[2]) + 1;
        return "CMD-" + today + "-" + String.format("%04d", nextNum);
    }
}
