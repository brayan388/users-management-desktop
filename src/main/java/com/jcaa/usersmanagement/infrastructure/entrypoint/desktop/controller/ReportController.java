
package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller;

import com.jcaa.usersmanagement.application.port.in.ExportReportUseCase;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class ReportController {

  private final ExportReportUseCase exportReportUseCase;

  public void exportReport(
      final List<Map<String, Object>> rows,
      final String format,
      final Path destination) throws IOException {

    exportReportUseCase.export(rows, format, destination);
  }
}
