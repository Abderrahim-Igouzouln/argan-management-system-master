package ma.argancoop.modules.dashboard.data.models;

public record StatsDTO(
    long totalProducts,
    long totalOrders,
    long totalClients,
    long totalEmployees,
    double totalRevenue
) {}
