package ma.argancoop.modules.travailleurs.domain.entities;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class Presence {
    private final UUID id;
    private UUID travailleurId;
    private LocalDate date;
    private boolean present;
    private BigDecimal tauxApplique;
    private String notes;
    private LocalDateTime createdAt;
}
