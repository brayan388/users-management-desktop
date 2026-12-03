
package com.jcaa.usersmanagement.application.port.out.export;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Contrato comun para exportar informes en diferentes formatos.
 * Cada implementacion representa una estrategia de exportacion.
 */
public interface ReportExporter {

  /**
   * Exporta las filas de una consulta a un archivo.
   *
   * @param rows resultados de la consulta
   * @param destination ruta del archivo de salida
   * @throws IOException si ocurre un error al crear el archivo
   */
  void export(List<Map<String, Object>> rows, Path destination)
      throws IOException;

  /**
   * Indica el formato que implementa esta estrategia.
   *
   * @return nombre del formato
   */
  String format();
}
