
package com.jcaa.usersmanagement.application.port.out;

import java.util.List;
import java.util.Map;

public interface GuarderiaQueryPort {

  List<Map<String, Object>> executeQuery(String queryId);
}
