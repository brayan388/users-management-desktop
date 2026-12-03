
package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.GuarderiaQueryController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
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

    final Integer numeroMatricula;
    final LocalDate fechaMenu;

    try {
      if ("MENUS".equals(queryId)) {
        numeroMatricula = null;
        fechaMenu = readFechaMenu();
      } else {
        numeroMatricula = readNumeroMatricula();
        fechaMenu = null;
      }
    } catch (final IllegalArgumentException exception) {
      console.println("  " + exception.getMessage());
      return;
    }

    final List<Map<String, Object>> rows =
        controller.executeQuery(queryId, numeroMatricula, fechaMenu);

    if (rows.isEmpty()) {
      console.println("  No records found.");
      return;
    }

    printHeaders(rows.get(0));
    printRows(rows);

    console.printf("%n  Total records: %d%n", rows.size());
  }

  private Integer readNumeroMatricula() {
    final String value = console.readOptional(
        "  Enter enrollment number (leave blank for all): ");

    if (value.isBlank()) {
      return null;
    }

    try {
      final int numero = Integer.parseInt(value);

      if (numero <= 0) {
        throw new IllegalArgumentException(
            "The enrollment number must be greater than zero.");
      }

      return numero;

    } catch (final NumberFormatException exception) {
      throw new IllegalArgumentException(
          "Invalid enrollment number. Enter a valid positive integer.");
    }
  }

  private LocalDate readFechaMenu() {
    final String value = console.readOptional(
        "  Enter menu date (YYYY-MM-DD, leave blank for all): ");

    if (value.isBlank()) {
      return null;
    }

    try {
      return LocalDate.parse(value);
    } catch (final DateTimeParseException exception) {
      throw new IllegalArgumentException(
          "Invalid date. Use the YYYY-MM-DD format, for example 2026-12-03.");
    }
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
