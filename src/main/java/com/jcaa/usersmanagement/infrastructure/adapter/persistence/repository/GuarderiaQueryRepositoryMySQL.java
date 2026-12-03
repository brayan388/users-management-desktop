
package com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository;

import com.jcaa.usersmanagement.application.port.out.GuarderiaQueryPort;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.exception.PersistenceException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class GuarderiaQueryRepositoryMySQL implements GuarderiaQueryPort {

  private final Connection connection;

  public GuarderiaQueryRepositoryMySQL(final Connection connection) {
    this.connection = connection;
  }

  @Override
  public List<Map<String, Object>> executeQuery(final String queryId) {
    return executeQuery(queryId, null, null);
  }

  @Override
  public List<Map<String, Object>> executeQuery(
      final String queryId,
      final Integer numeroMatricula,
      final LocalDate fechaMenu) {

    final String sql = getSql(queryId);

    try (PreparedStatement statement = connection.prepareStatement(sql)) {

      bindFilters(statement, queryId, numeroMatricula, fechaMenu);

      try (ResultSet resultSet = statement.executeQuery()) {
        return mapResults(resultSet);
      }

    } catch (final SQLException exception) {
      throw PersistenceException.becauseGuarderiaQueryFailed(queryId, exception);
    }
  }

  private void bindFilters(
      final PreparedStatement statement,
      final String queryId,
      final Integer numeroMatricula,
      final LocalDate fechaMenu) throws SQLException {

    if ("MENUS".equals(queryId)) {
      if (fechaMenu == null) {
        statement.setNull(1, Types.DATE);
        statement.setNull(2, Types.DATE);
      } else {
        final java.sql.Date fecha = java.sql.Date.valueOf(fechaMenu);
        statement.setDate(1, fecha);
        statement.setDate(2, fecha);
      }
      return;
    }

    if (numeroMatricula == null) {
      statement.setNull(1, Types.INTEGER);
      statement.setNull(2, Types.INTEGER);
    } else {
      statement.setInt(1, numeroMatricula);
      statement.setInt(2, numeroMatricula);
    }
  }

  private String getSql(final String queryId) {
    return switch (queryId) {
      case "RESPONSABLES" -> """
          SELECT
              n.numero_matricula,
              CONCAT(n.nombre, ' ', n.apellido) AS nombre_nino,
              CONCAT(r.nombre, ' ', r.apellido) AS responsable_pago,
              r.dni,
              r.telefono,
              nr.autorizado_recoger
          FROM nino n
          LEFT JOIN nino_responsable nr ON n.id_nino = nr.id_nino
          LEFT JOIN responsable_pago r ON nr.id_responsable = r.id_responsable
          WHERE (nr.responsable_pago = TRUE OR nr.responsable_pago IS NULL)
            AND (? IS NULL OR n.numero_matricula = ?)
          ORDER BY n.numero_matricula
          """;

      case "ALERGIAS" -> """
          SELECT
              n.numero_matricula,
              CONCAT(n.nombre, ' ', n.apellido) AS nombre_nino,
              a.nombre AS alergia,
              a.descripcion AS descripcion_alergia
          FROM nino n
          INNER JOIN nino_alergia na ON n.id_nino = na.id_nino
          INNER JOIN alergia a ON na.id_alergia = a.id_alergia
          WHERE (? IS NULL OR n.numero_matricula = ?)
          ORDER BY n.numero_matricula
          """;

      case "MENUS" -> """
          SELECT
              m.id_menu,
              m.fecha,
              m.descripcion AS menu,
              p.nombre AS plato,
              p.precio,
              GROUP_CONCAT(i.nombre ORDER BY i.nombre SEPARATOR ', ') AS ingredientes
          FROM menu m
          INNER JOIN menu_plato mp ON m.id_menu = mp.id_menu
          INNER JOIN plato p ON mp.id_plato = p.id_plato
          LEFT JOIN plato_ingrediente pi ON p.id_plato = pi.id_plato
          LEFT JOIN ingrediente i ON pi.id_ingrediente = i.id_ingrediente
          WHERE (? IS NULL OR m.fecha = ?)
          GROUP BY m.id_menu, m.fecha, m.descripcion, p.id_plato, p.nombre, p.precio
          ORDER BY m.fecha, p.nombre
          """;

      case "CONSUMOS" -> """
          SELECT
              n.numero_matricula,
              CONCAT(n.nombre, ' ', n.apellido) AS nombre_nino,
              c.fecha,
              m.descripcion AS menu,
              GROUP_CONCAT(
                  CONCAT(p.nombre, ' (', cp.cantidad, ')')
                  ORDER BY p.nombre SEPARATOR ', '
              ) AS platos_consumidos,
              SUM(cp.cantidad * cp.precio_unitario) AS costo_total
          FROM consumo c
          INNER JOIN nino n ON c.id_nino = n.id_nino
          INNER JOIN menu m ON c.id_menu = m.id_menu
          INNER JOIN consumo_plato cp ON c.id_consumo = cp.id_consumo
          INNER JOIN plato p ON cp.id_plato = p.id_plato
          WHERE (? IS NULL OR n.numero_matricula = ?)
          GROUP BY c.id_consumo, n.numero_matricula, n.nombre, n.apellido,
                   c.fecha, m.descripcion
          ORDER BY c.fecha, n.numero_matricula
          """;

      case "RESUMEN" -> """
          SELECT
              n.numero_matricula,
              CONCAT(n.nombre, ' ', n.apellido) AS nombre_nino,
              COUNT(DISTINCT c.id_consumo) AS total_consumos,
              COALESCE(SUM(cp.cantidad), 0) AS total_platos,
              COALESCE(SUM(cp.cantidad * cp.precio_unitario), 0) AS gasto_total
          FROM nino n
          LEFT JOIN consumo c ON n.id_nino = c.id_nino
          LEFT JOIN consumo_plato cp ON c.id_consumo = cp.id_consumo
          WHERE (? IS NULL OR n.numero_matricula = ?)
          GROUP BY n.id_nino, n.numero_matricula, n.nombre, n.apellido
          ORDER BY gasto_total DESC, n.numero_matricula
          """;

      default -> throw new IllegalArgumentException(
          "Unknown daycare query: " + queryId);
    };
  }

  private List<Map<String, Object>> mapResults(final ResultSet resultSet)
      throws SQLException {

    final List<Map<String, Object>> rows = new ArrayList<>();
    final ResultSetMetaData metadata = resultSet.getMetaData();
    final int columnCount = metadata.getColumnCount();

    while (resultSet.next()) {
      final Map<String, Object> row = new LinkedHashMap<>();

      for (int column = 1; column <= columnCount; column++) {
        row.put(metadata.getColumnLabel(column), resultSet.getObject(column));
      }

      rows.add(row);
    }

    return rows;
  }
}
