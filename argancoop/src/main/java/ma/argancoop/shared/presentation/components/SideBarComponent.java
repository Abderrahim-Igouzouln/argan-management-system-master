package ma.argancoop.shared.presentation.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import ma.argancoop.application.navigation.NavigationManager;
import ma.argancoop.application.navigation.Route;
import ma.argancoop.application.session.SessionManager;
import ma.argancoop.application.session.UserSession;
import ma.argancoop.shared.authorization.PermissionChecker;
import ma.argancoop.shared.constants.Permissions;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SideBarComponent extends VBox {

    private final NavigationManager navigationManager;
    private final UserSession userSession;
    private final SessionManager sessionManager;
    private final PermissionChecker permissionChecker;

    @Getter
    private Button activeNav;

    public void init() {
        setStyle("-fx-background-color: #2C1810; -fx-min-width: 250; -fx-max-width: 250; -fx-padding: 15 0;");
        setSpacing(2);
        setAlignment(Pos.TOP_CENTER);

        Text logo = new Text("\uD83C\uDF3F Argan\u00B7Coop");
        logo.setStyle("-fx-fill: #C9953C; -fx-font-size: 20px; -fx-font-weight: bold;");
        VBox.setMargin(logo, new Insets(0, 0, 20, 15));
        getChildren().add(logo);

        addNavItem("\uD83D\uDCCA", "Dashboard", Route.DASHBOARD, true);
        addNavItem("\uD83D\uDCE6", "Produits", Route.PRODUITS_LIST, permissionChecker.hasPermission(Permissions.PRODUIT_VIEW));
        addNavItem("\uD83C\uDF31", "Mati\u00E8res", Route.MATIERES_LIST, permissionChecker.hasPermission(Permissions.PRODUIT_VIEW));
        addNavItem("\uD83D\uDCE6", "Emballages", Route.EMBALLAGES_LIST, permissionChecker.hasPermission(Permissions.PRODUIT_VIEW));
        addNavItem("\uD83D\uDC77", "Travailleurs", Route.TRAVAILLEURS_LIST, true);
        addNavItem("\uD83D\uDC65", "Employ\u00E9s", Route.EMPLOYES_LIST, true);
        addNavItem("\uD83D\uDED2", "Commandes", Route.COMMANDES_LIST, permissionChecker.hasPermission(Permissions.COMMANDE_VIEW));
        addNavItem("\uD83E\uDD1D", "Clients", Route.CLIENTS_LIST, permissionChecker.hasPermission(Permissions.CLIENT_VIEW));
        addNavItem("\uD83D\uDE9A", "Fournisseurs", Route.FOURNISSEURS_LIST, true);

        Region spacer = new Region();
        spacer.setPrefHeight(20);
        getChildren().add(spacer);

        addNavItem("\uD83D\uDCC8", "Rapports", Route.RAPPORTS, true);
        addNavItem("\uD83D\uDD12", "Admin", Route.ADMIN, permissionChecker.hasPermission(Permissions.ADMIN_ACCESS));
        addNavItem("\u2699\uFE0F", "Param\u00E8tres", Route.PARAMETRES, true);

        Region bottomSpacer = new Region();
        VBox.setVgrow(bottomSpacer, javafx.scene.layout.Priority.ALWAYS);
        getChildren().add(bottomSpacer);

        Button logoutBtn = new Button("\uD83D\uDEAA  D\u00E9connexion");
        logoutBtn.getStyleClass().add("nav-item");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setStyle(logoutBtn.getStyle() + "-fx-text-fill: #E74C3C;");
        logoutBtn.setOnAction(e -> sessionManager.logout());
        getChildren().add(logoutBtn);
    }

    private void addNavItem(String icon, String label, Route route, boolean visible) {
        if (!visible) return;
        Button btn = new Button(icon + "  " + label);
        btn.getStyleClass().add("nav-item");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setOnAction(e -> {
            setActiveNav(btn);
            navigationManager.navigateTo(route);
        });
        getChildren().add(btn);
    }

    public void setActiveNav(Button navButton) {
        if (activeNav != null) {
            activeNav.getStyleClass().remove("active");
        }
        activeNav = navButton;
        if (activeNav != null) {
            activeNav.getStyleClass().add("active");
        }
    }
}
