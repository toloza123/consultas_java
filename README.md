# Sistema de Gestión de Consultas Médicas
**Autores**
- Yuly Marcela Gomez Rico
- Heiner Alexander Toloza Porras
- Andres Felipe Castellanos Villamizar

# Descripción del problema
En muchos centros de salud y consultorios médicos pequeños, la gestión de citas se realiza de forma manual: por teléfono, en papel o mediante hojas de cálculo sin ningún control de acceso. Esto genera los siguientes problemas:

- No existe un sistema centralizado que controle la disponibilidad de médicos ni evite el doble agendamiento de citas en el mismo horario.

- Los registros clínicos del paciente, como presión arterial, glucosa, temperatura y otros signos vitales, se anotan en papel y se pierden o deterioran con el tiempo, lo que impide el seguimiento longitudinal del paciente.

- No hay una distinción de roles entre administradores, médicos y pacientes, lo que expone información sensible y permite accesos no autorizados.

- La información de médicos, citas e historial clínico está dispersa y desconectada, sin trazabilidad ni integración entre los procesos.

Este sistema surge como respuesta directa a esos problemas, digitalizando y centralizando todo el flujo de atención médica en una única plataforma web segura.

# Justificación del trabajo
La transformación digital en el sector salud no es una tendencia opcional: es una necesidad que mejora la calidad del servicio, reduce errores humanos y protege la información de los pacientes. Este proyecto se justifica por las siguientes razones:

- **Eficiencia operativa:** el agendamiento de citas con validación de disponibilidad en tiempo real elimina el doble agendamiento y los errores de coordinación.

- **Seguridad de datos:** la autenticación con Spring Security y cifrado BCrypt garantiza que cada usuario solo acceda a la información correspondiente a su rol.

- **Trazabilidad clínica:** el historial de lecturas biométricas agrupadas por sesión de consulta da a los médicos una visión continua del estado de salud de cada paciente.

- **Escalabilidad técnica:** la arquitectura en capas con Spring Boot y Spring Data JPA hace posible agregar nuevos módulos sin necesidad de reescribir el sistema.

- **Accesibilidad:** al ser una aplicación web, no requiere instalación en el dispositivo del usuario y es accesible desde cualquier navegador moderno.

# OBJETIVO GENERAL
Desarrollar un sistema web de gestión de consultas médicas que permita a pacientes, médicos y administradores la gestion de citas, el registro de lecturas biométricas y el control el historial clínico de manera segura, centralizada y eficiente, mediante el uso de tecnologías Java modernas (Spring Boot, JPA, Thymeleaf y Spring Security).

# OBJETIVOS ESPECÍFICOS
- Implementar un módulo de autenticación y autorización por roles (Paciente, Médico, Administrador) con Spring Security y cifrado BCrypt

- Desarrollar el módulo de gestión de citas médicas con validación de disponibilidad de horarios y asignación de médicos por especialidad.

- Crear un módulo de historial clínico que permita registrar lecturas biométricas (presión, glucosa, etc.) agrupadas por sesión de consulta.

- Construir un panel de administración para la gestión de usuarios y médicos con activación/desactivación y control de roles.

- Diseñar una interfaz web responsive, intuitiva y segura utilizando Thymeleaf con integración de Spring Security en las vistas.

- Establecer la persistencia de datos con Spring Data JPA y MySQL, garantizando integridad referencial y trazabilidad.

# Requerimientos funcionales
**RF-01 – Autenticación**
- Login y logout mediante correo electrónico y contraseña.
- Registro de nuevos pacientes.

**RF-02 – Roles y permisos**
- Manejo de tres roles: Administrador, Médico y Paciente.
- Acceso diferenciado según el rol mediante URL protegidas.

**RF-03 – Gestión de citas**
- Los pacientes pueden agendar citas médicas.
- Los médicos y administradores pueden visualizar las citas.
- Los médicos y administradores pueden marcar las citas como atendidas o tomadas.

**RF-04 – Disponibilidad**

- Validación de horarios disponibles del médico al momento de agendar una cita.
- Control de horario de inicio y horario de fin del médico.

**RF-05 – Historial clínico**
- Registro de lecturas biométricas agrupadas por sesión.
- Acceso al historial clínico por parte del paciente.
- Acceso al historial clínico por parte del médico y del administrador.

**RF-06 – Panel de Administración**
- Gestión CRUD de usuarios.
- Gestión CRUD de médicos.
- Activación y desactivación de cuentas.
- Gestión de especialidades médicas.

**RF-07 – Dashboard**
- Visualización de resumen del usuario.
- Consulta de citas próximas.
- Visualización de lecturas recientes.
- Consulta del estado general del sistema.

