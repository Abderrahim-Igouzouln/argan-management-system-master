package ma.argancoop.modules.emballages.data.repositories;

import lombok.RequiredArgsConstructor;
import ma.argancoop.modules.emballages.data.entities.AchatEmballageJpaEntity;
import ma.argancoop.modules.emballages.data.mappers.AchatEmballageMapper;
import ma.argancoop.modules.emballages.domain.entities.AchatEmballage;
import ma.argancoop.modules.emballages.domain.repositories.AchatEmballageRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class AchatEmballageRepositoryImpl implements AchatEmballageRepository {

    private final AchatEmballageJpaRepository jpaRepository;
    private final AchatEmballageMapper mapper;

    @Override
    public AchatEmballage save(AchatEmballage achat) {
        AchatEmballageJpaEntity entity = mapper.toJpa(achat);
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public List<AchatEmballage> findAll() {
        return jpaRepository.findAll().stream()
                .map(mapper::toDomain)
                .toList();
    }
}
