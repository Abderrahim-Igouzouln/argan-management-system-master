package ma.argancoop.modules.parametres.presentation.viewmodels;

import javafx.beans.property.*;
import ma.argancoop.modules.parametres.domain.entities.AppSettings;
import ma.argancoop.modules.parametres.domain.usecases.GetSettingsUseCase;
import ma.argancoop.modules.parametres.domain.usecases.UpdateSettingsUseCase;

public class SettingsViewModel {

    private final GetSettingsUseCase getSettingsUseCase;
    private final UpdateSettingsUseCase updateSettingsUseCase;

    private final StringProperty cooperativeName = new SimpleStringProperty();
    private final StringProperty address = new SimpleStringProperty();
    private final StringProperty phone = new SimpleStringProperty();
    private final StringProperty email = new SimpleStringProperty();
    private final StringProperty theme = new SimpleStringProperty();
    private final StringProperty language = new SimpleStringProperty();
    private final StringProperty currency = new SimpleStringProperty();
    private final BooleanProperty notificationsEnabled = new SimpleBooleanProperty();

    public SettingsViewModel(GetSettingsUseCase getSettingsUseCase, UpdateSettingsUseCase updateSettingsUseCase) {
        this.getSettingsUseCase = getSettingsUseCase;
        this.updateSettingsUseCase = updateSettingsUseCase;
    }

    public void load() {
        var settings = getSettingsUseCase.execute();
        if (settings != null) {
            propertyMappingsFrom(settings);
        }
    }

    private void propertyMappingsFrom(AppSettings settings) {
    }

    public void save() {
        var settings = mapToSettings();
        updateSettingsUseCase.execute(settings);
    }

    private AppSettings mapToSettings() {
        return new AppSettings();
    }

    public void reset() {
        load();
    }

    public StringProperty cooperativeNameProperty() { return cooperativeName; }
    public StringProperty addressProperty() { return address; }
    public StringProperty phoneProperty() { return phone; }
    public StringProperty emailProperty() { return email; }
    public StringProperty themeProperty() { return theme; }
    public StringProperty languageProperty() { return language; }
    public StringProperty currencyProperty() { return currency; }
    public BooleanProperty notificationsEnabledProperty() { return notificationsEnabled; }
}
