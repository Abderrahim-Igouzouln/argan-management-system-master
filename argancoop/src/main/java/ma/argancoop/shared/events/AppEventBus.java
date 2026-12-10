package ma.argancoop.shared.events;

import com.google.common.eventbus.EventBus;
import org.springframework.stereotype.Component;

@Component
public class AppEventBus {

    private final EventBus eventBus = new EventBus("argancoop-bus");

    public void publish(Object event) {
        eventBus.post(event);
    }

    public void subscribe(Object listener) {
        eventBus.register(listener);
    }

    public void unsubscribe(Object listener) {
        eventBus.unregister(listener);
    }
}
