package ma.argancoop.modules.travailleurs.domain.usecases;

import java.util.UUID;

public interface CalculerSalaireUseCase {
    Double execute(UUID travailleurId);
}
