package ma.argancoop.modules.matieres.data.repositories;

import lombok.RequiredArgsConstructor;
import ma.argancoop.modules.matieres.data.entities.AchatMatiereJpaEntity;
import ma.argancoop.modules.matieres.data.mappers.AchatMatiereMapper;
import ma.argancoop.modules.matieres.domain.entities.AchatMatiere;
import ma.argancoop.modules.matieres.domain.repositories.AchatMatiereRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class AchatMatiereRepositoryImpl implements AchatMatiereRepository {

    private final AchatMatiereJpaRepository jpaRepository;
    private final AchatMatiereMapper mapper;

    @Override
    public AchatMatiere save(AchatMatiere achat) {
        AchatMatiereJpaEntity entity = mapper.toJpa(achat);
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public List<AchatMatiere> findAll() {
        return jpaRepository.findAll().stream()
                .map(mapper::toDomain)
                .toList();
    }
}
