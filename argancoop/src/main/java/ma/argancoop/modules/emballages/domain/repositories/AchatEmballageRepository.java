package ma.argancoop.modules.emballages.domain.repositories;

import ma.argancoop.modules.emballages.domain.entities.AchatEmballage;
import java.util.List;

/**
 * Repository interface for packaging purchase data access.
 */
public interface AchatEmballageRepository {
    AchatEmballage save(AchatEmballage achat);
    List<AchatEmballage> findAll();
}
