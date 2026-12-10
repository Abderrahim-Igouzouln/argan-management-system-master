package ma.argancoop;

import javafx.application.Application;
import ma.argancoop.application.navigation.NavigationManager;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ArganCoopApplication {

    private static ConfigurableApplicationContext springContext;

    public static void main(String[] args) {
        springContext = SpringApplication.run(ArganCoopApplication.class, args);
        Application.launch(ArganCoopJavaFXApp.class, args);
    }

    public static ConfigurableApplicationContext getSpringContext() {
        return springContext;
    }
}
