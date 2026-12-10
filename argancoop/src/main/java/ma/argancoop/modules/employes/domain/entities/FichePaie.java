package ma.argancoop.modules.employes.domain.entities;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class FichePaie {
    private final UUID id;
    private UUID employeId;
    private int mois;
    private int annee;
    private BigDecimal salaireBase;
    private BigDecimal primes;
    private BigDecimal deductions;
    private BigDecimal salaireNet;
    private LocalDateTime dateGeneration;
    private boolean pdfGenerer;

    public BigDecimal getSalaireNet() {
        if (salaireNet != null) return salaireNet;
        BigDecimal base = salaireBase != null ? salaireBase : BigDecimal.ZERO;
        BigDecimal p = primes != null ? primes : BigDecimal.ZERO;
        BigDecimal d = deductions != null ? deductions : BigDecimal.ZERO;
        return base.add(p).subtract(d);
    }
}
