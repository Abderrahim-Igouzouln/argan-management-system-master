package ma.argancoop.modules.rapports.domain.usecases;

import ma.argancoop.modules.rapports.domain.entities.Rapport;

public interface ExporterExcelUseCase {
    byte[] execute(Rapport rapport);
}
