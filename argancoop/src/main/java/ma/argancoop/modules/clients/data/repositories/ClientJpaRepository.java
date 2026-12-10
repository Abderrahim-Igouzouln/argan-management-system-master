package ma.argancoop.modules.clients.data.repositories;

import ma.argancoop.modules.clients.data.entities.ClientJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ClientJpaRepository extends JpaRepository<ClientJpaEntity, UUID> {
    List<ClientJpaEntity> findByTelephone(String telephone);
    List<ClientJpaEntity> findByVille(String ville);
    List<ClientJpaEntity> findByTypeClient(String typeClient);
}
