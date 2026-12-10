package ma.argancoop.core.i18n;

import javafx.geometry.NodeOrientation;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.TableColumnBase;
import javafx.scene.text.TextAlignment;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.springframework.stereotype.Component;

@Component
public class RtlHelper {

    public void applyRtl(Node node, boolean isRtl) {
        node.setNodeOrientation(isRtl ? NodeOrientation.RIGHT_TO_LEFT : NodeOrientation.LEFT_TO_RIGHT);
    }

    public void applyRtlRecursive(Region root, boolean isRtl) {
        root.setNodeOrientation(isRtl ? NodeOrientation.RIGHT_TO_LEFT : NodeOrientation.LEFT_TO_RIGHT);
        for (Node child : root.getChildrenUnmodifiable()) {
            child.setNodeOrientation(isRtl ? NodeOrientation.RIGHT_TO_LEFT : NodeOrientation.LEFT_TO_RIGHT);
            if (child instanceof Region region) {
                applyRtlRecursive(region, isRtl);
            }
        }
    }

    public double handleDirectionalAlignment(boolean isRtl, double value) {
        return isRtl ? -value : value;
    }

    public TextAlignment toTextAlignment(boolean isRtl) {
        return isRtl ? TextAlignment.RIGHT : TextAlignment.LEFT;
    }

    public javafx.geometry.Pos toAlignment(boolean isRtl) {
        return isRtl ? javafx.geometry.Pos.CENTER_RIGHT : javafx.geometry.Pos.CENTER_LEFT;
    }

    public javafx.geometry.Pos toTopAlignment(boolean isRtl) {
        return isRtl ? javafx.geometry.Pos.TOP_RIGHT : javafx.geometry.Pos.TOP_LEFT;
    }

    public void configureTextField(TextField field, boolean isRtl) {
        field.setNodeOrientation(isRtl ? NodeOrientation.RIGHT_TO_LEFT : NodeOrientation.LEFT_TO_RIGHT);
        field.setAlignment(isRtl ? javafx.geometry.Pos.CENTER_RIGHT : javafx.geometry.Pos.CENTER_LEFT);
    }

    public void configureTableColumn(TableColumnBase<?, ?> column, boolean isRtl) {
        column.setSortable(true);
        if (isRtl) {
            column.setStyle("-fx-node-orientation: right-to-left;");
        }
    }

    public void swapHBoxChildren(HBox hbox, boolean isRtl) {
        if (isRtl && hbox.getChildren().size() > 1) {
            javafx.collections.ObservableList<Node> children = hbox.getChildren();
            for (int i = 0; i < children.size() / 2; i++) {
                Node temp = children.get(i);
                int opposite = children.size() - 1 - i;
                children.set(i, children.get(opposite));
                children.set(opposite, temp);
            }
        }
    }
}
