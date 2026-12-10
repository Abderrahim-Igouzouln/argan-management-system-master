package ma.argancoop.modules.admin.data.repositories;

import ma.argancoop.modules.admin.domain.entities.BackupRecord;
import ma.argancoop.modules.admin.domain.repositories.BackupRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Implementation of BackupRepository.
 */
@Repository
public class BackupRepositoryImpl implements BackupRepository {

    @Override
    public BackupRecord save(BackupRecord backup) {
        return null;
    }

    @Override
    public List<BackupRecord> findAll() {
        return List.of();
    }
}
