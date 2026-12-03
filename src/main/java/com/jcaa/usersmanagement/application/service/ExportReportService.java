
package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.ExportReportUseCase;
import com.jcaa.usersmanagement.application.port.out.export.ReportExporter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Servicio que selecciona la estrategia de exportacion correspondiente.
 */
public final class ExportReportService implements ExportReportUseCase {

  private final Map<String, ReportExporter> exporters;

  public ExportReportService(final List<ReportExporter> exporters) {
    this.exporters = exporters.stream()
        .collect(Collectors.toUnmodifiableMap(
            exporter -> exporter.format().toUpperCase(),
            Function.identity()));
  }

  @Override
  public void export(
      final List<Map<String, Object>> rows,
      final String format,
      final Path destination) throws IOException {

    if (format == null || format.isBlank()) {
      throw new IllegalArgumentException(
          "The export format cannot be empty.");
    }

    final String normalizedFormat = format.trim().toUpperCase();
    final ReportExporter exporter = exporters.get(normalizedFormat);

    if (exporter == null) {
      throw new IllegalArgumentException(
          "Unsupported export format: " + format
              + ". Available formats: " + availableFormats());
    }

    exporter.export(rows, destination);
  }

  public Set<String> availableFormats() {
    return exporters.keySet();
  }
}
