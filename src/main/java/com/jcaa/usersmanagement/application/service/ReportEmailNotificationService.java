
package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.out.EmailSenderPort;
import com.jcaa.usersmanagement.domain.exception.EmailSenderException;
import com.jcaa.usersmanagement.domain.model.EmailDestinationModel;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import lombok.RequiredArgsConstructor;
import lombok.extern.java.Log;

@Log
@RequiredArgsConstructor
public final class ReportEmailNotificationService {

  private static final DateTimeFormatter DATE_FORMAT =
      DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

  private final EmailSenderPort emailSenderPort;
  private final String recipientEmail;
  private final String recipientName;

  public boolean notifyReport(
      final String queryName,
      final String format,
      final int rowCount,
      final LocalDateTime generatedAt,
      final String fileName) {

    final String subject = "Informe de guarderia - " + queryName;

    final String body =
        "<html><body>"
            + "<h2>Informe de guarderia generado</h2>"
            + "<p>La exportacion del informe se realizo correctamente.</p>"
            + "<ul>"
            + "<li><b>Consulta:</b> " + queryName + "</li>"
            + "<li><b>Fecha:</b> " + generatedAt.format(DATE_FORMAT) + "</li>"
            + "<li><b>Formato:</b> " + format + "</li>"
            + "<li><b>Filas exportadas:</b> " + rowCount + "</li>"
            + "<li><b>Archivo:</b> " + fileName + "</li>"
            + "</ul>"
            + "<p>El archivo permanece guardado en la carpeta reportes.</p>"
            + "</body></html>";

    final EmailDestinationModel destination =
        new EmailDestinationModel(
            recipientEmail,
            recipientName,
            subject,
            body);

    try {
      emailSenderPort.send(destination);
      log.info("Report notification email sent successfully.");
      return true;

    } catch (final EmailSenderException exception) {
      log.warning(
          "Report was exported, but email notification failed: "
              + exception.getMessage());
      return false;
    }
  }
}
