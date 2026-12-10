package ma.argancoop.modules.dashboard.domain.usecases;

import ma.argancoop.modules.dashboard.domain.entities.DashboardStats;
import ma.argancoop.modules.dashboard.domain.repositories.DashboardRepository;
import org.springframework.stereotype.Service;

/**
 * Implementation of GetDashboardStatsUseCase.
 */
@Service
public class GetDashboardStatsUseCaseImpl implements GetDashboardStatsUseCase {

    private final DashboardRepository dashboardRepository;

    public GetDashboardStatsUseCaseImpl(DashboardRepository dashboardRepository) {
        this.dashboardRepository = dashboardRepository;
    }

    @Override
    public DashboardStats execute() {
        return dashboardRepository.getStats();
    }
}
