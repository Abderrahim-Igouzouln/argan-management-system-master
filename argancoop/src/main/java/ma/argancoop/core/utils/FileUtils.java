package ma.argancoop.core.utils;

import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public final class FileUtils {

    private static final String APP_DATA_DIR = System.getProperty("user.home") + "/.argancoop";

    private FileUtils() {}

    public static File showSavePdfDialog(Window owner, String titre, String nomFichier) {
        FileChooser fc = new FileChooser();
        fc.setTitle(titre);
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers PDF", "*.pdf"));
        fc.setInitialFileName(nomFichier);
        return fc.showSaveDialog(owner);
    }

    public static File showSaveExcelDialog(Window owner, String titre, String nomFichier) {
        FileChooser fc = new FileChooser();
        fc.setTitle(titre);
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers Excel", "*.xlsx"));
        fc.setInitialFileName(nomFichier);
        return fc.showSaveDialog(owner);
    }

    public static File showOpenImageDialog(Window owner, String titre) {
        FileChooser fc = new FileChooser();
        fc.setTitle(titre);
        fc.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif"),
                new FileChooser.ExtensionFilter("Tous les fichiers", "*.*")
        );
        return fc.showOpenDialog(owner);
    }

    public static File showSaveBackupDialog(Window owner, String titre, String nomFichier) {
        FileChooser fc = new FileChooser();
        fc.setTitle(titre);
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Sauvegardes", "*.bak", "*.sql", "*.dump"));
        fc.setInitialFileName(nomFichier);
        return fc.showSaveDialog(owner);
    }

    public static File showOpenBackupDialog(Window owner, String titre) {
        FileChooser fc = new FileChooser();
        fc.setTitle(titre);
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Sauvegardes", "*.bak", "*.sql", "*.dump"));
        return fc.showOpenDialog(owner);
    }

    public static Path getAppDataDir() {
        Path dir = Paths.get(APP_DATA_DIR);
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            throw new RuntimeException("Impossible de créer le répertoire de données: " + APP_DATA_DIR, e);
        }
        return dir;
    }

    public static Path getAppDataPath(String subDir) {
        Path dir = getAppDataDir().resolve(subDir);
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            throw new RuntimeException("Impossible de créer le répertoire: " + subDir, e);
        }
        return dir;
    }

    public static String getExtension(File file) {
        String name = file.getName();
        int dot = name.lastIndexOf('.');
        return dot == -1 ? "" : name.substring(dot).toLowerCase();
    }

    public static void copyFile(Path source, Path target) throws IOException {
        Files.createDirectories(target.getParent());
        Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
    }

    public static void deleteFile(Path path) throws IOException {
        Files.deleteIfExists(path);
    }
}
