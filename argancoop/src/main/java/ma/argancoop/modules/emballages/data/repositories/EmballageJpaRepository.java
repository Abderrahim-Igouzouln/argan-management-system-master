package ma.argancoop.modules.emballages.data.repositories;

import ma.argancoop.modules.emballages.data.entities.EmballageJpaEntity;
import ma.argancoop.modules.emballages.domain.entities.TypeEmballage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EmballageJpaRepository extends JpaRepository<EmballageJpaEntity, UUID> {
    List<EmballageJpaEntity> findByTypeEmballage(TypeEmballage typeEmballage);
}
