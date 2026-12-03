
package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller;

import com.jcaa.usersmanagement.application.port.in.ExecuteGuarderiaQueryUseCase;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class GuarderiaQueryController {

  private final ExecuteGuarderiaQueryUseCase executeGuarderiaQueryUseCase;

  public List<Map<String, Object>> executeQuery(final String queryId) {
    return executeGuarderiaQueryUseCase.execute(queryId);
  }
}
