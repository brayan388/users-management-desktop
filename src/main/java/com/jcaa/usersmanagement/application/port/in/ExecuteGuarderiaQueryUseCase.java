
package com.jcaa.usersmanagement.application.port.in;

import java.util.List;
import java.util.Map;

public interface ExecuteGuarderiaQueryUseCase {

  List<Map<String, Object>> execute(String queryId);
}
