
package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.application.port.out.export.ReportExporter;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 * Estrategia para exportar informes en formato Excel.
 */
public final class ExcelReportExporter implements ReportExporter {

  @Override
  public void export(
      final List<Map<String, Object>> rows,
      final Path destination) throws IOException {

    final Path parent = destination.toAbsolutePath().getParent();

    if (parent != null) {
      Files.createDirectories(parent);
    }

    try (Workbook workbook = new XSSFWorkbook()) {
      final Sheet sheet = workbook.createSheet("Informe");

      if (!rows.isEmpty()) {
        final Row headerRow = sheet.createRow(0);
        final List<String> columns = List.copyOf(rows.get(0).keySet());

        for (int columnIndex = 0;
            columnIndex < columns.size();
            columnIndex++) {

          final Cell cell = headerRow.createCell(columnIndex);
          cell.setCellValue(columns.get(columnIndex));
        }

        for (int rowIndex = 0; rowIndex < rows.size(); rowIndex++) {
          final Row excelRow = sheet.createRow(rowIndex + 1);
          final Map<String, Object> data = rows.get(rowIndex);

          for (int columnIndex = 0;
              columnIndex < columns.size();
              columnIndex++) {

            final Object value = data.get(columns.get(columnIndex));
            final Cell cell = excelRow.createCell(columnIndex);

            if (value == null) {
              cell.setBlank();
            } else if (value instanceof Number number) {
              cell.setCellValue(number.doubleValue());
            } else if (value instanceof Boolean booleanValue) {
              cell.setCellValue(booleanValue);
            } else {
              cell.setCellValue(value.toString());
            }
          }
        }

        for (int columnIndex = 0;
            columnIndex < columns.size();
            columnIndex++) {
          sheet.autoSizeColumn(columnIndex);
        }
      }

      try (OutputStream output = Files.newOutputStream(destination)) {
        workbook.write(output);
      }
    }
  }

  @Override
  public String format() {
    return "EXCEL";
  }
}
