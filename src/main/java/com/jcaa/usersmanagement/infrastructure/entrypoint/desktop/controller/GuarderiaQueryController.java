package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller;

import com.jcaa.usersmanagement.application.port.in.ExecuteGuarderiaQueryUseCase;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class GuarderiaQueryController {

  private final ExecuteGuarderiaQueryUseCase executeGuarderiaQueryUseCase;

  public List<Map<String, Object>> executeQuery(final String queryId) {
    return executeGuarderiaQueryUseCase.execute(queryId);
  }

  public List<Map<String, Object>> executeQuery(
      final String queryId,
      final Integer numeroMatricula,
      final LocalDate fechaMenu) {

    return executeGuarderiaQueryUseCase.execute(
        queryId, numeroMatricula, fechaMenu);
  }
}