
package com.jcaa.usersmanagement.infrastructure.config;

import com.jcaa.usersmanagement.application.port.in.CreateChildUseCase;
import com.jcaa.usersmanagement.application.port.in.CreateUserUseCase;
import com.jcaa.usersmanagement.application.port.in.DeleteChildUseCase;
import com.jcaa.usersmanagement.application.port.in.DeleteUserUseCase;
import com.jcaa.usersmanagement.application.port.in.ExecuteGuarderiaQueryUseCase;
import com.jcaa.usersmanagement.application.port.in.ExportReportUseCase;
import com.jcaa.usersmanagement.application.port.in.GetAllChildrenUseCase;
import com.jcaa.usersmanagement.application.port.in.GetAllUsersUseCase;
import com.jcaa.usersmanagement.application.port.in.GetChildByIdUseCase;
import com.jcaa.usersmanagement.application.port.in.GetUserByIdUseCase;
import com.jcaa.usersmanagement.application.port.in.LoginUseCase;
import com.jcaa.usersmanagement.application.port.in.UpdateChildUseCase;
import com.jcaa.usersmanagement.application.port.in.UpdateUserUseCase;

import com.jcaa.usersmanagement.application.service.CreateChildService;
import com.jcaa.usersmanagement.application.service.CreateUserService;
import com.jcaa.usersmanagement.application.service.DeleteChildService;
import com.jcaa.usersmanagement.application.service.DeleteUserService;
import com.jcaa.usersmanagement.application.service.EmailNotificationService;
import com.jcaa.usersmanagement.application.service.ExecuteGuarderiaQueryService;
import com.jcaa.usersmanagement.application.service.ExportReportService;
import com.jcaa.usersmanagement.application.service.GetAllChildrenService;
import com.jcaa.usersmanagement.application.service.GetAllUsersService;
import com.jcaa.usersmanagement.application.service.GetChildByIdService;
import com.jcaa.usersmanagement.application.service.GetUserByIdService;
import com.jcaa.usersmanagement.application.service.LoginService;
import com.jcaa.usersmanagement.application.service.ReportEmailNotificationService;
import com.jcaa.usersmanagement.application.service.UpdateChildService;
import com.jcaa.usersmanagement.application.service.UpdateUserService;

import com.jcaa.usersmanagement.application.port.out.export.ReportExporter;

import com.jcaa.usersmanagement.infrastructure.adapter.export.ExcelReportExporter;
import com.jcaa.usersmanagement.infrastructure.adapter.export.JsonReportExporter;
import com.jcaa.usersmanagement.infrastructure.adapter.export.PdfReportExporter;
import com.jcaa.usersmanagement.infrastructure.adapter.email.JavaMailEmailSenderAdapter;
import com.jcaa.usersmanagement.infrastructure.adapter.email.SmtpConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseConnectionFactory;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.ChildRepositoryMySQL;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.GuarderiaQueryRepositoryMySQL;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.UserRepositoryMySQL;

import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ChildController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.GuarderiaQueryController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ReportController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.UserController;

import java.sql.Connection;
import java.util.List;

import jakarta.validation.Validator;

public final class DependencyContainer {

  private static final String DB_HOST = "db.host";
  private static final String DB_PORT = "db.port";
  private static final String DB_NAME = "db.name";
  private static final String DB_USER = "db.username";
  private static final String DB_PASSWORD = "db.password";

  private static final String SMTP_HOST = "smtp.host";
  private static final String SMTP_PORT = "smtp.port";
  private static final String SMTP_USER = "smtp.username";
  private static final String SMTP_PASSWORD = "smtp.password";
  private static final String SMTP_FROM = "smtp.from.address";
  private static final String SMTP_FROM_NAME = "smtp.from.name";

  private final UserController userController;
  private final ChildController childController;
  private final GuarderiaQueryController guarderiaQueryController;
  private final ExecuteGuarderiaQueryUseCase executeGuarderiaQueryUseCase;
  private final ExportReportUseCase exportReportUseCase;
  private final ReportController reportController;
  private final ReportEmailNotificationService reportEmailNotificationService;

