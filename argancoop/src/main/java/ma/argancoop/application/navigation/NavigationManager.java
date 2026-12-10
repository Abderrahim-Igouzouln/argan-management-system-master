package ma.argancoop.application.navigation;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import lombok.Getter;
import ma.argancoop.application.controllers.MainLayoutController;
import ma.argancoop.application.providers.ThemeProvider;
import ma.argancoop.core.i18n.I18nService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class NavigationManager {

    private static NavigationManager instance;

    @Getter
    private Stage primaryStage;

    @Autowired private I18nService i18nService;
    @Autowired private ApplicationContext applicationContext;
    @Autowired private RouteGuard routeGuard;
    @Autowired private ThemeProvider themeProvider;

    private Parent mainLayout;
    private MainLayoutController mainLayoutController;
    private Route currentRoute;

    public NavigationManager() { instance = this; }
    public static NavigationManager getInstance() { return instance; }

    public void initPrimaryStage(Stage stage) {
        this.primaryStage = stage;
        stage.setOnCloseRequest(e -> { e.consume(); confirmExit(); });
    }

    public void navigateTo(Route route) {
        currentRoute = route;
        if (route != Route.LOGIN && !routeGuard.hasAccess(route)) {
            navigateTo(Route.LOGIN);
            return;
        }
        try {
            if (route == Route.LOGIN) {
                mainLayout = null;
                mainLayoutController = null;
                setSceneRoot(loadView(route));
            } else {
                ensureMainLayout();
                mainLayoutController.showContent(loadView(route));
                setSceneRoot(mainLayout);
                updatePageTitle(route);
            }
            applyLocale();
        } catch (Exception e) {
            System.err.println("Navigation failed to " + route + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void refreshCurrentContent() {
        if (currentRoute != null && currentRoute != Route.LOGIN) {
            mainLayoutController.showContent(loadView(currentRoute));
            updatePageTitle(currentRoute);
        }
    }

    private void updatePageTitle(Route route) {
        String key = getTitleKeyForRoute(route);
        if (key != null) {
            mainLayoutController.setPageTitle(i18nService.get(key));
        }
    }

    private String getTitleKeyForRoute(Route route) {
        return switch (route) {
            case DASHBOARD -> "nav.dashboard";
            case COMMANDES_LIST, NEW_COMMANDE, COMMANDE_DETAIL -> "nav.commandes";
            case CLIENTS_LIST, CLIENTS_FORM -> "nav.clients";
            case PRODUITS_LIST, PRODUITS_FORM -> "nav.produits";
            case MATIERES_LIST, MATIERES_FORM -> "nav.matieres";
            case EMBALLAGES_LIST, EMBALLAGES_FORM -> "nav.emballages";
            case FOURNISSEURS_LIST, FOURNISSEURS_FORM -> "nav.fournisseurs";
            case TRAVAILLEURS_LIST, TRAVAILLEURS_FORM, PRESENCE -> "nav.travailleurs";
            case EMPLOYES_LIST, EMPLOYES_FORM -> "nav.employes";
            case INVENTAIRE -> "nav.inventaire";
            case RAPPORTS -> "nav.rapports";
            case NOTIFICATIONS -> "nav.notifications";
            case PARAMETRES -> "nav.parametres";
            case ADMIN -> "nav.admin";
            default -> null;
        };
    }

    public void reloadLoginView() {
        mainLayout = null;
        mainLayoutController = null;
        navigateTo(Route.LOGIN);
    }

    public void enableDrag(Node dragHandle) {
        var ref = new Object() { double x; double y; boolean dragging; };
        dragHandle.addEventFilter(MouseEvent.MOUSE_PRESSED, e -> {
            ref.x = e.getScreenX() - primaryStage.getX();
            ref.y = e.getScreenY() - primaryStage.getY();
            ref.dragging = false;
        });
        dragHandle.addEventFilter(MouseEvent.MOUSE_DRAGGED, e -> {
            double dx = Math.abs(e.getScreenX() - primaryStage.getX() - ref.x);
            double dy = Math.abs(e.getScreenY() - primaryStage.getY() - ref.y);
            if (dx > 3 || dy > 3) ref.dragging = true;
            if (ref.dragging) {
                primaryStage.setX(e.getScreenX() - ref.x);
                primaryStage.setY(e.getScreenY() - ref.y);
            }
        });
    }

    public void invalidateCache(Route route) { /* no-op: views are never cached */ }

    public void invalidateAll() { mainLayout = null; mainLayoutController = null; }

    public void setTitle(String title) {
        if (primaryStage != null) primaryStage.setTitle(title);
    }

    public void applyLocale() {
        if (primaryStage != null && primaryStage.getScene() != null) {
            var root = primaryStage.getScene().getRoot();
            root.setNodeOrientation(i18nService.isArabic()
                    ? javafx.geometry.NodeOrientation.RIGHT_TO_LEFT
                    : javafx.geometry.NodeOrientation.LEFT_TO_RIGHT);
        }
    }

    private void ensureMainLayout() {
        if (mainLayout != null) return;
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/shared/MainLayout.fxml"));
        loader.setResources(i18nService.getBundle());
        loader.setControllerFactory(applicationContext::getBean);
        try {
            mainLayout = loader.load();
            mainLayoutController = loader.getController();
        } catch (IOException e) {
            throw new RuntimeException("Failed to load MainLayout: " + e.getMessage(), e);
        }
    }
    private void setSceneRoot(Parent root) {
        Scene scene = primaryStage.getScene();
        if (scene == null) {
            scene = new Scene(root, 1280, 800);
            loadStylesheets(scene);
            primaryStage.setScene(scene);
        } else {
            scene.setRoot(root);
            if (scene.getStylesheets().isEmpty()) loadStylesheets(scene);
        }
    }

    private void loadStylesheets(Scene scene) {
        var ss = scene.getStylesheets();
        ss.clear();
        addStylesheet(ss, "/styles/main.css");
        if (themeProvider.isDark()) addStylesheet(ss, "/styles/dark-theme.css");
        if (i18nService.isArabic()) addStylesheet(ss, "/styles/rtl-overrides.css");
    }

    private void addStylesheet(javafx.collections.ObservableList<String> list, String path) {
        var url = getClass().getResource(path);
        if (url != null) list.add(url.toExternalForm());
    }

    private Parent loadView(Route route) {
        String fxmlPath = route.getFxmlPath();
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
        loader.setResources(i18nService.getBundle());
        loader.setControllerFactory(applicationContext::getBean);
        try {
            return loader.load();
        } catch (IOException e) {
            throw new RuntimeException("Failed to load FXML: " + fxmlPath + " — " + e.getMessage(), e);
        }
    }

    private void confirmExit() { Platform.exit(); }
}
