
package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import com.jcaa.usersmanagement.application.service.ReportEmailNotificationService;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.GuarderiaQueryController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ReportController;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public final class ExportReportHandler implements OperationHandler {

  private static final DateTimeFormatter FILE_DATE_FORMAT =
      DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

  private final GuarderiaQueryController queryController;
  private final ReportController reportController;
  private final ReportEmailNotificationService reportEmailNotificationService;
  private final ConsoleIO console;

  public ExportReportHandler(
      final GuarderiaQueryController queryController,
      final ReportController reportController,
      final ReportEmailNotificationService reportEmailNotificationService,
      final ConsoleIO console) {

    this.queryController = queryController;
    this.reportController = reportController;
    this.reportEmailNotificationService = reportEmailNotificationService;
    this.console = console;
  }

  @Override
  public void handle() {
    console.println("\n  ===== EXPORT REPORT =====");
    console.println("  Select a query:");
    console.println("  [1] Payment responsibles");
    console.println("  [2] Children allergies");
    console.println("  [3] Menus, dishes and ingredients");
    console.println("  [4] Consumption history and costs");
    console.println("  [5] Consumption and expenses summary");

    final int queryChoice = console.readInt("\n  Query: ");

    final String queryId = getQueryId(queryChoice);

    if (queryId == null) {
      console.println("  Invalid query option.");
      return;
    }

    console.println("\n  Select export format:");
    console.println("  [1] JSON");
    console.println("  [2] EXCEL");
    console.println("  [3] PDF");

    final int formatChoice = console.readInt("\n  Format: ");

    final String format = getFormat(formatChoice);

    if (format == null) {
      console.println("  Invalid export format.");
      return;
    }

    final List<Map<String, Object>> rows =
        queryController.executeQuery(queryId);

    final String extension = switch (format) {
      case "JSON" -> "json";
      case "EXCEL" -> "xlsx";
      case "PDF" -> "pdf";
      default -> throw new IllegalArgumentException("Unsupported format");
    };

    final LocalDateTime generatedAt = LocalDateTime.now();

    final String timestamp =
        generatedAt.format(FILE_DATE_FORMAT);

    final Path destination = Path.of(
        "reportes",
        queryId.toLowerCase() + "_" + timestamp + "." + extension);

    try {
      // Primero se genera y guarda el archivo.
      reportController.exportReport(rows, format, destination);

      console.println("\n  Report exported successfully!");
      console.println("  Format: " + format);
      console.println("  Rows: " + rows.size());
      console.println("  File: " + destination.toAbsolutePath());

      // El correo se intenta enviar despues de exportar.
      final boolean emailSent =
          reportEmailNotificationService.notifyReport(
              queryId,
              format,
              rows.size(),
              generatedAt,
              destination.getFileName().toString());

      if (emailSent) {
        console.println("  Email notification sent successfully.");
      } else {
        console.println(
            "  Report saved, but email notification could not be sent.");
      }

    } catch (final IOException exception) {
      console.println(
          "  Could not export report: " + exception.getMessage());
    }
  }

  private String getQueryId(final int choice) {
    return switch (choice) {
      case 1 -> "RESPONSABLES";
      case 2 -> "ALERGIAS";
      case 3 -> "MENUS";
      case 4 -> "CONSUMOS";
      case 5 -> "RESUMEN";
      default -> null;
    };
  }

  private String getFormat(final int choice) {
    return switch (choice) {
      case 1 -> "JSON";
      case 2 -> "EXCEL";
      case 3 -> "PDF";
      default -> null;
    };
  }
}
