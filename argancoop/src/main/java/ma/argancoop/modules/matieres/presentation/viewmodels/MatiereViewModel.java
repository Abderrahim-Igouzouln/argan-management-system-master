package ma.argancoop.modules.matieres.presentation.viewmodels;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import ma.argancoop.modules.matieres.domain.entities.MatierePremiere;
import ma.argancoop.modules.matieres.domain.usecases.GetAllMatieresUseCase;

/**
 * ViewModel for raw material screens.
 */
public class MatiereViewModel {

    private final GetAllMatieresUseCase getAllMatieresUseCase;
    private final ObservableList<MatierePremiere> matieres = FXCollections.observableArrayList();

    public MatiereViewModel(GetAllMatieresUseCase getAllMatieresUseCase) {
        this.getAllMatieresUseCase = getAllMatieresUseCase;
    }

    public void loadMatieres() {
        matieres.setAll(getAllMatieresUseCase.execute());
    }

    public ObservableList<MatierePremiere> matieresProperty() {
        return matieres;
    }
}