  public DependencyContainer() {
    final AppProperties properties = new AppProperties(true);

    final Connection connection = buildDatabaseConnection(properties);

    final UserRepositoryMySQL userRepository =
        new UserRepositoryMySQL(connection);

    final ChildRepositoryMySQL childRepository =
        new ChildRepositoryMySQL(connection);

    final GuarderiaQueryRepositoryMySQL guarderiaQueryRepository =
        new GuarderiaQueryRepositoryMySQL(connection);

    this.executeGuarderiaQueryUseCase =
        new ExecuteGuarderiaQueryService(guarderiaQueryRepository);

    this.guarderiaQueryController =
        new GuarderiaQueryController(this.executeGuarderiaQueryUseCase);

    // Estrategias de exportacion.
    final List<ReportExporter> reportExporters = List.of(
        new JsonReportExporter(),
        new ExcelReportExporter(),
        new PdfReportExporter());

    this.exportReportUseCase =
        new ExportReportService(reportExporters);

    this.reportController =
        new ReportController(this.exportReportUseCase);

    // Servicio de correo compartido por las notificaciones.
    final JavaMailEmailSenderAdapter emailSender =
        new JavaMailEmailSenderAdapter(buildSmtpConfig(properties));

    final EmailNotificationService emailNotification =
        new EmailNotificationService(emailSender);

    // Notificacion especifica para informes exportados.
    this.reportEmailNotificationService =
        new ReportEmailNotificationService(
            emailSender,
            properties.get("report.email.recipient"),
            properties.get("report.email.name"));

    final Validator validator = ValidatorProvider.buildValidator();

    // Dependencias de usuarios.
    final CreateUserUseCase createUserUseCase =
        new CreateUserService(
            userRepository, userRepository, emailNotification, validator);

    final UpdateUserUseCase updateUserUseCase =
        new UpdateUserService(
            userRepository,
            userRepository,
            userRepository,
            emailNotification,
            validator);

    final DeleteUserUseCase deleteUserUseCase =
        new DeleteUserService(
            userRepository, userRepository, validator);

    final GetUserByIdUseCase getUserByIdUseCase =
        new GetUserByIdService(userRepository, validator);

    final GetAllUsersUseCase getAllUsersUseCase =
        new GetAllUsersService(userRepository);

    final LoginUseCase loginUseCase =
        new LoginService(userRepository, validator);

    this.userController =
        new UserController(
            createUserUseCase,
            updateUserUseCase,
            deleteUserUseCase,
            getUserByIdUseCase,
            getAllUsersUseCase,
            loginUseCase);

    // Dependencias de ninos con persistencia MySQL/TiDB.
    final CreateChildUseCase createChildUseCase =
        new CreateChildService(
            childRepository, childRepository, validator);

    final UpdateChildUseCase updateChildUseCase =
        new UpdateChildService(
            childRepository, childRepository, validator);

    final DeleteChildUseCase deleteChildUseCase =
        new DeleteChildService(
            childRepository, childRepository, validator);

    final GetChildByIdUseCase getChildByIdUseCase =
        new GetChildByIdService(childRepository, validator);

    final GetAllChildrenUseCase getAllChildrenUseCase =
        new GetAllChildrenService(childRepository);

    this.childController =
        new ChildController(
            createChildUseCase,
            updateChildUseCase,
            deleteChildUseCase,
            getChildByIdUseCase,
            getAllChildrenUseCase);
  }

  public UserController userController() {
    return userController;
  }

  public ChildController childController() {
    return childController;
  }

  public GuarderiaQueryController guarderiaQueryController() {
    return guarderiaQueryController;
  }

  public ExecuteGuarderiaQueryUseCase executeGuarderiaQueryUseCase() {
    return executeGuarderiaQueryUseCase;
  }

  public ExportReportUseCase exportReportUseCase() {
    return exportReportUseCase;
  }

  public ReportController reportController() {
    return reportController;
  }

  public ReportEmailNotificationService reportEmailNotificationService() {
    return reportEmailNotificationService;
  }

  private static Connection buildDatabaseConnection(
      final AppProperties properties) {

    final DatabaseConfig config =
        new DatabaseConfig(
            properties.get(DB_HOST),
            properties.getInt(DB_PORT),
            properties.get(DB_NAME),
            properties.get(DB_USER),
            properties.get(DB_PASSWORD));

    return DatabaseConnectionFactory.createConnection(config);
  }

  private static SmtpConfig buildSmtpConfig(
      final AppProperties properties) {

    return new SmtpConfig(
        properties.get(SMTP_HOST),
        properties.getInt(SMTP_PORT),
        properties.get(SMTP_USER),
        properties.get(SMTP_PASSWORD),
        properties.get(SMTP_FROM),
        properties.get(SMTP_FROM_NAME));
  }
}
