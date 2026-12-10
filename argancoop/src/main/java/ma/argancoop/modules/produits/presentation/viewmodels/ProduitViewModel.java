package ma.argancoop.modules.produits.presentation.viewmodels;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import ma.argancoop.modules.produits.domain.entities.Produit;
import ma.argancoop.modules.produits.domain.usecases.GetAllProduitsUseCase;

/**
 * ViewModel for product screens.
 */
public class ProduitViewModel {

    private final GetAllProduitsUseCase getAllProduitsUseCase;
    private final ObservableList<Produit> produits = FXCollections.observableArrayList();

    public ProduitViewModel(GetAllProduitsUseCase getAllProduitsUseCase) {
        this.getAllProduitsUseCase = getAllProduitsUseCase;
    }

    public void loadProduits() {
        produits.setAll(getAllProduitsUseCase.execute());
    }

    public ObservableList<Produit> produitsProperty() {
        return produits;
    }
}
