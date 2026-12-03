
package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.ExecuteGuarderiaQueryUseCase;
import com.jcaa.usersmanagement.application.port.out.GuarderiaQueryPort;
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
}
