package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.ExecuteGuarderiaQueryUseCase;
import com.jcaa.usersmanagement.application.port.out.GuarderiaQueryPort;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class ExecuteGuarderiaQueryService
    implements ExecuteGuarderiaQueryUseCase {

  private final GuarderiaQueryPort guarderiaQueryPort;

  @Override
  public List<Map<String, Object>> execute(final String queryId) {
    return guarderiaQueryPort.executeQuery(queryId);
  }

  @Override
  public List<Map<String, Object>> execute(
      final String queryId,
      final Integer numeroMatricula,
      final LocalDate fechaMenu) {

    return guarderiaQueryPort.executeQuery(
        queryId, numeroMatricula, fechaMenu);
  }
}