package ma.argancoop.modules.dashboard.domain.entities;

/**
 * Record representing a single data point for charts.
 */
public record ChartDataPoint(
    String label,
    double value
) {}
