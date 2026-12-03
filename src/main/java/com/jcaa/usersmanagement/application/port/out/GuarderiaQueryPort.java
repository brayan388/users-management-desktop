package com.jcaa.usersmanagement.application.port.out;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface GuarderiaQueryPort {

  List<Map<String, Object>> executeQuery(String queryId);

  default List<Map<String, Object>> executeQuery(
      final String queryId,
      final Integer numeroMatricula,
      final LocalDate fechaMenu) {
    return executeQuery(queryId);
  }
}