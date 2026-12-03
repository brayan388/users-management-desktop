
package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.application.port.out.export.ReportExporter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

/**
 * Estrategia para exportar informes en formato PDF.
 */
public final class PdfReportExporter implements ReportExporter {

  @Override
  public void export(
      final List<Map<String, Object>> rows,
      final Path destination) throws IOException {

    final Path parent = destination.toAbsolutePath().getParent();

    if (parent != null) {
      Files.createDirectories(parent);
    }

    try (PDDocument document = new PDDocument()) {
      PDPage page = new PDPage(PDRectangle.A4);
      document.addPage(page);

      float y = 780;
      final float margin = 40;
      final float lineHeight = 16;

      PDPageContentStream content =
          new PDPageContentStream(document, page);

      try {
        content.beginText();
        content.setFont(PDType1Font.HELVETICA_BOLD, 14);
        content.newLineAtOffset(margin, y);
        content.showText("INFORME DE GUARDERIA");
        content.endText();

        y -= 35;

        if (!rows.isEmpty()) {
          final String[] columns =
              rows.get(0).keySet().toArray(new String[0]);

          y = writeLine(content, columns, y, true, margin);

          for (final Map<String, Object> row : rows) {
            final String[] values = new String[columns.length];

            for (int i = 0; i < columns.length; i++) {
              final Object value = row.get(columns[i]);
              values[i] = value == null ? "" : value.toString();
            }

            if (y < 50) {
              content.close();
              page = new PDPage(PDRectangle.A4);
              document.addPage(page);
              content = new PDPageContentStream(document, page);
              y = 780;
            }

            y = writeLine(content, values, y, false, margin);
          }
        } else {
          content.beginText();
          content.setFont(PDType1Font.HELVETICA, 11);
          content.newLineAtOffset(margin, y);
          content.showText("La consulta no devolvio resultados.");
          content.endText();
        }
      } finally {
        content.close();
      }

      document.save(destination.toFile());
    }
  }

  private float writeLine(
      final PDPageContentStream content,
      final String[] values,
      final float y,
      final boolean bold,
      final float margin) throws IOException {

    final StringBuilder line = new StringBuilder();

    for (final String value : values) {
      if (line.length() > 0) {
        line.append(" | ");
      }
      line.append(value);
    }

    content.beginText();
    content.setFont(
        bold ? PDType1Font.HELVETICA_BOLD : PDType1Font.HELVETICA,
        8);
    content.newLineAtOffset(margin, y);
    content.showText(toPdfText(line.toString()));
    content.endText();

    return y - 16;
  }

  private String toPdfText(final String value) {
    return value
        .replace("á", "a")
        .replace("é", "e")
        .replace("í", "i")
        .replace("ó", "o")
        .replace("ú", "u")
        .replace("Á", "A")
        .replace("É", "E")
        .replace("Í", "I")
        .replace("Ó", "O")
        .replace("Ú", "U")
        .replace("ñ", "n")
        .replace("Ñ", "N")
        .replace("¿", "?")
        .replace("¡", "!");
  }

  @Override
  public String format() {
    return "PDF";
  }
}
