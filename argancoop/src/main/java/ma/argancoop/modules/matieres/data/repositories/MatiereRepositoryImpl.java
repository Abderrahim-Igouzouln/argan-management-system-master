package ma.argancoop.modules.matieres.data.repositories;

import lombok.RequiredArgsConstructor;
import ma.argancoop.modules.matieres.data.datasources.MatiereLocalDataSource;
import ma.argancoop.modules.matieres.data.mappers.MatiereMapper;
import ma.argancoop.modules.matieres.domain.entities.MatierePremiere;
import ma.argancoop.modules.matieres.domain.entities.TypeMatiere;
import ma.argancoop.modules.matieres.domain.repositories.MatiereRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class MatiereRepositoryImpl implements MatiereRepository {

    private final MatiereLocalDataSource dataSource;
    private final MatiereMapper matiereMapper;

    @Override
    public MatierePremiere save(MatierePremiere matiere) {
        var entity = matiereMapper.toJpa(matiere);
        return matiereMapper.toDomain(dataSource.save(entity));
    }

    @Override
    public Optional<MatierePremiere> findById(UUID id) {
        return dataSource.findById(id).map(matiereMapper::toDomain);
    }

    @Override
    public List<MatierePremiere> findAll() {
        return dataSource.findAll().stream()
                .map(matiereMapper::toDomain)
                .toList();
    }

    @Override
    public List<MatierePremiere> findByType(TypeMatiere type) {
        return dataSource.findByTypeMatiere(type).stream()
                .map(matiereMapper::toDomain)
                .toList();
    }
}
