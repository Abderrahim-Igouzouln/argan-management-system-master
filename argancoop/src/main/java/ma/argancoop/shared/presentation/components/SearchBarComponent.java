package ma.argancoop.shared.presentation.components;

import javafx.geometry.Pos;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import org.springframework.stereotype.Component;

@Component
public class SearchBarComponent extends VBox {

    private final TextField searchField = new TextField();
    private final Text iconText = new Text("\uD83D\uDD0D");

    public SearchBarComponent() {
        getStyleClass().add("search-bar");
        setSpacing(5);

        HBox container = new HBox(8);
        container.setAlignment(Pos.CENTER_LEFT);
        iconText.getStyleClass().add("search-icon");
        searchField.getStyleClass().add("search-field");
        searchField.setPromptText("Rechercher...");
        searchField.setPrefWidth(300);

        container.getChildren().addAll(iconText, searchField);
        getChildren().add(container);
    }

    public TextField getSearchField() {
        return searchField;
    }

    public String getText() {
        return searchField.getText();
    }

    public void setOnSearch(Runnable onSearch) {
        searchField.setOnAction(e -> onSearch.run());
    }
}
