package ma.argancoop.modules.travailleurs.data.repositories;

import lombok.RequiredArgsConstructor;
import ma.argancoop.modules.travailleurs.data.entities.PresenceJpaEntity;
import ma.argancoop.modules.travailleurs.data.mappers.PresenceMapper;
import ma.argancoop.modules.travailleurs.domain.entities.Presence;
import ma.argancoop.modules.travailleurs.domain.repositories.PresenceRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class PresenceRepositoryImpl implements PresenceRepository {

    private final PresenceJpaRepository jpaRepository;
    private final PresenceMapper mapper;

    @Override
    public Presence save(Presence presence) {
        PresenceJpaEntity entity = mapper.toJpa(presence);
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public List<Presence> findByTravailleurId(UUID travailleurId) {
        return jpaRepository.findByTravailleurId(travailleurId).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Presence> findByTravailleurIdAndDateBetween(UUID travailleurId, LocalDate debut, LocalDate fin) {
        return jpaRepository.findByTravailleurIdAndDateBetween(travailleurId, debut, fin).stream()
                .map(mapper::toDomain)
                .toList();
    }
}
