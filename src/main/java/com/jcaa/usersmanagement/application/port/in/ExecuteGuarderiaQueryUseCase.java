package com.jcaa.usersmanagement.application.port.in;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface ExecuteGuarderiaQueryUseCase {

  List<Map<String, Object>> execute(String queryId);

  default List<Map<String, Object>> execute(
      final String queryId,
      final Integer numeroMatricula,
      final LocalDate fechaMenu) {
    return execute(queryId);
  }
}