package ma.argancoop.core.di;

import javafx.fxml.FXMLLoader;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import java.util.ResourceBundle;

@Component
@RequiredArgsConstructor
public class SpringFXMLLoader {

    private final ApplicationContext applicationContext;

    public FXMLLoader createLoader(String fxmlPath) {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
        loader.setControllerFactory(applicationContext::getBean);
        return loader;
    }

    public FXMLLoader createLoader(String fxmlPath, ResourceBundle bundle) {
        FXMLLoader loader = createLoader(fxmlPath);
        loader.setResources(bundle);
        return loader;
    }
}
