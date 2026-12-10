package ma.argancoop.core.excel;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ExcelExporterTest {

    @Test
    void exportToExcel_createsWorkbookWithCorrectSheetName() throws Exception {
        var out = new ByteArrayOutputStream();
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"1"});
        ExcelExporter.exportToExcel("TestSheet", new String[]{"A"}, rows, out);
        assertTrue(out.size() > 0);

        try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(out.toByteArray()))) {
            Sheet sheet = wb.getSheet("TestSheet");
            assertNotNull(sheet);
        }
    }

    @Test
    void exportToExcel_writesHeaderRow() throws Exception {
        var out = new ByteArrayOutputStream();
        ExcelExporter.exportToExcel("Test", new String[]{"Col1", "Col2"}, new ArrayList<>(), out);

        try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(out.toByteArray()))) {
            Row header = wb.getSheetAt(0).getRow(0);
            assertEquals("Col1", header.getCell(0).getStringCellValue());
            assertEquals("Col2", header.getCell(1).getStringCellValue());
        }
    }

    @Test
    void exportToExcel_writesDataRows() throws Exception {
        var out = new ByteArrayOutputStream();
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"a", "b"});
        rows.add(new String[]{"c", "d"});
        rows.add(new String[]{"e", "f"});
        ExcelExporter.exportToExcel("Test", new String[]{"X", "Y"}, rows, out);

        try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(out.toByteArray()))) {
            Sheet sheet = wb.getSheetAt(0);
            assertEquals("a", sheet.getRow(1).getCell(0).getStringCellValue());
            assertEquals("b", sheet.getRow(1).getCell(1).getStringCellValue());
            assertEquals("c", sheet.getRow(2).getCell(0).getStringCellValue());
            assertEquals("f", sheet.getRow(3).getCell(1).getStringCellValue());
        }
    }

    @Test
    void exportToExcel_handlesNullCellValueAsEmpty() throws Exception {
        var out = new ByteArrayOutputStream();
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{null});
        ExcelExporter.exportToExcel("Test", new String[]{"A"}, rows, out);

        try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(out.toByteArray()))) {
            Cell cell = wb.getSheetAt(0).getRow(1).getCell(0);
            assertEquals("", cell.getStringCellValue());
        }
    }

    @Test
    void exportToExcel_headerHasBoldStyle() throws Exception {
        var out = new ByteArrayOutputStream();
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"v"});
        ExcelExporter.exportToExcel("Test", new String[]{"H"}, rows, out);

        try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(out.toByteArray()))) {
            CellStyle style = wb.getSheetAt(0).getRow(0).getCell(0).getCellStyle();
            assertTrue(wb.getFontAt(style.getFontIndex()).getBold());
        }
    }

    @Test
    void exportToExcel_emptyRowList_createsOnlyHeader() throws Exception {
        var out = new ByteArrayOutputStream();
        ExcelExporter.exportToExcel("Test", new String[]{"A"}, new ArrayList<>(), out);

        try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(out.toByteArray()))) {
            assertEquals(1, wb.getSheetAt(0).getLastRowNum() + 1);
        }
    }

    @Test
    void exportToExcel_truncatesExtraColumnsBeyondHeaders() throws Exception {
        var out = new ByteArrayOutputStream();
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"1", "2", "3", "4"});
        ExcelExporter.exportToExcel("Test", new String[]{"A", "B"}, rows, out);

        try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(out.toByteArray()))) {
            Row row = wb.getSheetAt(0).getRow(1);
            assertEquals(2, row.getLastCellNum());
        }
    }
}
