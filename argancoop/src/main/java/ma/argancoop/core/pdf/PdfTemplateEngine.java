package ma.argancoop.core.pdf;

import com.itextpdf.kernel.colors.Color;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import org.springframework.stereotype.Component;

import java.io.OutputStream;
import java.util.List;

@Component
public class PdfTemplateEngine {

    private static final Color PRIMARY_COLOR = new DeviceRgb(0, 70, 40);
    private static final Color SECONDARY_COLOR = new DeviceRgb(100, 100, 100);
    private static final Color HEADER_BG = new DeviceRgb(0, 70, 40);
    private static final Color HEADER_FG = new DeviceRgb(255, 255, 255);

    public void generateInvoice(
            String title,
            String cooperativeInfo,
            String clientInfo,
            String[] headers,
            List<String[]> rows,
            double totalHT,
            double tva,
            double totalTTC,
            OutputStream out) throws Exception {

        PdfWriter writer = new PdfWriter(out);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf);

        addHeader(document, title);
        addCooperativeInfo(document, cooperativeInfo);
        addClientInfo(document, clientInfo);
        addTable(document, headers, rows);
        addTotals(document, totalHT, tva, totalTTC);
        addFooter(document);

        document.close();
    }

    public void generateReport(
            String title,
            String period,
            String[] headers,
            List<String[]> rows,
            OutputStream out) throws Exception {

        PdfWriter writer = new PdfWriter(out);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf);

        addHeader(document, title);
        if (period != null) {
            document.add(new Paragraph(period)
                    .setFontColor(SECONDARY_COLOR)
                    .setFontSize(10)
                    .setMarginBottom(10));
        }
        addTable(document, headers, rows);
        addFooter(document);

        document.close();
    }

    public void generateSimpleDocument(
            String title,
            List<String> bodyLines,
            OutputStream out) throws Exception {

        PdfWriter writer = new PdfWriter(out);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf);

        addHeader(document, title);
        for (String line : bodyLines) {
            document.add(new Paragraph(line).setFontSize(11).setMarginBottom(4));
        }
        addFooter(document);

        document.close();
    }

    private void addHeader(Document document, String title) throws Exception {
        document.add(new Paragraph("ArganCoop")
                .setFontColor(PRIMARY_COLOR)
                .setFontSize(8)
                .setMarginBottom(2));
        document.add(new Paragraph(title)
                .setBold()
                .setFontSize(18)
                .setFontColor(PRIMARY_COLOR)
                .setMarginBottom(5));
    }

    private void addCooperativeInfo(Document document, String info) {
        if (info != null) {
            document.add(new Paragraph(info)
                    .setFontSize(9)
                    .setFontColor(SECONDARY_COLOR)
                    .setMarginBottom(4));
        }
    }

    private void addClientInfo(Document document, String info) {
        if (info != null) {
            document.add(new Paragraph("Client:")
                    .setBold().setFontSize(10).setMarginTop(5));
            document.add(new Paragraph(info)
                    .setFontSize(10)
                    .setMarginBottom(8));
        }
    }

    private void addTable(Document document, String[] headers, List<String[]> rows) {
        if (headers == null || rows == null || rows.isEmpty()) return;

        Table table = new Table(UnitValue.createPercentArray(headers.length))
                .useAllAvailableWidth()
                .setHorizontalAlignment(HorizontalAlignment.CENTER)
                .setMarginTop(10)
                .setMarginBottom(10);

        for (String header : headers) {
            table.addHeaderCell(new Cell()
                    .add(new Paragraph(header).setBold().setFontSize(9).setFontColor(HEADER_FG))
                    .setBackgroundColor(HEADER_BG)
                    .setPadding(5));
        }

        boolean alt = false;
        for (String[] row : rows) {
            alt = !alt;
            for (String cell : row) {
                table.addCell(new Cell()
                        .add(new Paragraph(cell != null ? cell : "").setFontSize(9))
                        .setBackgroundColor(alt ? new DeviceRgb(245, 245, 245) : null)
                        .setPadding(4));
            }
        }

        document.add(table);
    }

    private void addTotals(Document document, double totalHT, double tva, double totalTTC) {
        Table totalTable = new Table(UnitValue.createPercentArray(2))
                .useAllAvailableWidth()
                .setHorizontalAlignment(HorizontalAlignment.RIGHT)
                .setWidth(UnitValue.createPercentValue(40));

        addTotalRow(totalTable, "Total HT:", String.format("%.2f MAD", totalHT), false);
        addTotalRow(totalTable, "TVA:", String.format("%.2f MAD", tva), false);
        addTotalRow(totalTable, "Total TTC:", String.format("%.2f MAD", totalTTC), true);

        document.add(totalTable);
    }

    private void addTotalRow(Table table, String label, String value, boolean bold) {
        table.addCell(new Cell()
                .add(new Paragraph(label).setBold().setFontSize(10))
                .setBorder(Border.NO_BORDER)
                .setTextAlignment(TextAlignment.RIGHT)
                .setPadding(2));
        Paragraph valuePara = new Paragraph(value).setFontSize(10);
        if (bold) valuePara.setBold();
        table.addCell(new Cell()
                .add(valuePara)
                .setBorder(bold ? null : Border.NO_BORDER)
                .setTextAlignment(TextAlignment.RIGHT)
                .setPadding(2));
    }

    private void addFooter(Document document) {
        document.add(new Paragraph("Document généré par ArganCoop - Coopérative d'Argan")
                .setFontSize(8)
                .setFontColor(SECONDARY_COLOR)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginTop(20));
    }
}
