package ma.argancoop.modules.fournisseurs.data.repositories;

import ma.argancoop.modules.fournisseurs.data.datasources.FournisseurLocalDataSource;
import ma.argancoop.modules.fournisseurs.data.mappers.FournisseurMapper;
import ma.argancoop.modules.fournisseurs.domain.entities.Fournisseur;
import ma.argancoop.modules.fournisseurs.domain.repositories.FournisseurRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implementation of FournisseurRepository.
 */
@Repository
public class FournisseurRepositoryImpl implements FournisseurRepository {

    private final FournisseurLocalDataSource dataSource;
    private final FournisseurMapper fournisseurMapper;

    public FournisseurRepositoryImpl(FournisseurLocalDataSource dataSource, FournisseurMapper fournisseurMapper) {
        this.dataSource = dataSource;
        this.fournisseurMapper = fournisseurMapper;
    }

    @Override
    public Fournisseur save(Fournisseur fournisseur) {
        var entity = fournisseurMapper.toJpa(fournisseur);
        return fournisseurMapper.toDomain(dataSource.save(entity));
    }

    @Override
    public Optional<Fournisseur> findById(Long id) {
        return dataSource.findById(id).map(fournisseurMapper::toDomain);
    }

    @Override
    public List<Fournisseur> findAll() {
        return dataSource.findAll().stream()
                .map(fournisseurMapper::toDomain)
                .collect(Collectors.toList());
    }
}
