package ma.argancoop.modules.dashboard.domain.entities;

/**
 * Record representing aggregated dashboard statistics.
 */
public record DashboardStats(
    long totalProducts,
    long totalOrders,
    long totalClients,
    long totalEmployees,
    double totalRevenue
) {}