# REQUERIMIENTOS NO FUNCIONALES
**Seguridad**
- Las contraseñas deben almacenarse cifradas utilizando BCrypt.
- El sistema debe controlar el acceso a los recursos según el rol del usuario en cada endpoint.
- Cada usuario podrá tener como máximo una sesión activa simultáneamente.

**Usabilidad**
- La interfaz debe ser responsive y adaptable a diferentes dispositivos.
- El sistema debe mostrar mensajes de error claros y validaciones en los formularios.
- La navegación debe ser consistente mediante el uso de fragmentos Thymeleaf.

**Rendimiento**
- El sistema debe utilizar carga diferida (Lazy Loading) en las relaciones JPA (@ManyToOne).
- Debe permitir recarga rápida durante el desarrollo mediante DevTools.
- Las consultas SQL deben estar optimizadas para mejorar el rendimiento y facilitar el monitoreo (show-sql activo).
  
**Mantenibilidad**
- La aplicación debe seguir una arquitectura en capas compuesta por Controlador, Servicio, Repositorio y Modelo.
- El código debe estar organizado por paquetes funcionales (controlador, servicio, modelo y seguridad).
- La configuración del sistema debe estar externalizada en el archivo application.properties.

# Tecnologías utilizadas
**Backend**
- Java 17 (LTS): lenguaje principal del proyecto.
- Spring Boot 3.2.5: framework que gestiona la configuración, el servidor embebido (Tomcat) y el ciclo de vida de la aplicación.
- Spring Security 6: manejo de autenticación, autorización por roles, control de sesiones concurrentes y protección CSRF.
- Spring Data JPA / Hibernate: capa de persistencia que mapea las entidades Java a tablas de MySQL y genera las consultas SQL automáticamente.
- Maven: herramienta de construcción y gestión de dependencias del proyecto.

**Frontend**
- Thymeleaf: motor de plantillas del lado del servidor que genera el HTML dinámico e integra expresiones de Spring Security en las vistas.
- Thymeleaf Extras Security: permite usar expresiones como hasRole() directamente en las plantillas HTML para mostrar u ocultar elementos según el rol.
- HTML5 / CSS3: estructura y estilo de las páginas.

**Base de datos y herramientas de datos**
- MySQL 8.x: sistema gestor de base de datos relacional donde se almacena toda la información del sistema.
- DBeaver: herramienta de administración visual utilizada para diseñar el esquema, inspeccionar tablas y ejecutar consultas durante el desarrollo.
- mysql-connector-j: conector JDBC oficial de MySQL para Java.

**Entorno de desarrollo**
- Eclipse IDE / IntelliJ IDEA: entornos de desarrollo integrado para escribir, compilar y depurar el código Java.
- Spring Boot DevTools: reinicio automático del servidor al detectar cambios en el código durante el desarrollo.
- Git + GitHub: control de versiones y repositorio remoto del proyecto.
- Postman: pruebas de los endpoints AJAX del sistema (médicos por especialidad y horas disponibles).

# Flujo del proyecto
**Arquitectura general (MVC en capas)**
Cada solicitud HTTP recorre las siguientes capas en orden:

- **Navegador:** el usuario realiza una acción (abrir una página, enviar un formulario, hacer clic en un botón).
- **Spring Security:** intercepta la solicitud antes de que llegue al controlador. Si el usuario no está autenticado, lo redirige al login. Si no tiene el rol necesario para esa ruta, devuelve acceso denegado.
- **Controlador:** recibe la solicitud, extrae los parámetros, llama al servicio correspondiente y decide qué vista o respuesta devolver.
- **Servicio:** contiene la lógica de negocio (validaciones, transformaciones, orquestación de operaciones).
- **Repositorio:** accede a la base de datos mediante Spring Data JPA, ejecutando las consultas necesarias sobre MySQL.
- **Thymeleaf:** recibe los datos del controlador y genera el HTML final que se envía de vuelta al navegador.

**Flujo del Paciente**
- Accede a /auth/login e ingresa con su correo y contraseña. Si no tiene cuenta, se registra en /auth/registro y el sistema le asigna automáticamente el rol ROLE_PACIENTE con la contraseña cifrada.
- Tras el login, llega al dashboard (/dashboard) donde ve el total de sus citas y lecturas biométricas registradas.
- Desde /citas visualiza todas sus citas ordenadas por fecha.
- Para agendar una nueva cita accede a /citas/nueva. Primero selecciona una especialidad médica. El sistema hace una llamada AJAX a /citas/medicos-por-especialidad y carga únicamente los médicos activos de esa especialidad.
- Al seleccionar un médico y una fecha, el sistema hace otra llamada AJAX a /citas/horas-disponibles. Este endpoint toma el horario del médico, genera slots de una hora y descarta los que ya tienen cita registrada, devolviendo solo las horas libres.
- Al confirmar, el sistema valida que la fecha sea futura y guarda la cita en la base de datos.
- El paciente puede editar o cancelar sus citas pendientes desde la misma vista /citas.

