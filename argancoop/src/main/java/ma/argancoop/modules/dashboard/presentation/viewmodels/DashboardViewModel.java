package ma.argancoop.modules.dashboard.presentation.viewmodels;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import ma.argancoop.modules.dashboard.domain.usecases.GetDashboardStatsUseCase;

/**
 * ViewModel for the dashboard screen.
 */
public class DashboardViewModel {

    private final GetDashboardStatsUseCase getDashboardStatsUseCase;

    private final StringProperty totalProducts = new SimpleStringProperty();
    private final StringProperty totalOrders = new SimpleStringProperty();
    private final StringProperty totalRevenue = new SimpleStringProperty();

    public DashboardViewModel(GetDashboardStatsUseCase getDashboardStatsUseCase) {
        this.getDashboardStatsUseCase = getDashboardStatsUseCase;
    }

    public void loadStats() {
        var stats = getDashboardStatsUseCase.execute();
        totalProducts.set(String.valueOf(stats.totalProducts()));
        totalOrders.set(String.valueOf(stats.totalOrders()));
        totalRevenue.set(String.valueOf(stats.totalRevenue()));
    }

    public StringProperty totalProductsProperty() { return totalProducts; }
    public StringProperty totalOrdersProperty() { return totalOrders; }
    public StringProperty totalRevenueProperty() { return totalRevenue; }
}
