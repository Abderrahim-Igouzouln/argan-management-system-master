package ma.argancoop.core.backup;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.stream.Stream;

@Service
public class AutoBackupService {

    private static final Logger log = LoggerFactory.getLogger(AutoBackupService.class);

    private final String backupDir;

    public AutoBackupService(@Value("${app.backup.directory:${user.home}/.argancoop/backups}") String backupDir) {
        this.backupDir = backupDir;
    }

    @PostConstruct
    void init() {
        File dir = new File(backupDir);
        if (!dir.exists()) {
            dir.mkdirs();
            log.info("Backup directory created: {}", backupDir);
        }
    }

    @Scheduled(cron = "${app.backup.cron:0 0 2 * * ?}")
    public void scheduledBackup() {
        log.info("Starting scheduled backup at {}", LocalDateTime.now());
        try {
            performBackup();
            log.info("Scheduled backup completed successfully");
        } catch (Exception e) {
            log.error("Scheduled backup failed: {}", e.getMessage(), e);
        }
    }

    public String performBackup() throws Exception {
        new File(backupDir).mkdirs();
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String backupFile = backupDir + "/argancoop-" + dateStr + ".sql";

        String url = "jdbc:h2:file:" + System.getProperty("user.home") + "/.argancoop/data/cooperative";
        try (Connection conn = DriverManager.getConnection(url, "sa", "");
             Statement stmt = conn.createStatement()) {
            var rs = stmt.executeQuery("SCRIPT TO '" + backupFile.replace("\\", "\\\\") + "'");
            if (rs.next()) rs.getString(1);
        }

        cleanupOldBackups();
        return backupFile;
    }

    private void cleanupOldBackups() {
        int maxBackups = 30;
        Path dir = Paths.get(backupDir);
        if (!Files.exists(dir)) return;
        try (Stream<Path> files = Files.list(dir)) {
            files.filter(p -> p.toString().endsWith(".sql"))
                    .sorted(Comparator.reverseOrder())
                    .skip(maxBackups)
                    .forEach(p -> {
                        try { Files.deleteIfExists(p); log.info("Deleted old backup: {}", p); }
                        catch (Exception e) { log.warn("Failed to delete old backup {}: {}", p, e.getMessage()); }
                    });
        } catch (Exception e) {
            log.warn("Failed to cleanup old backups: {}", e.getMessage());
        }
    }
}
