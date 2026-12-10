package ma.argancoop.modules.rapports.domain.usecases;

import lombok.RequiredArgsConstructor;
import ma.argancoop.modules.rapports.data.datasources.ExportDataSource;
import ma.argancoop.modules.rapports.domain.entities.Rapport;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ExporterPdfUseCaseImpl implements ExporterPdfUseCase {

    private final ExportDataSource exportDataSource;

    @Override
    public byte[] execute(Rapport rapport) {
        return exportDataSource.exporterPdf(rapport);
    }
}
