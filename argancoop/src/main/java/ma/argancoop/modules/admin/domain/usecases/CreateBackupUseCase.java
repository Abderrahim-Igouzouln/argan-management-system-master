package ma.argancoop.modules.admin.domain.usecases;

import ma.argancoop.modules.admin.domain.entities.BackupRecord;

/**
 * Use case interface for creating a backup.
 */
public interface CreateBackupUseCase {
    BackupRecord execute();
}
