package ma.argancoop.shared.presentation.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import lombok.RequiredArgsConstructor;
import ma.argancoop.application.navigation.NavigationManager;
import ma.argancoop.application.navigation.Route;
import ma.argancoop.application.session.UserSession;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NavBarComponent extends VBox {

    private final NavigationManager navigationManager;
    private final UserSession userSession;

    public void init() {
        getStyleClass().add("navbar");
        setPadding(new Insets(10, 20, 10, 20));
        HBox container = new HBox();
        container.setAlignment(Pos.CENTER_LEFT);
        container.setSpacing(15);

        Text logo = new Text("Argan\u00B7Coop");
        logo.getStyleClass().add("navbar-logo");

        Region spacer = new Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

        Label userLabel = new Label(userSession.getUsername());
        userLabel.getStyleClass().add("navbar-user");

        Button notificationsBtn = new Button("\uD83D\uDD14");
        notificationsBtn.getStyleClass().add("navbar-btn");
        notificationsBtn.setOnAction(e -> navigationManager.navigateTo(Route.NOTIFICATIONS));

        container.getChildren().addAll(logo, spacer, userLabel, notificationsBtn);
        getChildren().add(container);
    }
}
