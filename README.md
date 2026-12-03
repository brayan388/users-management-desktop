# Sistema de gestión de guardería y usuarios

Aplicación de escritorio desarrollada en Java 17 para la gestión de usuarios y niños, consultas de información de una guardería y generación de reportes. El proyecto utiliza arquitectura hexagonal, principios de Domain-Driven Design (DDD) y buenas prácticas de desarrollo.

## 1. Tecnologías utilizadas

- Java 17.
- Maven.
- MySQL y JDBC.
- TiDB Cloud para la base de datos remota compatible con MySQL.
- PreparedStatement para consultas parametrizadas.
- Apache POI para reportes Excel.
- Jackson para reportes JSON.
- Apache PDFBox para reportes PDF.
- JavaMail para notificaciones por correo.
- JUnit y Mockito para pruebas.

## 2. Funcionalidades

### Gestión de usuarios

La aplicación permite:
- Crear usuarios.
- Consultar usuarios por identificador.
- Listar usuarios.
- Actualizar usuarios.
- Eliminar usuarios.
- Iniciar sesión y controlar el acceso.

### Gestión de niños

La aplicación permite:
- Registrar niños.
- Consultar niños por identificador.
- Listar niños.
- Actualizar información.
- Eliminar registros.
- Mantener la información de ingreso y salida.

### Consultas de guardería

La aplicación dispone de cinco consultas SQL accesibles desde el menú de consola:

| Opción | Consulta | Descripción y filtros |
|---|---|---|
| 12 | Responsables de pago | Consulta niños y sus responsables de pago. Permite filtrar por número de matrícula. |
| 13 | Alergias | Consulta las alergias registradas para los niños. Permite filtrar por matrícula. |
| 14 | Menús, platos e ingredientes | Consulta menús, platos e ingredientes asociados. Permite filtrar por fecha del menú. |
| 15 | Historial de consumos y costos | Consulta consumos y costos asociados a los niños. Permite filtrar por matrícula. |
| 16 | Resumen de consumos y gastos | Presenta agregaciones de consumos, platos y costos por niño. Permite filtrar por matrícula. |

Los filtros son opcionales. Cuando no se proporciona un filtro, la consulta presenta los registros disponibles.

Las consultas utilizan JDBC y PreparedStatement para parametrizar los valores ingresados por el usuario. También incluyen relaciones entre tablas y operaciones de agregación cuando corresponde.

### Ejemplos con los datos de prueba

- Responsables de pago: la consulta general devuelve cuatro registros en los datos de prueba.
- Alergias: la consulta general devuelve dos registros.
- Menús: la consulta general devuelve tres registros; al filtrar por la fecha `2026-11-15`, devuelve dos.
- Historial de consumos: la consulta general devuelve tres registros.
- Resumen de consumos y gastos: presenta cinco niños, incluyendo aquellos sin consumos registrados.

Los resultados dependen de los datos existentes en la base de datos.

## 3. Exportación de reportes

La aplicación permite exportar los resultados de las cinco consultas en tres formatos:

- JSON (`.json`).
- Excel (`.xlsx`).
- PDF (`.pdf`).

Los archivos generados se guardan en el directorio `reportes/`.

Después de exportar, la aplicación intenta enviar una notificación por correo electrónico con información del reporte:
- Nombre de la consulta.
- Fecha de generación.
- Formato del archivo.
- Cantidad de registros exportados.

Si el envío del correo falla, el archivo exportado se conserva y la aplicación informa por separado el resultado de la exportación y el estado de la notificación.

## 4. Requisitos previos

Antes de ejecutar el proyecto se necesita:

- Java JDK 17.
- Maven.
- Acceso a una base de datos MySQL compatible, como TiDB Cloud.
- Credenciales de conexión a la base de datos.
- Una cuenta y configuración SMTP para las notificaciones por correo.

## 5. Configuración

### Clonar el repositorio

```bash
git clone https://github.com/brayan388/users-management-desktop.git
cd users-management-desktop
```

### Configurar las variables de entorno

Crear un archivo `.env` en la raíz del proyecto.

Ejemplo de configuración:

```properties
# Base de datos
DB_HOST=TU_HOST
DB_PORT=3306
DB_NAME=guarderia
DB_USERNAME=TU_USUARIO
DB_PASSWORD=TU_PASSWORD

# Correo SMTP
SMTP_HOST=smtp.tu-proveedor.com
SMTP_PORT=587
SMTP_USERNAME=TU_CORREO
SMTP_PASSWORD=TU_PASSWORD_SMTP
SMTP_FROM_ADDRESS=TU_CORREO
SMTP_FROM_NAME=Guarderia Infantil

# Destinatario de los reportes
REPORT_EMAIL_RECIPIENT=DESTINATARIO_CORREO
REPORT_EMAIL_NAME=Nombre del destinatario
```

