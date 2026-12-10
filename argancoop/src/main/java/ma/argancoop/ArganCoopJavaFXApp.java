package ma.argancoop;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;
import ma.argancoop.application.navigation.NavigationManager;
import ma.argancoop.application.navigation.Route;
import ma.argancoop.application.providers.ThemeProvider;
import ma.argancoop.core.i18n.I18nService;
import org.springframework.context.ConfigurableApplicationContext;

public class ArganCoopJavaFXApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        ConfigurableApplicationContext ctx = ArganCoopApplication.getSpringContext();

        NavigationManager navManager  = ctx.getBean(NavigationManager.class);
        I18nService       i18nService = ctx.getBean(I18nService.class);
        ThemeProvider     theme       = ctx.getBean(ThemeProvider.class);

        navManager.initPrimaryStage(primaryStage);

        primaryStage.setTitle(i18nService.get("app.title"));
        primaryStage.setMinWidth(1100);
        primaryStage.setMinHeight(768);
        primaryStage.setWidth(1280);
        primaryStage.setHeight(820);
        primaryStage.centerOnScreen();

        navManager.navigateTo(Route.LOGIN);
        primaryStage.show();
    }

    @Override
    public void stop() {
        Platform.exit();
        System.exit(0);
    }
}
