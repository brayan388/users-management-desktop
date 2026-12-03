
package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.menu;

import java.util.Optional;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MenuOption {

  LIST_USERS(1, "List all users"),
  FIND_USER(2, "Find user by ID"),
  CREATE_USER(3, "Create user"),
  UPDATE_USER(4, "Update user"),
  DELETE_USER(5, "Delete user"),
  LOGIN(6, "Login"),

  LIST_CHILDREN(7, "List all children"),
  FIND_CHILD(8, "Find child by ID"),
  CREATE_CHILD(9, "Create child"),
  UPDATE_CHILD(10, "Update child"),
  DELETE_CHILD(11, "Delete child"),

  QUERY_RESPONSABLES(12, "Children and payment responsibles"),
  QUERY_ALERGIAS(13, "Children and allergies"),
  QUERY_MENUS(14, "Menus, dishes and ingredients"),
  QUERY_CONSUMOS(15, "Consumption history and costs"),
  QUERY_RESUMEN(16, "Consumption and expenses summary"),

  EXPORT_REPORT(17, "Export daycare query report"),

  EXIT(0, "Exit");

  private final int number;
  private final String description;

  public static Optional<MenuOption> fromNumber(final int number) {
    for (final MenuOption option : values()) {
      if (option.number == number) {
        return Optional.of(option);
      }
    }

    return Optional.empty();
  }
}
