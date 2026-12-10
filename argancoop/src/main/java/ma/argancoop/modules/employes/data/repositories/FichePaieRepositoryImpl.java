package ma.argancoop.modules.employes.data.repositories;

import lombok.RequiredArgsConstructor;
import ma.argancoop.modules.employes.data.entities.FichePaieJpaEntity;
import ma.argancoop.modules.employes.data.mappers.FichePaieMapper;
import ma.argancoop.modules.employes.domain.entities.FichePaie;
import ma.argancoop.modules.employes.domain.repositories.FichePaieRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class FichePaieRepositoryImpl implements FichePaieRepository {

    private final FichePaieJpaRepository jpaRepository;
    private final FichePaieMapper mapper;

    @Override
    public FichePaie save(FichePaie fichePaie) {
        FichePaieJpaEntity entity = mapper.toJpa(fichePaie);
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public List<FichePaie> findByEmployeId(UUID employeId) {
        return jpaRepository.findByEmployeId(employeId).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<FichePaie> findByEmployeIdAndMoisAndAnnee(UUID employeId, int mois, int annee) {
        return jpaRepository.findByEmployeIdAndMoisAndAnnee(employeId, mois, annee).stream()
                .map(mapper::toDomain)
                .toList();
    }
}
