package ma.argancoop.modules.rapports.data.repositories;

import lombok.RequiredArgsConstructor;
import ma.argancoop.modules.rapports.data.datasources.RapportLocalDataSource;
import ma.argancoop.modules.rapports.data.mappers.RapportMapper;
import ma.argancoop.modules.rapports.domain.entities.Rapport;
import ma.argancoop.modules.rapports.domain.entities.TypeRapport;
import ma.argancoop.modules.rapports.domain.repositories.RapportRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class RapportRepositoryImpl implements RapportRepository {

    private final RapportLocalDataSource dataSource;
    private final RapportMapper mapper;

    @Override
    public Rapport save(Rapport rapport) {
        return dataSource.save(rapport);
    }

    @Override
    public List<Rapport> findAll() {
        return dataSource.findAll();
    }

    @Override
    public Optional<Rapport> findByType(TypeRapport type) {
        return dataSource.findByType(type);
    }
}
