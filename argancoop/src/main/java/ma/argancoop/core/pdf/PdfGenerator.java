package ma.argancoop.core.pdf;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import java.io.OutputStream;
import java.util.List;

public final class PdfGenerator {
    private PdfGenerator() {}

    public static void generateSimplePdf(String title, String[] headers, List<String[]> rows, OutputStream out) throws Exception {
        PdfWriter writer = new PdfWriter(out);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf);
        document.add(new Paragraph(title).setBold().setFontSize(18));
        document.add(new Paragraph("Généré par ArganCoop").setFontSize(10));
        document.add(new Paragraph(" "));
        if (headers != null && rows != null && !rows.isEmpty()) {
            Table table = new Table(headers.length);
            for (String h : headers) table.addCell(h);
            for (String[] row : rows) {
                for (String cell : row) table.addCell(cell != null ? cell : "");
            }
            document.add(table);
        }
        document.close();
    }

    public static void generateInvoicePdf(String title, String clientInfo, String[] headers, List<String[]> rows, double totalTTC, OutputStream out) throws Exception {
        PdfWriter writer = new PdfWriter(out);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf);
        document.add(new Paragraph(title).setBold().setFontSize(18));
        document.add(new Paragraph("ArganCoop - Coopérative").setFontSize(12));
        document.add(new Paragraph(clientInfo));
        document.add(new Paragraph(" "));
        Table table = new Table(headers.length);
        for (String h : headers) table.addCell(h);
        for (String[] row : rows) {
            for (String cell : row) table.addCell(cell != null ? cell : "");
        }
        document.add(table);
        document.add(new Paragraph(" "));
        document.add(new Paragraph("Total TTC: " + String.format("%.2f", totalTTC) + " MAD").setBold().setFontSize(14));
        document.close();
    }
}
