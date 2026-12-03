
package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.jcaa.usersmanagement.application.port.out.export.ReportExporter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Estrategia para exportar informes en formato JSON.
 */
public final class JsonReportExporter implements ReportExporter {

  private final ObjectMapper objectMapper;

  public JsonReportExporter() {
    this.objectMapper = new ObjectMapper()
        .enable(SerializationFeature.INDENT_OUTPUT);
  }

  @Override
  public void export(
      final List<Map<String, Object>> rows,
      final Path destination) throws IOException {

    final Path parent = destination.toAbsolutePath().getParent();

    if (parent != null) {
      Files.createDirectories(parent);
    }

    objectMapper.writeValue(destination.toFile(), rows);
  }

  @Override
  public String format() {
    return "JSON";
  }
}
