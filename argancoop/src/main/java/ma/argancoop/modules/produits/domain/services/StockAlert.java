package ma.argancoop.modules.produits.domain.services;

public class StockAlert {

    private StockAlert() {}

    public record AdjustmentResult(boolean valid, String errorMessage, boolean belowMinimum, int newStock) {}

    public static AdjustmentResult checkAdjustment(int currentStock, int minimumStock, int adjustment) {
        int newStock = currentStock + adjustment;

        if (newStock < 0) {
            return new AdjustmentResult(false, "Le stock ne peut pas être négatif", false, newStock);
        }

        if (adjustment < 0 && newStock < minimumStock) {
            return new AdjustmentResult(true, null, true, newStock);
        }

        return new AdjustmentResult(true, null, false, newStock);
    }
}
