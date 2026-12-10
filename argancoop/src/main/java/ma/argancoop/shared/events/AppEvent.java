package ma.argancoop.shared.events;

import java.time.LocalDateTime;

public abstract class AppEvent {
    private final LocalDateTime timestamp = LocalDateTime.now();
    public LocalDateTime getTimestamp() { return timestamp; }
}
