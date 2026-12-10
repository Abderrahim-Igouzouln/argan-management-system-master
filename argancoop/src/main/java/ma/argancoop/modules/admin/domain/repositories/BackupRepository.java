package ma.argancoop.modules.admin.domain.repositories;

import ma.argancoop.modules.admin.domain.entities.BackupRecord;
import java.util.List;

/**
 * Repository interface for backup data access.
 */
public interface BackupRepository {
    BackupRecord save(BackupRecord backup);
    List<BackupRecord> findAll();
}
