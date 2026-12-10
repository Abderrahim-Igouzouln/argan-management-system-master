package ma.argancoop.modules.dashboard.domain.usecases;

import ma.argancoop.modules.dashboard.domain.entities.DashboardStats;

/**
 * Use case interface for retrieving dashboard statistics.
 */
public interface GetDashboardStatsUseCase {
    DashboardStats execute();
}
