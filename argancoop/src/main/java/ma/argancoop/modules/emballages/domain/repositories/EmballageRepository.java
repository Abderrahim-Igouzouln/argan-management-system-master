package ma.argancoop.modules.emballages.domain.repositories;

import ma.argancoop.modules.emballages.domain.entities.Emballage;
import ma.argancoop.modules.emballages.domain.entities.TypeEmballage;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmballageRepository {
    Emballage save(Emballage emballage);
    Optional<Emballage> findById(UUID id);
    List<Emballage> findAll();
    List<Emballage> findByType(TypeEmballage type);
}
