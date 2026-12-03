
package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.GuarderiaQueryController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class GuarderiaQueryHandler implements OperationHandler {

  private final GuarderiaQueryController controller;
  private final ConsoleIO console;
  private final String queryId;
  private final String title;

  @Override
  public void handle() {
    console.println("\n  " + title);
    console.println("  " + "=".repeat(title.length()));

    final List<Map<String, Object>> rows = controller.executeQuery(queryId);

    if (rows.isEmpty()) {
      console.println("  No records found.");
      return;
    }

    printHeaders(rows.get(0));
    printRows(rows);

    console.printf("%n  Total records: %d%n", rows.size());
  }

  private void printHeaders(final Map<String, Object> firstRow) {
    firstRow.keySet().forEach(column ->
        console.printf("  %-25s", column));
    console.println();
    console.println("  " + "-".repeat(firstRow.size() * 25));
  }

  private void printRows(final List<Map<String, Object>> rows) {
    for (final Map<String, Object> row : rows) {
      row.values().forEach(value ->
          console.printf("  %-25s",
              value == null ? "NULL" : value.toString()));
      console.println();
    }
  }
}
