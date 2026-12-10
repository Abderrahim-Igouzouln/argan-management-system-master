package ma.argancoop.shared.events;

import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
public class StockLowEvent extends AppEvent {
    private final UUID productId;
    private final String productName;
    private final BigDecimal currentStock;
    private final BigDecimal minimumStock;

    public StockLowEvent(UUID productId, String productName, BigDecimal currentStock, BigDecimal minimumStock) {
        this.productId = productId;
        this.productName = productName;
        this.currentStock = currentStock;
        this.minimumStock = minimumStock;
    }
}
