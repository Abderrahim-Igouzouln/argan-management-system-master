package ma.argancoop.modules.admin.domain.usecases;

import ma.argancoop.modules.admin.domain.entities.BackupRecord;
import ma.argancoop.modules.admin.domain.repositories.BackupRepository;
import org.springframework.stereotype.Service;

/**
 * Implementation of CreateBackupUseCase.
 */
@Service
public class CreateBackupUseCaseImpl implements CreateBackupUseCase {

    private final BackupRepository backupRepository;

    public CreateBackupUseCaseImpl(BackupRepository backupRepository) {
        this.backupRepository = backupRepository;
    }

    @Override
    public BackupRecord execute() {
        return null;
    }
}
