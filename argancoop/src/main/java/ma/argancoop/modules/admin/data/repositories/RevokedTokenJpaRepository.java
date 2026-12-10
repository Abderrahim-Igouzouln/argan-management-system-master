package ma.argancoop.modules.admin.data.repositories;

import ma.argancoop.modules.admin.data.entities.RevokedTokenJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.UUID;

@Repository
public interface RevokedTokenJpaRepository extends JpaRepository<RevokedTokenJpaEntity, UUID> {

    boolean existsByJti(String jti);
    void deleteByExpiresAtBefore(LocalDateTime before);
}