Reemplazar los valores de ejemplo por las credenciales correspondientes.

El archivo `.env` contiene información privada y no debe subirse al repositorio. Está excluido mediante `.gitignore`.

La aplicación también admite variables de entorno del sistema. Estas tienen prioridad sobre los valores cargados desde los archivos de configuración.

El archivo `application.properties.example` se conserva como referencia de las propiedades de configuración.

### Conexión segura a la base de datos

La conexión JDBC utiliza MySQL Connector/J y configura la verificación de identidad SSL mediante `sslMode=VERIFY_IDENTITY`.

Se deben utilizar los datos de conexión proporcionados por el servicio de base de datos remoto.

## 6. Base de datos y scripts SQL

El proyecto incluye scripts SQL para definir la estructura de las tablas y preparar los datos necesarios para las consultas.

### Base de datos de guardería

```text
database/
└── guarderia/
    ├── esquema.sql
    └── datos_prueba.sql
```

- `esquema.sql`: contiene la definición de las tablas utilizadas por las consultas de guardería.
- `datos_prueba.sql`: contiene registros de ejemplo para probar las consultas y comprobar sus resultados.

### Esquemas adicionales

```text
src/main/resources/
├── schema.sql
├── db/
│   └── child-schema.sql
└── templates/
    ├── user-created.html
    └── user-updated.html
```

- `schema.sql`: define la estructura de persistencia de usuarios.
- `child-schema.sql`: define la estructura de persistencia de niños.
- Las plantillas HTML se utilizan para los correos de creación y actualización de usuarios.

Los scripts deben ejecutarse en la base de datos correspondiente, verificando previamente las instrucciones y dependencias definidas en cada archivo.

## 7. Ejecución del proyecto

Desde la raíz del repositorio, ejecutar:

### Ejecutar las pruebas

```bash
mvn clean test
```

### Iniciar la aplicación

```bash
mvn exec:java "-Dexec.mainClass=com.jcaa.usersmanagement.Main"
```

La aplicación mostrará un menú de consola desde el cual se pueden ejecutar las operaciones de usuarios, niños y consultas de guardería.

## 8. Menú de la aplicación

Las opciones principales disponibles son:

| Opción | Funcionalidad |
|---|---|
| 1–6 | Operaciones de usuarios y autenticación |
| 7–11 | Operaciones de niños |
| 12 | Responsables de pago |
| 13 | Alergias |
| 14 | Menús, platos e ingredientes |
| 15 | Historial de consumos y costos |
| 16 | Resumen de consumos y gastos |
| 17 | Exportación de reportes |
| 0 | Salir |

En la opción 17 se selecciona la consulta, el filtro correspondiente cuando aplique y el formato de exportación.

## 9. Estructura general del proyecto

El código fuente se organiza siguiendo una arquitectura hexagonal:

```text
src/
├── main/
│   ├── java/com/jcaa/usersmanagement/
│   │   ├── application/
│   │   │   ├── port/
│   │   │   └── service/
│   │   ├── domain/
│   │   │   ├── model/
│   │   │   ├── valueobject/
│   │   │   ├── enums/
│   │   │   └── exception/
│   │   ├── infrastructure/
│   │   │   ├── adapter/
│   │   │   ├── config/
│   │   │   └── entrypoint/
│   │   └── Main.java
│   └── resources/
└── test/
    └── java/
```

- **domain:** contiene los modelos, objetos de valor y reglas del dominio.
- **application:** contiene los casos de uso, servicios y puertos.
- **infrastructure:** contiene los adaptadores de persistencia, correo, controladores, configuración y entrada por consola.

## 10. Pruebas

El proyecto utiliza JUnit y Mockito para verificar el comportamiento de sus componentes.

Para ejecutar todas las pruebas:

```bash
mvn clean test
```

## 11. Seguridad

- No almacenar contraseñas ni credenciales SMTP en el repositorio.
- Mantener el archivo `.env` fuera del control de versiones.
- Utilizar variables de entorno o archivos locales de configuración.
- No incluir contraseñas de usuarios en los reportes.
- Utilizar conexiones seguras a la base de datos remota.