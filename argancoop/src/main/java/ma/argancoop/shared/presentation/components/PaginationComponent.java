package ma.argancoop.shared.presentation.components;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.springframework.stereotype.Component;

@Component
public class PaginationComponent extends VBox {

    private final Button prevButton = new Button("\u00AB Pr\u00E9c\u00E9dent");
    private final Button nextButton = new Button("Suivant \u00BB");
    private final Label pageLabel = new Label("Page 1 / 1");
    private final HBox pageButtons = new HBox(5);

    private int currentPage = 1;
    private int totalPages = 1;
    private Runnable onPageChange;

    public PaginationComponent() {
        getStyleClass().add("pagination");
        setAlignment(Pos.CENTER);
        setSpacing(8);

        HBox controls = new HBox(10);
        controls.setAlignment(Pos.CENTER);
        prevButton.getStyleClass().add("pagination-btn");
        nextButton.getStyleClass().add("pagination-btn");
        pageLabel.getStyleClass().add("pagination-label");
        pageButtons.setAlignment(Pos.CENTER);

        controls.getChildren().addAll(prevButton, pageButtons, nextButton);
        getChildren().addAll(controls, pageLabel);

        prevButton.setOnAction(e -> {
            if (currentPage > 1) {
                currentPage--;
                update();
                if (onPageChange != null) onPageChange.run();
            }
        });
        nextButton.setOnAction(e -> {
            if (currentPage < totalPages) {
                currentPage++;
                update();
                if (onPageChange != null) onPageChange.run();
            }
        });
    }

    public void configure(int totalPages, Runnable onPageChange) {
        this.totalPages = totalPages;
        this.onPageChange = onPageChange;
        update();
    }

    public int getCurrentPage() {
        return currentPage;
    }

    private void update() {
        pageLabel.setText("Page " + currentPage + " / " + totalPages);
        prevButton.setDisable(currentPage <= 1);
        nextButton.setDisable(currentPage >= totalPages);
        pageButtons.getChildren().clear();
        for (int i = 1; i <= totalPages; i++) {
            Button btn = new Button(String.valueOf(i));
            btn.getStyleClass().add("page-num-btn");
            if (i == currentPage) btn.getStyleClass().add("active");
            int page = i;
            btn.setOnAction(e -> {
                currentPage = page;
                update();
                if (onPageChange != null) onPageChange.run();
            });
            pageButtons.getChildren().add(btn);
        }
    }
}
