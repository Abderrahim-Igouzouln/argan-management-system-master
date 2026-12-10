package ma.argancoop.modules.employes.data.repositories;

import lombok.RequiredArgsConstructor;
import ma.argancoop.modules.employes.data.datasources.EmployeLocalDataSource;
import ma.argancoop.modules.employes.data.mappers.EmployeMapper;
import ma.argancoop.modules.employes.domain.entities.Employe;
import ma.argancoop.modules.employes.domain.entities.Poste;
import ma.argancoop.modules.employes.domain.repositories.EmployeRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class EmployeRepositoryImpl implements EmployeRepository {

    private final EmployeLocalDataSource dataSource;
    private final EmployeMapper employeMapper;

    @Override
    public Employe save(Employe employe) {
        var entity = employeMapper.toJpa(employe);
        return employeMapper.toDomain(dataSource.save(entity));
    }

    @Override
    public Optional<Employe> findById(UUID id) {
        return dataSource.findById(id).map(employeMapper::toDomain);
    }

    @Override
    public List<Employe> findAll() {
        return dataSource.findAll().stream()
                .map(employeMapper::toDomain)
                .toList();
    }

    @Override
    public List<Employe> findByPoste(Poste poste) {
        return dataSource.findByPoste(poste).stream()
                .map(employeMapper::toDomain)
                .toList();
    }

    @Override
    public List<Employe> findByActif(boolean actif) {
        return dataSource.findByActif(actif).stream()
                .map(employeMapper::toDomain)
                .toList();
    }
}
