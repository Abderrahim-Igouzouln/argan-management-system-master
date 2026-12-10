package ma.argancoop.modules.dashboard.domain.repositories;

import ma.argancoop.modules.dashboard.domain.entities.DashboardStats;

/**
 * Repository interface for accessing dashboard data.
 */
public interface DashboardRepository {
    DashboardStats getStats();
}
