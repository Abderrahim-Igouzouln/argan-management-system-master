package ma.argancoop.modules.rapports.data.datasources;

import ma.argancoop.modules.rapports.domain.entities.Rapport;
import org.springframework.stereotype.Repository;

@Repository
public class ExportDataSource {

    public byte[] exporterPdf(Rapport rapport) {
        StringBuilder sb = new StringBuilder();
        sb.append("%PDF-1.4\n");
        sb.append("1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");
        sb.append("2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n");
        sb.append("3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792]\n");
        sb.append("/Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >>\nendobj\n");
        return sb.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
    }

    public byte[] exporterExcel(Rapport rapport) {
        StringBuilder sb = new StringBuilder();
        sb.append("Rapport: ").append(rapport.getTitre()).append("\n");
        sb.append("Type: ").append(rapport.getTypeRapport()).append("\n");
        sb.append("Généré le: ").append(rapport.getDateGeneration()).append("\n");
        return sb.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
    }
}
