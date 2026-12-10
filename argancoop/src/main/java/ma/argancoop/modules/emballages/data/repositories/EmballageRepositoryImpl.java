package ma.argancoop.modules.emballages.data.repositories;

import lombok.RequiredArgsConstructor;
import ma.argancoop.modules.emballages.data.datasources.EmballageLocalDataSource;
import ma.argancoop.modules.emballages.data.mappers.EmballageMapper;
import ma.argancoop.modules.emballages.domain.entities.Emballage;
import ma.argancoop.modules.emballages.domain.entities.TypeEmballage;
import ma.argancoop.modules.emballages.domain.repositories.EmballageRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class EmballageRepositoryImpl implements EmballageRepository {

    private final EmballageLocalDataSource dataSource;
    private final EmballageMapper emballageMapper;

    @Override
    public Emballage save(Emballage emballage) {
        var entity = emballageMapper.toJpa(emballage);
        return emballageMapper.toDomain(dataSource.save(entity));
    }

    @Override
    public Optional<Emballage> findById(UUID id) {
        return dataSource.findById(id).map(emballageMapper::toDomain);
    }

    @Override
    public List<Emballage> findAll() {
        return dataSource.findAll().stream()
                .map(emballageMapper::toDomain)
                .toList();
    }

    @Override
    public List<Emballage> findByType(TypeEmballage type) {
        return dataSource.findByTypeEmballage(type).stream()
                .map(emballageMapper::toDomain)
                .toList();
    }
}
