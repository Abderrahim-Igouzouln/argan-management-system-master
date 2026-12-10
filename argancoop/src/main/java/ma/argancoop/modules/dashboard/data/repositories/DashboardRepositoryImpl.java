package ma.argancoop.modules.dashboard.data.repositories;

import ma.argancoop.modules.dashboard.data.datasources.DashboardLocalDataSource;
import ma.argancoop.modules.dashboard.data.mappers.StatsMapper;
import ma.argancoop.modules.dashboard.domain.entities.DashboardStats;
import ma.argancoop.modules.dashboard.domain.repositories.DashboardRepository;
import org.springframework.stereotype.Repository;

/**
 * Implementation of DashboardRepository.
 */
@Repository
public class DashboardRepositoryImpl implements DashboardRepository {

    private final DashboardLocalDataSource dataSource;
    private final StatsMapper statsMapper;

    public DashboardRepositoryImpl(DashboardLocalDataSource dataSource, StatsMapper statsMapper) {
        this.dataSource = dataSource;
        this.statsMapper = statsMapper;
    }

    @Override
    public DashboardStats getStats() {
        return statsMapper.toDomain(dataSource.fetchStats());
    }
}
