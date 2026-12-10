package ma.argancoop.modules.rapports.presentation.viewmodels;

import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import ma.argancoop.modules.rapports.domain.entities.Rapport;
import ma.argancoop.modules.rapports.domain.entities.TypeRapport;
import ma.argancoop.modules.rapports.domain.usecases.ExporterExcelUseCase;
import ma.argancoop.modules.rapports.domain.usecases.ExporterPdfUseCase;
import ma.argancoop.modules.rapports.domain.usecases.GenererRapportStocksUseCase;
import ma.argancoop.modules.rapports.domain.usecases.GenererRapportVentesUseCase;

import java.time.LocalDate;

public class RapportViewModel {

    private final GenererRapportVentesUseCase genererRapportVentesUseCase;
    private final GenererRapportStocksUseCase genererRapportStocksUseCase;
    private final ExporterPdfUseCase exporterPdfUseCase;
    private final ExporterExcelUseCase exporterExcelUseCase;

    private final ObjectProperty<TypeRapport> reportType = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalDate> dateDebut = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalDate> dateFin = new SimpleObjectProperty<>();
    private final StringProperty total = new SimpleStringProperty();
    private final ObservableList<Rapport> entries = FXCollections.observableArrayList();

    public RapportViewModel(GenererRapportVentesUseCase genererRapportVentesUseCase,
                            GenererRapportStocksUseCase genererRapportStocksUseCase,
                            ExporterPdfUseCase exporterPdfUseCase,
                            ExporterExcelUseCase exporterExcelUseCase) {
        this.genererRapportVentesUseCase = genererRapportVentesUseCase;
        this.genererRapportStocksUseCase = genererRapportStocksUseCase;
        this.exporterPdfUseCase = exporterPdfUseCase;
        this.exporterExcelUseCase = exporterExcelUseCase;
    }

    public void generateReport() {
        Rapport rapport = switch (reportType.get()) {
            case VENTES -> genererRapportVentesUseCase.execute();
            case STOCKS -> genererRapportStocksUseCase.execute();
            default -> throw new IllegalStateException("Unsupported report type: " + reportType.get());
        };
        entries.setAll(rapport);
        total.set(String.valueOf(rapport.getNombreLignes()));
    }

    public byte[] exportPdf() {
        var rapport = entries.isEmpty() ? null : entries.get(0);
        return rapport != null ? exporterPdfUseCase.execute(rapport) : new byte[0];
    }

    public byte[] exportExcel() {
        var rapport = entries.isEmpty() ? null : entries.get(0);
        return rapport != null ? exporterExcelUseCase.execute(rapport) : new byte[0];
    }

    public ObjectProperty<TypeRapport> reportTypeProperty() { return reportType; }
    public ObjectProperty<LocalDate> dateDebutProperty() { return dateDebut; }
    public ObjectProperty<LocalDate> dateFinProperty() { return dateFin; }
    public StringProperty totalProperty() { return total; }
    public ObservableList<Rapport> entriesProperty() { return entries; }
}
