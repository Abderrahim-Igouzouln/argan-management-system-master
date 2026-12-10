package ma.argancoop.modules.travailleurs.data.models;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record PresenceDTO(
    UUID id,
    UUID travailleurId,
    LocalDate date,
    boolean present,
    BigDecimal tauxApplique,
    String notes
) {}
