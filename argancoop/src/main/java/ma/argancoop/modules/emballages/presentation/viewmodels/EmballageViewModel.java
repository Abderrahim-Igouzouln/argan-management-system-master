package ma.argancoop.modules.emballages.presentation.viewmodels;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import ma.argancoop.modules.emballages.domain.entities.Emballage;

/**
 * ViewModel for packaging screens.
 */
public class EmballageViewModel {

    private final ObservableList<Emballage> emballages = FXCollections.observableArrayList();

    public ObservableList<Emballage> emballagesProperty() {
        return emballages;
    }
}
