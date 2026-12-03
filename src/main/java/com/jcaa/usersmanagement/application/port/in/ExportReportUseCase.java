
package com.jcaa.usersmanagement.application.port.in;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Caso de uso para exportar los resultados de una consulta.
 */
public interface ExportReportUseCase {

  void export(
      List<Map<String, Object>> rows,
      String format,
      Path destination) throws IOException;
}
