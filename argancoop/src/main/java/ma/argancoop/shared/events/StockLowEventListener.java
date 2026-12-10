package ma.argancoop.shared.events;

import com.google.common.eventbus.Subscribe;
import jakarta.annotation.PostConstruct;
import ma.argancoop.modules.notifications.data.entities.NotificationJpaEntity;
import ma.argancoop.modules.notifications.data.repositories.NotificationJpaRepository;
import org.springframework.stereotype.Component;

@Component
public class StockLowEventListener {

    private final AppEventBus eventBus;
    private final NotificationJpaRepository notificationRepository;

    public StockLowEventListener(AppEventBus eventBus, NotificationJpaRepository notificationRepository) {
        this.eventBus = eventBus;
        this.notificationRepository = notificationRepository;
    }

    @PostConstruct
    public void register() {
        eventBus.subscribe(this);
    }

    @Subscribe
    public void onStockLow(StockLowEvent event) {
        NotificationJpaEntity notification = NotificationJpaEntity.builder()
                .type("STOCK_LOW")
                .titre("Stock insuffisant : " + event.getProductName())
                .message("Stock actuel : " + event.getCurrentStock().intValue()
                        + " — Minimum : " + event.getMinimumStock().intValue())
                .destinataireId(null)
                .lue(false)
                .lien("/produits")
                .build();
        notificationRepository.save(notification);
    }
}
