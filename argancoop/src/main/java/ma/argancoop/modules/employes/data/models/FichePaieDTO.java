package ma.argancoop.modules.employes.data.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record FichePaieDTO(
    UUID id,
    UUID employeId,
    int mois,
    int annee,
    BigDecimal salaireBase,
    BigDecimal primes,
    BigDecimal deductions,
    BigDecimal salaireNet,
    LocalDateTime dateGeneration,
    boolean pdfGenerer
) {}
