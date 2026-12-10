package ma.argancoop.modules.travailleurs.presentation.viewmodels;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import ma.argancoop.modules.travailleurs.domain.entities.Travailleur;

/**
 * ViewModel for worker screens.
 */
public class TravailleurViewModel {

    private final ObservableList<Travailleur> travailleurs = FXCollections.observableArrayList();

    public ObservableList<Travailleur> travailleursProperty() {
        return travailleurs;
    }
}
