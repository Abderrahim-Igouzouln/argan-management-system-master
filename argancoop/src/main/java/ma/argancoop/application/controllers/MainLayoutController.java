package ma.argancoop.application.controllers;

import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.geometry.Bounds;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.Cursor;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import lombok.RequiredArgsConstructor;
import ma.argancoop.application.navigation.NavigationManager;
import ma.argancoop.application.navigation.Route;
import ma.argancoop.application.session.SessionManager;
import ma.argancoop.application.session.UserSession;
import ma.argancoop.core.i18n.I18nService;
import ma.argancoop.shared.authorization.PermissionChecker;
import ma.argancoop.shared.constants.Permissions;
import ma.argancoop.shared.constants.Roles;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
@RequiredArgsConstructor
public class MainLayoutController {

    private final SessionManager sessionManager;
    private final UserSession userSession;
    private final NavigationManager navigationManager;
    private final I18nService i18nService;
    private final PermissionChecker permissionChecker;

    @FXML private HBox topBar;
    @FXML private VBox sidebar;
    @FXML private VBox contentArea;
    @FXML private ScrollPane scrollPane;
    @FXML private Label userInfoLabel;
    @FXML private Label userRoleLabel;
    @FXML private Label pageTitleLabel;
    @FXML private Button logoutBtn;
    @FXML private Button languageToggleBtn;
    @FXML private Button notifBtn;

    private VBox navItemsContainer;
    private Button activeNavBtn;

    @FXML
    public void initialize() {
        buildSidebar();
        refreshUserInfo();
        navigationManager.enableDrag(topBar);
        contentArea.minHeightProperty().bind(Bindings.createDoubleBinding(
                () -> { Bounds b = scrollPane.getViewportBounds(); return b != null ? b.getHeight() : 0; },
                scrollPane.viewportBoundsProperty()));
        setupKeyboardShortcuts();
    }

    private void setupKeyboardShortcuts() {
        topBar.sceneProperty().addListener((obs, old, scene) -> {
            if (scene != null) {
                scene.setOnKeyPressed(e -> {
                    if (!e.isControlDown()) return;
                    switch (e.getCode()) {
                        case N -> navigationManager.navigateTo(Route.NEW_COMMANDE);
                        case D -> navigationManager.navigateTo(Route.DASHBOARD);
                        case F -> { var s = contentArea.lookup(".search-bar"); if (s != null) s.requestFocus(); }
                        case P -> handlePrint();
                        case R -> handleRefreshCurrentPage();
                    }
                });
            }
        });
    }

    private void refreshUserInfo() {
        if (userSession.isLoggedIn()) {
            userInfoLabel.setText(userSession.getUsername());
            String roleName = getRoleDisplayName(userSession.getRole());
            userRoleLabel.setText(roleName);
            userRoleLabel.getStyleClass().removeIf(c -> c.startsWith("role-badge-"));
            userRoleLabel.getStyleClass().add("role-badge-" + userSession.getRole().name().toLowerCase());
        }
        languageToggleBtn.setText(i18nService.isArabic() ? "FR" : "عربي");
    }

    private String getRoleDisplayName(Roles role) {
        return i18nService.get("role." + role.name().toLowerCase());
    }

    public void rebuildSidebar() {
        buildSidebar();
    }

