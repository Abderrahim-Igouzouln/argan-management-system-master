package ma.argancoop.modules.employes.presentation.viewmodels;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import ma.argancoop.modules.employes.domain.entities.Employe;

/**
 * ViewModel for employee screens.
 */
public class EmployeViewModel {

    private final ObservableList<Employe> employes = FXCollections.observableArrayList();

    public ObservableList<Employe> employesProperty() {
        return employes;
    }
}
