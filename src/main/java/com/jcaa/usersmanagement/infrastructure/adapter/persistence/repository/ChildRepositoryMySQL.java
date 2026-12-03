
package com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository;

import com.jcaa.usersmanagement.application.port.out.DeleteChildPort;
import com.jcaa.usersmanagement.application.port.out.GetAllChildrenPort;
import com.jcaa.usersmanagement.application.port.out.GetChildByIdPort;
import com.jcaa.usersmanagement.application.port.out.SaveChildPort;
import com.jcaa.usersmanagement.application.port.out.UpdateChildPort;
import com.jcaa.usersmanagement.domain.exception.ChildNotFoundException;
import com.jcaa.usersmanagement.domain.model.ChildModel;
import com.jcaa.usersmanagement.domain.valueobject.ChildId;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.dto.ChildPersistenceDto;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.entity.ChildEntity;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.exception.PersistenceException;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.mapper.ChildPersistenceMapper;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class ChildRepositoryMySQL
    implements SaveChildPort,
        UpdateChildPort,
        GetChildByIdPort,
        GetAllChildrenPort,
        DeleteChildPort {

  private static final String SQL_INSERT =
      """
      INSERT INTO nino
          (numero_matricula, nombre, apellido,
           fecha_nacimiento, fecha_ingreso, fecha_baja)
      VALUES (?, ?, ?, ?, ?, ?)
      """;

  private static final String SQL_UPDATE =
      """
      UPDATE nino
      SET nombre = ?, apellido = ?, fecha_nacimiento = ?,
          fecha_ingreso = ?, fecha_baja = ?
      WHERE numero_matricula = ?
      """;

  private static final String SQL_FIND_BY_ID =
      """
      SELECT numero_matricula AS id,
             CONCAT(nombre, ' ', apellido) AS name,
             fecha_nacimiento AS birth_date,
             fecha_ingreso AS admission_date,
             fecha_baja AS exit_date
      FROM nino
      WHERE numero_matricula = ?
      """;

  private static final String SQL_FIND_ALL =
      """
      SELECT numero_matricula AS id,
             CONCAT(nombre, ' ', apellido) AS name,
             fecha_nacimiento AS birth_date,
             fecha_ingreso AS admission_date,
             fecha_baja AS exit_date
      FROM nino
      ORDER BY nombre, apellido
      """;

  private static final String SQL_DELETE =
      "DELETE FROM nino WHERE numero_matricula = ?";

  private final Connection connection;

  @Override
  public ChildModel save(final ChildModel child) {
    final ChildPersistenceDto dto =
        ChildPersistenceMapper.fromModelToDto(child);

    final String[] nameParts = splitName(dto.name());

    try (PreparedStatement statement =
        connection.prepareStatement(SQL_INSERT)) {

      statement.setInt(1, parseChildId(dto.id()));
      statement.setString(2, nameParts[0]);
      statement.setString(3, nameParts[1]);
      statement.setDate(4, Date.valueOf(dto.birthDate()));
      statement.setDate(5, Date.valueOf(dto.admissionDate()));
      setExitDate(statement, 6, dto.exitDate());

      statement.executeUpdate();

      return findByIdOrFail(new ChildId(dto.id()));

    } catch (final SQLException exception) {
      throw PersistenceException.becauseSaveChildFailed(
          dto.id(), exception);
    }
  }

  @Override
  public ChildModel update(final ChildModel child) {
    final ChildPersistenceDto dto =
        ChildPersistenceMapper.fromModelToDto(child);

    final String[] nameParts = splitName(dto.name());

    try (PreparedStatement statement =
        connection.prepareStatement(SQL_UPDATE)) {

      statement.setString(1, nameParts[0]);
      statement.setString(2, nameParts[1]);
      statement.setDate(3, Date.valueOf(dto.birthDate()));
      statement.setDate(4, Date.valueOf(dto.admissionDate()));
      setExitDate(statement, 5, dto.exitDate());
      statement.setInt(6, parseChildId(dto.id()));

      statement.executeUpdate();

      return findByIdOrFail(new ChildId(dto.id()));

    } catch (final SQLException exception) {
      throw PersistenceException.becauseUpdateChildFailed(
          dto.id(), exception);
    }
  }

  @Override
  public Optional<ChildModel> getById(final ChildId childId) {
    try (PreparedStatement statement =
        connection.prepareStatement(SQL_FIND_BY_ID)) {

      statement.setInt(1, parseChildId(childId.value()));

      try (ResultSet resultSet = statement.executeQuery()) {
        if (resultSet.next()) {
          final ChildEntity entity =
              ChildPersistenceMapper.fromResultSetToEntity(resultSet);

          return Optional.of(
              ChildPersistenceMapper.fromEntityToModel(entity));
        }

        return Optional.empty();
      }

    } catch (final SQLException exception) {
      throw PersistenceException.becauseFindChildByIdFailed(
          childId.value(), exception);
    }
  }

  @Override
  public List<ChildModel> getAll() {
    try (PreparedStatement statement =
        connection.prepareStatement(SQL_FIND_ALL);
        ResultSet resultSet = statement.executeQuery()) {

      return ChildPersistenceMapper.fromResultSetToModelList(resultSet);

    } catch (final SQLException exception) {
      throw PersistenceException.becauseFindAllChildrenFailed(exception);
    }
  }

  @Override
  public void delete(final ChildId childId) {
    try (PreparedStatement statement =
        connection.prepareStatement(SQL_DELETE)) {

      statement.setInt(1, parseChildId(childId.value()));
      statement.executeUpdate();

    } catch (final SQLException exception) {
      throw PersistenceException.becauseDeleteChildFailed(
          childId.value(), exception);
    }
  }

  private ChildModel findByIdOrFail(final ChildId childId) {
    return getById(childId)
        .orElseThrow(
            () -> ChildNotFoundException.becauseIdWasNotFound(
                childId.value()));
  }

  private static int parseChildId(final String childId) {
    try {
      return Integer.parseInt(childId);
    } catch (final NumberFormatException exception) {
      throw PersistenceException.becauseChildIdIsNotNumeric(
          childId, exception);
    }
  }

  private static String[] splitName(final String fullName) {
    final String[] parts = fullName.trim().split("\\s+", 2);

    final String firstName = parts[0];
    final String lastName =
        parts.length > 1 ? parts[1] : "";

    return new String[] {firstName, lastName};
  }

  private static void setExitDate(
      final PreparedStatement statement,
      final int parameterIndex,
      final java.time.LocalDate exitDate)
      throws SQLException {

    if (exitDate != null) {
      statement.setDate(parameterIndex, Date.valueOf(exitDate));
    } else {
      statement.setNull(parameterIndex, Types.DATE);
    }
  }
}
