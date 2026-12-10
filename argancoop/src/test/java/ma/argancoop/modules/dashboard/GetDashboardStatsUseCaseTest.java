package ma.argancoop.modules.dashboard;

import ma.argancoop.modules.dashboard.domain.entities.DashboardStats;
import ma.argancoop.modules.dashboard.domain.repositories.DashboardRepository;
import ma.argancoop.modules.dashboard.domain.usecases.GetDashboardStatsUseCaseImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetDashboardStatsUseCaseTest {

    @Mock
    private DashboardRepository dashboardRepository;

    @InjectMocks
    private GetDashboardStatsUseCaseImpl useCase;

    @Test
    void execute_shouldReturnStatsFromRepository() {
        var expected = new DashboardStats(10, 25, 8, 5, 15200.50);
        when(dashboardRepository.getStats()).thenReturn(expected);

        var actual = useCase.execute();

        assertSame(expected, actual);
        verify(dashboardRepository).getStats();
    }

    @Test
    void execute_shouldReturnCorrectStatsValues() {
        var stats = new DashboardStats(5, 100, 50, 10, 99999.99);
        when(dashboardRepository.getStats()).thenReturn(stats);

        var result = useCase.execute();

        assertEquals(5, result.totalProducts());
        assertEquals(100, result.totalOrders());
        assertEquals(50, result.totalClients());
        assertEquals(10, result.totalEmployees());
        assertEquals(99999.99, result.totalRevenue(), 0.001);
    }

    @Test
    void execute_shouldReturnStatsWithZeroValues() {
        var zeroStats = new DashboardStats(0, 0, 0, 0, 0.0);
        when(dashboardRepository.getStats()).thenReturn(zeroStats);

        var result = useCase.execute();

        assertEquals(0, result.totalProducts());
        assertEquals(0, result.totalRevenue(), 0.001);
    }
}