**Flujo del Médico**
- Inicia sesión con su correo. Su cuenta en la tabla usuarios (ROLE_MEDICO) está vinculada por correo a un registro en la tabla medicos, que contiene su especialidad, teléfono y horario de atención.
- En el dashboard ve el total de citas asignadas, cuántas están pendientes y cuántas ya fueron atendidas.
- En /citas solo ve las citas que le corresponden a él. El sistema filtra automáticamente las citas cuyo médico tenga el mismo correo que el usuario autenticado.
- Al atender a un paciente, hace clic en 'Terminar cita', lo que actualiza el campo tomada a true en la base de datos.
- Para registrar el historial clínico de un paciente, accede a /historial, selecciona el paciente desde un listado y abre el formulario de nueva consulta.
- En el formulario puede registrar simultáneamente: presión arterial, frecuencia cardíaca, temperatura, glucosa, saturación de oxígeno, peso y talla, cada uno con su propia nota clínica y una nota general de la consulta.
- El sistema genera un idSesion único y lo asigna a todas las lecturas de esa consulta, de modo que quedan agrupadas como una sola sesión en el historial.

**Flujo del Administrador**
- Tiene acceso global al sistema. En el dashboard ve estadísticas generales: total de usuarios, citas registradas, médicos activos y total de pacientes.
- Desde /admin/usuarios gestiona todas las cuentas: puede crear usuarios con cualquier rol, activar o desactivar cuentas (sin eliminarlas, lo que bloquea el acceso) y eliminar usuarios. No puede eliminarse a sí mismo.
- Al crear un usuario con rol ROLE_MEDICO, el sistema crea automáticamente también su registro en la tabla medicos con especialidad, teléfono y horario.
- Desde /admin/medicos puede crear, editar (especialidad, horario, teléfono) y activar o desactivar médicos directamente sobre la tabla medicos.
- Puede ver el historial clínico de cualquier paciente del sistema navegando a /historial?pacienteId={id}.

**Agrupación del historial por sesión**
- Cada vez que un médico registra una consulta, el sistema calcula el siguiente idSesion (el máximo existente + 1).
- Todas las lecturas biométricas de esa consulta se guardan con ese mismo idSesion.
- En la vista del historial, el sistema consulta los idSesion distintos del paciente (ordenados del más reciente al más antiguo) y toma una lectura representativa de cada sesión para mostrar la fecha y el médico.
- El historial se presenta como un listado de consultas (una fila por sesión). Al hacer clic en una consulta, se muestran todas las lecturas de esa sesión con sus valores, unidades y notas individuales.

**Endpoints AJAX internos**
El sistema expone dos endpoints que devuelven JSON (no HTML), usados por el formulario de agendamiento:
- GET /citas/medicos-por-especialidad?especialidad={valor}: devuelve la lista de médicos activos de la especialidad seleccionada. Se invoca cuando el paciente elige una especialidad.
- GET /citas/horas-disponibles?medicoId={id}&fecha={fecha}: devuelve las horas libres del médico en esa fecha. Compara el horario del médico con las citas ya registradas y devuelve solo los slots disponibles.

# Estructura del proyecto
src/main/java/

- controlador/ - Controladores Spring MVC: AdminControlador, AuthControlador, CitaControlador, DashboardControlador, HistorialControlador, InicioControlador.
- modelo/ - Entidades JPA: Usuario, Medico, Cita, LecturaBiometrica.
- repositorio/ - Interfaces JPA Repository: UsuarioRepositorio, MedicoRepositorio, CitaRepositorio, LecturaBiometricaRepositorio.
- servicio/ - Lógica de negocio: UsuarioServicio, MedicoServicio, CitaServicio, LecturaBiometricaServicio, IUsuarioServicio.
- seguridad/ - Configuración de seguridad: SecurityConfig, UserDetailsServiceImpl, CurrentUriInterceptor, WebConfig.
- uts/edu/java/proyecto/ - Clase principal ConsultasmedicasApplication.
src/main/resources/
- templates/ - Plantillas Thymeleaf organizadas en subcarpetas: auth/, admin/, citas/, historial/ y dashboard.html.
- application.properties - Configuración de base de datos, JPA y servidor.

