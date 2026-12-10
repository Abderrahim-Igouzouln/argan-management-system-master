package ma.argancoop.modules.emballages.data.repositories;

import ma.argancoop.modules.emballages.data.entities.AchatEmballageJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface AchatEmballageJpaRepository extends JpaRepository<AchatEmballageJpaEntity, UUID> {
}
