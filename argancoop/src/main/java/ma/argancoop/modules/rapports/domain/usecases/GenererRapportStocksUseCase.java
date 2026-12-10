package ma.argancoop.modules.rapports.domain.usecases;

import ma.argancoop.modules.rapports.domain.entities.Rapport;

/**
 * Use case interface for generating stock reports.
 */
public interface GenererRapportStocksUseCase {
    Rapport execute();
}
