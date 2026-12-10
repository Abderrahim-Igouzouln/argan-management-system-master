package ma.argancoop.modules.travailleurs.data.repositories;

import lombok.RequiredArgsConstructor;
import ma.argancoop.modules.travailleurs.data.datasources.TravailleurLocalDataSource;
import ma.argancoop.modules.travailleurs.data.mappers.TravailleurMapper;
import ma.argancoop.modules.travailleurs.domain.entities.Travailleur;
import ma.argancoop.modules.travailleurs.domain.repositories.TravailleurRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class TravailleurRepositoryImpl implements TravailleurRepository {

    private final TravailleurLocalDataSource dataSource;
    private final TravailleurMapper travailleurMapper;

    @Override
    public Travailleur save(Travailleur travailleur) {
        var entity = travailleurMapper.toJpa(travailleur);
        return travailleurMapper.toDomain(dataSource.save(entity));
    }

    @Override
    public Optional<Travailleur> findById(UUID id) {
        return dataSource.findById(id).map(travailleurMapper::toDomain);
    }

    @Override
    public List<Travailleur> findAll() {
        return dataSource.findAll().stream()
                .map(travailleurMapper::toDomain)
                .toList();
    }

    @Override
    public List<Travailleur> findByActif(boolean actif) {
        return dataSource.findByActif(actif).stream()
                .map(travailleurMapper::toDomain)
                .toList();
    }
}
