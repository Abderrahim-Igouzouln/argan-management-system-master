package ma.argancoop.modules.inventaire.data.repositories;

import lombok.RequiredArgsConstructor;
import ma.argancoop.modules.inventaire.data.entities.InventaireJpaEntity;
import ma.argancoop.modules.inventaire.data.entities.LigneInventaireJpaEntity;
import ma.argancoop.modules.inventaire.data.mappers.InventaireMapper;
import ma.argancoop.modules.inventaire.data.repositories.InventaireJpaRepository;
import ma.argancoop.modules.inventaire.data.repositories.LigneInventaireJpaRepository;
import ma.argancoop.modules.inventaire.domain.entities.Inventaire;
import ma.argancoop.modules.inventaire.domain.entities.StatutInventaire;
import ma.argancoop.modules.inventaire.domain.repositories.InventaireRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class InventaireRepositoryImpl implements InventaireRepository {

    private final InventaireJpaRepository jpaRepository;
    private final LigneInventaireJpaRepository ligneJpaRepository;
    private final InventaireMapper mapper;

    @Override
    public Optional<Inventaire> findById(UUID id) {
        return jpaRepository.findById(id)
                .map(entity -> toDomainWithLignes(entity));
    }

    @Override
    public List<Inventaire> findAll() {
        return jpaRepository.findAllByOrderByDateDebutDesc().stream()
                .map(this::toDomainWithLignes)
                .toList();
    }

    @Override
    public List<Inventaire> findByStatut(StatutInventaire statut) {
        return jpaRepository.findByStatutOrderByDateDebutDesc(statut.name()).stream()
                .map(this::toDomainWithLignes)
                .toList();
    }

    @Override
    public Inventaire save(Inventaire inventaire) {
        InventaireJpaEntity entity = mapper.toJpa(inventaire);
        if (inventaire.getId() != null) {
            entity.setId(inventaire.getId());
        }
        InventaireJpaEntity saved = jpaRepository.save(entity);

        if (inventaire.getLignes() != null) {
            ligneJpaRepository.deleteByInventaireId(saved.getId());
            List<LigneInventaireJpaEntity> ligneEntities = inventaire.getLignes().stream()
                    .map(l -> {
                        LigneInventaireJpaEntity le = mapper.toJpa(l);
                        le.setInventaireId(saved.getId());
                        return le;
                    })
                    .toList();
            ligneJpaRepository.saveAll(ligneEntities);
        }

        return findById(saved.getId()).orElseThrow();
    }

    @Override
    public void delete(Inventaire inventaire) {
        jpaRepository.deleteById(inventaire.getId());
    }

    @Override
    public long count() {
        return jpaRepository.count();
    }

    private Inventaire toDomainWithLignes(InventaireJpaEntity entity) {
        Inventaire domain = mapper.toDomain(entity);
        List<ma.argancoop.modules.inventaire.domain.entities.LigneInventaire> lignes =
                ligneJpaRepository.findByInventaireId(entity.getId()).stream()
                        .map(mapper::toDomain)
                        .toList();
        return Inventaire.builder()
                .id(domain.getId())
                .dateDebut(domain.getDateDebut())
                .dateFin(domain.getDateFin())
                .statut(domain.getStatut())
                .notes(domain.getNotes())
                .creePar(domain.getCreePar())
                .createdAt(domain.getCreatedAt())
                .lignes(lignes)
                .build();
    }
}