    private void buildSidebar() {
        sidebar.getStyleClass().add("sidebar");
        sidebar.getChildren().clear();

        VBox userBlock = new VBox(4);
        userBlock.getStyleClass().add("sidebar-user-block");
        Label avatarLabel = new Label(getAvatarLetter());
        avatarLabel.getStyleClass().add("sidebar-avatar");
        Label sidebarUsername = new Label(userSession.getUsername());
        sidebarUsername.getStyleClass().add("sidebar-username");
        Label sidebarRole = new Label(getRoleDisplayName(userSession.getRole()));
        sidebarRole.getStyleClass().add("sidebar-role");
        userBlock.getChildren().addAll(avatarLabel, sidebarUsername, sidebarRole);
        sidebar.getChildren().add(userBlock);

        javafx.scene.control.Separator sep = new javafx.scene.control.Separator();
        sep.getStyleClass().add("sidebar-separator");
        sidebar.getChildren().add(sep);

        navItemsContainer = new VBox();
        navItemsContainer.getStyleClass().add("nav-items-container");
        addSection("nav.section.main", Route.DASHBOARD);
        addItem("📊", "nav.dashboard", Route.DASHBOARD, true);

        addSection("nav.section.sales", Route.COMMANDES_LIST);
        addItem("🛒", "nav.commandes", Route.COMMANDES_LIST,
                permissionChecker.hasPermission(Permissions.COMMANDE_VIEW) || userSession.isAdmin());
        addItem("👥", "nav.clients", Route.CLIENTS_LIST,
                permissionChecker.hasPermission(Permissions.CLIENT_VIEW) || userSession.isAdmin());

        addSection("nav.section.stock", Route.PRODUITS_LIST);
        addItem("📦", "nav.produits", Route.PRODUITS_LIST,
                permissionChecker.hasPermission(Permissions.PRODUIT_VIEW) || userSession.isAdmin());
        addItem("🌱", "nav.matieres", Route.MATIERES_LIST,
                permissionChecker.hasPermission(Permissions.PRODUIT_VIEW) || userSession.isAdmin());
        addItem("📫", "nav.emballages", Route.EMBALLAGES_LIST,
                permissionChecker.hasPermission(Permissions.PRODUIT_VIEW) || userSession.isAdmin());

        addSection("nav.section.suppliers", Route.FOURNISSEURS_LIST);
        addItem("🚚", "nav.fournisseurs", Route.FOURNISSEURS_LIST,
                userSession.isAdmin() || userSession.getRole() == Roles.MANAGER);

        addSection("nav.section.hr", Route.TRAVAILLEURS_LIST);
        addItem("👷", "nav.travailleurs", Route.TRAVAILLEURS_LIST,
                userSession.isAdmin() || userSession.getRole() == Roles.MANAGER);
        addItem("👔", "nav.employes", Route.EMPLOYES_LIST,
                userSession.isAdmin() || userSession.getRole() == Roles.MANAGER);

        addSection("nav.section.inventory", Route.INVENTAIRE);
        addItem("📋", "nav.inventaire", Route.INVENTAIRE,
                permissionChecker.hasPermission(Permissions.INVENTAIRE_VIEW) || userSession.isAdmin());

        addSection("nav.section.analytics", Route.RAPPORTS);
        addItem("📈", "nav.rapports", Route.RAPPORTS,
                permissionChecker.hasPermission(Permissions.REPORT_VIEW) || userSession.isAdmin());
        addItem("🔔", "nav.notifications", Route.NOTIFICATIONS,
                permissionChecker.hasPermission(Permissions.NOTIFICATION_VIEW) || userSession.isLoggedIn());

        addSection("nav.section.config", Route.PARAMETRES);
        addItem("⚙️", "nav.parametres", Route.PARAMETRES,
                permissionChecker.hasPermission(Permissions.SETTINGS_ACCESS) || userSession.isAdmin());
        addItem("🔐", "nav.admin", Route.ADMIN,
                permissionChecker.hasPermission(Permissions.ADMIN_ACCESS));

        ScrollPane navScroll = new ScrollPane(navItemsContainer);
        navScroll.getStyleClass().add("sidebar-scroll");
        navScroll.setFitToWidth(true);
        navScroll.setHbarPolicy(javafx.scene.control.ScrollPane.ScrollBarPolicy.NEVER);
        navScroll.setVbarPolicy(javafx.scene.control.ScrollPane.ScrollBarPolicy.AS_NEEDED);
        VBox.setVgrow(navScroll, javafx.scene.layout.Priority.ALWAYS);
        sidebar.getChildren().add(navScroll);

        Button logoutNavBtn = createNavButton("⏻", "nav.logout");
        logoutNavBtn.getStyleClass().add("nav-item-logout");
        logoutNavBtn.setOnAction(e -> sessionManager.logout());
        sidebar.getChildren().add(logoutNavBtn);
    }

    private String getAvatarLetter() {
        String name = userSession.getUsername();
        return name != null && !name.isEmpty() ? String.valueOf(name.charAt(0)).toUpperCase() : "?";
    }

    private void addSection(String key, Route route) {
        Label section = new Label(i18nService.get(key));
        section.getStyleClass().add("nav-section-label");
        section.setCursor(Cursor.HAND);
        section.setOnMouseClicked(e -> navigationManager.navigateTo(route));
        navItemsContainer.getChildren().add(section);
    }

    private void addItem(String icon, String labelKey, Route route, boolean visible) {
        if (!visible) return;
        String label = i18nService.get(labelKey);
        Button btn = createNavButton(icon, label);
        btn.setOnAction(e -> {
            setActiveNav(btn);
            navigationManager.navigateTo(route);
        });
        navItemsContainer.getChildren().add(btn);
        if (route == Route.DASHBOARD && activeNavBtn == null) {
            setActiveNav(btn);
            // Do NOT navigate here — buildSidebar() runs during MainLayout loading,
            // and navigateTo() would recursively call ensureMainLayout() before
            // loader.load() returns, causing a blank page after login.
        }
    }

    private Button createNavButton(String icon, String label) {
        Button btn = new Button(icon + "  " + label);
        btn.getStyleClass().add("nav-item");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        return btn;
    }

    private void setActiveNav(Button btn) {
        if (activeNavBtn != null) {
            activeNavBtn.getStyleClass().remove("active");
        }
        activeNavBtn = btn;
        if (btn != null) {
            btn.getStyleClass().add("active");
        }
    }

    public void showContent(Parent node) {
        contentArea.getChildren().setAll(node);
        VBox.setVgrow(node, Priority.ALWAYS);
        scrollPane.setVvalue(0);
    }

    public void setPageTitle(String title) {
        if (pageTitleLabel != null) pageTitleLabel.setText(title);
    }

    @FXML
    public void handleLogout() {
        sessionManager.logout();
    }

    @FXML
    public void handleNotifications() {
        navigationManager.navigateTo(Route.NOTIFICATIONS);
    }

    private void handlePrint() {
        System.out.println("📄 Impression déclenchée (Ctrl+P)");
    }

    private void handleRefreshCurrentPage() {
        System.out.println("🔄 Rafraîchissement de la page (Ctrl+R)");
    }

    @FXML
    public void toggleLanguage() {
        if (i18nService.isArabic()) {
            i18nService.switchToFrench();
        } else {
            i18nService.switchToArabic();
        }
        navigationManager.applyLocale();
        languageToggleBtn.setText(i18nService.isArabic() ? "FR" : "عربي");
        refreshUserInfo();
        rebuildSidebar();
        navigationManager.refreshCurrentContent();
    }
}
