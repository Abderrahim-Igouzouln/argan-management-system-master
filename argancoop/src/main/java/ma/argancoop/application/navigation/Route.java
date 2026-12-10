package ma.argancoop.application.navigation;

public enum Route {

    LOGIN                   ("/fxml/auth/LoginView.fxml"),
    DASHBOARD               ("/fxml/dashboard/DashboardView.fxml"),
    PRODUITS_LIST           ("/fxml/produits/ProduitListView.fxml"),
    PRODUITS_FORM           ("/fxml/produits/ProduitFormView.fxml"),
    MATIERES_LIST           ("/fxml/matieres/MatiereListView.fxml"),
    MATIERES_FORM           ("/fxml/matieres/MatiereFormView.fxml"),
    EMBALLAGES_LIST         ("/fxml/emballages/EmballageListView.fxml"),
    EMBALLAGES_FORM         ("/fxml/emballages/EmballageFormView.fxml"),
    TRAVAILLEURS_LIST       ("/fxml/travailleurs/TravailleurListView.fxml"),
    TRAVAILLEURS_FORM       ("/fxml/travailleurs/TravailleurFormView.fxml"),
    PRESENCE                ("/fxml/travailleurs/PresenceView.fxml"),
    EMPLOYES_LIST           ("/fxml/employes/EmployeListView.fxml"),
    EMPLOYES_FORM           ("/fxml/employes/EmployeFormView.fxml"),
    COMMANDES_LIST          ("/fxml/commandes/CommandeListView.fxml"),
    COMMANDE_DETAIL         ("/fxml/commandes/CommandeDetailView.fxml"),
    NEW_COMMANDE            ("/fxml/commandes/NewCommandeView.fxml"),
    CLIENTS_LIST            ("/fxml/clients/ClientListView.fxml"),
    CLIENTS_FORM            ("/fxml/clients/ClientFormView.fxml"),
    FOURNISSEURS_LIST       ("/fxml/fournisseurs/FournisseurListView.fxml"),
    FOURNISSEURS_FORM       ("/fxml/fournisseurs/FournisseurFormView.fxml"),
    RAPPORTS                ("/fxml/rapports/RapportView.fxml"),
    ADMIN                   ("/fxml/admin/AdminView.fxml"),
    NOTIFICATIONS           ("/fxml/notifications/NotificationCenterView.fxml"),
    INVENTAIRE              ("/fxml/inventaire/InventaireView.fxml"),
    PARAMETRES              ("/fxml/parametres/SettingsView.fxml");

    private final String fxmlPath;

    Route(String fxmlPath) {
        this.fxmlPath = fxmlPath;
    }

    public String getFxmlPath() {
        return fxmlPath;
    }
}
