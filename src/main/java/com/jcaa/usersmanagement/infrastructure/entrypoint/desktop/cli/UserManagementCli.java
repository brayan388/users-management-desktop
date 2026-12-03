
package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli;

import com.jcaa.usersmanagement.application.service.ReportEmailNotificationService;

import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.CreateChildHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.CreateUserHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.DeleteChildHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.DeleteUserHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.ExportReportHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.FindChildByIdHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.FindUserByIdHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.GuarderiaQueryHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.ListChildrenHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.ListUsersHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.LoginHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.OperationHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.UpdateChildHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.UpdateUserHandler;

import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ChildResponsePrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.UserResponsePrinter;

import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.menu.MenuOption;

import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ChildController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.GuarderiaQueryController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ReportController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.UserController;

import jakarta.validation.ConstraintViolationException;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class UserManagementCli {

  private static final String BANNER =
      """
      ==========================================
           Users and Children Management System
      ==========================================""";

  private static final String MENU_BORDER =
      "  ==========================================";

  private final UserController userController;
  private final ChildController childController;
  private final GuarderiaQueryController guarderiaQueryController;
  private final ReportController reportController;
  private final ReportEmailNotificationService reportEmailNotificationService;
  private final ConsoleIO console;

  public void start() {
    console.println(BANNER);

    final UserResponsePrinter userPrinter =
        new UserResponsePrinter(console);

    final ChildResponsePrinter childPrinter =
        new ChildResponsePrinter(console);

    runLoop(buildHandlers(userPrinter, childPrinter));
  }

  private void runLoop(
      final Map<MenuOption, OperationHandler> handlers) {

    boolean running = true;

    while (running) {
      printMenu();

      final int choice = console.readInt("\n  Option: ");
      final Optional<MenuOption> option =
          MenuOption.fromNumber(choice);

      if (option.isEmpty()) {
        console.println("  Invalid option. Please try again.");

      } else if (option.get() == MenuOption.EXIT) {
        console.println("\n  Goodbye!\n");
        running = false;

      } else {
        executeHandler(handlers, option.get());
      }
    }
  }

  private void executeHandler(
      final Map<MenuOption, OperationHandler> handlers,
      final MenuOption option) {

    try {
      final OperationHandler handler = handlers.get(option);

      if (handler == null) {
        console.println("  This option is not available yet.");
        return;
      }

      handler.handle();

    } catch (final ConstraintViolationException exception) {
      console.println("  Validation errors:");

      exception.getConstraintViolations()
          .forEach(violation ->
              console.println("    - " + violation.getMessage()));

    } catch (final RuntimeException exception) {
      console.println(
          "  Unexpected error: " + exception.getMessage());
    }
  }

  private Map<MenuOption, OperationHandler> buildHandlers(
      final UserResponsePrinter userPrinter,
      final ChildResponsePrinter childPrinter) {

    return Map.ofEntries(

        Map.entry(MenuOption.LIST_USERS,
            new ListUsersHandler(userController, userPrinter)),

        Map.entry(MenuOption.FIND_USER,
            new FindUserByIdHandler(
                userController, console, userPrinter)),

        Map.entry(MenuOption.CREATE_USER,
            new CreateUserHandler(
                userController, console, userPrinter)),

        Map.entry(MenuOption.UPDATE_USER,
            new UpdateUserHandler(
                userController, console, userPrinter)),

        Map.entry(MenuOption.DELETE_USER,
            new DeleteUserHandler(userController, console)),

        Map.entry(MenuOption.LOGIN,
            new LoginHandler(userController, console, userPrinter)),

        Map.entry(MenuOption.LIST_CHILDREN,
            new ListChildrenHandler(childController, childPrinter)),

        Map.entry(MenuOption.FIND_CHILD,
            new FindChildByIdHandler(
                childController, console, childPrinter)),

        Map.entry(MenuOption.CREATE_CHILD,
            new CreateChildHandler(
                childController, console, childPrinter)),

        Map.entry(MenuOption.UPDATE_CHILD,
            new UpdateChildHandler(
                childController, console, childPrinter)),

        Map.entry(MenuOption.DELETE_CHILD,
            new DeleteChildHandler(childController, console)),

        Map.entry(MenuOption.QUERY_RESPONSABLES,
            new GuarderiaQueryHandler(
                guarderiaQueryController,
                console,
                "RESPONSABLES",
                "Children and payment responsibles")),

        Map.entry(MenuOption.QUERY_ALERGIAS,
            new GuarderiaQueryHandler(
                guarderiaQueryController,
                console,
                "ALERGIAS",
                "Children and allergies")),

        Map.entry(MenuOption.QUERY_MENUS,
            new GuarderiaQueryHandler(
                guarderiaQueryController,
                console,
                "MENUS",
                "Menus, dishes and ingredients")),

        Map.entry(MenuOption.QUERY_CONSUMOS,
            new GuarderiaQueryHandler(
                guarderiaQueryController,
                console,
                "CONSUMOS",
                "Consumption history and costs")),

        Map.entry(MenuOption.QUERY_RESUMEN,
            new GuarderiaQueryHandler(
                guarderiaQueryController,
                console,
                "RESUMEN",
                "Consumption and expenses summary")),

        Map.entry(MenuOption.EXPORT_REPORT,
            new ExportReportHandler(
                guarderiaQueryController,
                reportController,
                reportEmailNotificationService,
                console))
    );
  }

  private void printMenu() {
    console.println();
    console.println(MENU_BORDER);
    console.println("    Main Menu");
    console.println(MENU_BORDER);

    for (final MenuOption option : MenuOption.values()) {
      console.printf(
          "    [%d] %s%n",
          option.getNumber(),
          option.getDescription());
    }

    console.println(MENU_BORDER);
  }
}
