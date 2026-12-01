# PD4 – Feria del Libro: Stands, Editoriales y Reservaciones (MVC + BD CRUD + Excepciones)

Aplicación Java que implementa operaciones **CRUD** completas sobre una base de datos **MySQL** mediante **JDBC**, estructurada bajo el patrón arquitectónico **Modelo-Vista-Controlador (MVC)**, una **capa de acceso a datos** desacoplada y manejo explícito de **excepciones personalizadas**.

> **Video explicativo (máx. 5 min):** [PENDIENTE_DE_AGREGAR_URL_DEL_VIDEO](https://ejemplo.com/video-pd4) *(Asegurar permisos públicos o institucionales antes de entregar)*

---

## 1. Documentación de lo implementado

La aplicación gestiona el dominio de una **Feria del Libro**, administrando el catálogo de **Stands**, las **Editoriales** participantes y las **Reservaciones** que vinculan a ambos.

### Arquitectura por Capas (`com.pd4.standsapp`)

```
stands-mvc/
├── docker-compose.yml        # Contenedor MySQL 8.4 con carga automática de schema.sql
├── pom.xml                   # Configuración Maven (Java 17 + mysql-connector-j 8.4.0)
├── sql/schema.sql            # DDL de tablas y datos semilla
└── src/main/java/com/pd4/standsapp/
    ├── Main.java             # Punto de entrada: prueba conexión, ejecuta CRUD y valida excepciones
    ├── model/                # Entidades de dominio (POJOs): Stand, Editorial, Reservacion, Mensaje
    ├── view/                 # Capa de presentación: ConsolaView
    ├── controller/           # Reglas de negocio y orquestación: StandController, EditorialController, ReservacionController
    ├── db/                   # Capa de persistencia JDBC: ConexionBD, CrudDAO, StandDAO, EditorialDAO, ReservacionDAO
    └── exception/            # Jerarquía de excepciones: PersistenciaException, EntidadNoEncontradaException, ReglaNegocioException
```

---

## 2. Diagrama Entidad-Relación (Stands, Editorial y Reservación)

```mermaid
erDiagram
    EDITORIAL ||--o{ RESERVACION : "realiza (1:N)"
    STAND     ||--o{ RESERVACION : "es reservado en (1:N)"

    EDITORIAL {
        int id PK "AUTO_INCREMENT"
        varchar nombre "NOT NULL"
        varchar pais "NOT NULL"
        varchar email "NULL"
    }
    STAND {
        int id PK "AUTO_INCREMENT"
        varchar numero UK "NOT NULL, UNIQUE"
        varchar ubicacion "NOT NULL"
        decimal tamano_m2 "NOT NULL"
        decimal precio "NOT NULL"
    }
    RESERVACION {
        int id PK "AUTO_INCREMENT"
        int stand_id FK "REFERENCES stand(id)"
        int editorial_id FK "REFERENCES editorial(id)"
        date fecha_reserva "NOT NULL"
        varchar estado "DEFAULT PENDIENTE"
    }
```

---

## 3. Diagrama de Clases (Separación de Conexiones y Operaciones BD)

En la capa `db`, la responsabilidad de **conexión** está aislada en `ConexionBD` (fábrica estática de objetos `java.sql.Connection`), mientras que las **operaciones de persistencia** residen en los DAOs (`StandDAO`, `EditorialDAO`, `ReservacionDAO`), los cuales implementan el contrato genérico `CrudDAO<T>`.

```mermaid
classDiagram
    direction TB

    class Main {
        +main(String[] args)$ void
    }

    class ConsolaView {
        +mostrarSeccion(String titulo) void
        +mostrarMensaje(Mensaje mensaje) void
        +mostrarLista(String titulo, List~T~ elementos) void
        +mostrarDato(String etiqueta, Object valor) void
    }

    class StandController {
        -StandDAO standDAO
        -ReservacionDAO reservacionDAO
        +registrarStand(...) Stand
        +obtenerStandPorId(int id) Stand
        +listarStands() List~Stand~
        +actualizarStand(...) void
        +eliminarStand(int id) void
        +listarPorPrecio() List~Stand~
        +ingresoPotencial() BigDecimal
    }

    class EditorialController {
        -EditorialDAO editorialDAO
        -ReservacionDAO reservacionDAO
        +registrarEditorial(...) Editorial
        +obtenerEditorialPorId(int id) Editorial
        +listarEditoriales() List~Editorial~
        +actualizarEditorial(...) void
        +eliminarEditorial(int id) void
        +listarPorPais(String pais) List~Editorial~
    }

    class ReservacionController {
        -ReservacionDAO reservacionDAO
        -StandDAO standDAO
        -EditorialDAO editorialDAO
        +registrarReservacion(...) Reservacion
        +obtenerReservacionPorId(int id) Reservacion
        +listarReservaciones() List~Reservacion~
        +actualizarEstadoReservacion(int id, String estado) void
        +eliminarReservacion(int id) void
        +listarConfirmadas() List~Reservacion~
        +contarPorEstado(String estado) long
    }

    class ConexionBD {
        -String URL$
        -String USER$
        -String PASSWORD$
        +getConexion()$ Connection
        +probarConexion()$ boolean
        +getUrl()$ String
    }

    class CrudDAO~T~ {
        <<interface>>
        +crear(T entidad) T
        +buscarPorId(int id) T
        +listarTodos() List~T~
        +actualizar(T entidad) void
        +eliminar(int id) void
    }

    class StandDAO {
        +crear(Stand) Stand
        +buscarPorId(int) Stand
        +listarTodos() List~Stand~
        +actualizar(Stand) void
        +eliminar(int) void
    }

    class EditorialDAO {
        +crear(Editorial) Editorial
        +buscarPorId(int) Editorial
        +listarTodos() List~Editorial~
        +actualizar(Editorial) void
        +eliminar(int) void
    }

    class ReservacionDAO {
        +crear(Reservacion) Reservacion
        +buscarPorId(int) Reservacion
        +listarTodos() List~Reservacion~
        +actualizar(Reservacion) void
        +eliminar(int) void
        +existeReservacionActivaParaStand(int) boolean
        +tieneReservacionesAsociadas(String, int) boolean
    }

    class Stand {
        -int id
        -String numero
        -String ubicacion
        -BigDecimal tamanoM2
        -BigDecimal precio
    }

    class Editorial {
        -int id
        -String nombre
        -String pais
        -String email
    }

    class Reservacion {
        -int id
        -int standId
        -int editorialId
        -LocalDate fechaReserva
        -String estado
        -String standNumero
        -String editorialNombre
    }

    class PersistenciaException {
        -String operacion
        -String entidad
    }
    class EntidadNoEncontradaException {
        -String entidad
        -int idBuscado
    }
    class ReglaNegocioException {
        -String reglaViolada
        -String detalle
    }

    Main --> ConsolaView
    Main --> StandController
    Main --> EditorialController
    Main --> ReservacionController
    Main --> ConexionBD

    StandController --> StandDAO
    StandController --> ReservacionDAO
    EditorialController --> EditorialDAO
    EditorialController --> ReservacionDAO
    ReservacionController --> ReservacionDAO
    ReservacionController --> StandDAO
    ReservacionController --> EditorialDAO

    CrudDAO <|.. StandDAO
    CrudDAO <|.. EditorialDAO
    CrudDAO <|.. ReservacionDAO

    StandDAO --> ConexionBD : solicita Connection
    EditorialDAO --> ConexionBD : solicita Connection
    ReservacionDAO --> ConexionBD : solicita Connection

    StandDAO ..> Stand
    EditorialDAO ..> Editorial
    ReservacionDAO ..> Reservacion

    StandDAO ..> PersistenciaException : lanza
    EditorialDAO ..> EntidadNoEncontradaException : lanza
    StandController ..> ReglaNegocioException : lanza
```

---

## 4. Estrategia para la División de las Operaciones CRUD por Entidad

Para evitar el acoplamiento de SQL en la lógica de negocio y respetar el Principio de Responsabilidad Única (SRP), las operaciones CRUD se dividen en **dos niveles** y **tres grupos de entidades**:

### A. División Horizontal (por Capa Arquitectónica)
1. **Nivel de Controlador (`controller/`):** Recibe peticiones desde `Main`, valida reglas de dominio (campos vacíos, valores positivos, integridad referencial antes de borrar y disponibilidad de stand antes de reservar) y coordina a uno o varios DAOs.
2. **Nivel de Acceso a Datos (`db/`):** Cada entidad cuenta con su propia clase DAO que implementa la interfaz paramétrica `CrudDAO<T>` utilizando `PreparedStatement` (prevención de inyección SQL) y bloques `try-with-resources` (cierre automático de `Connection`, `PreparedStatement` y `ResultSet`).

### B. División Vertical (por Naturaleza de la Entidad)
* **Entidades Independientes (`Stand` -> `StandDAO`, `Editorial` -> `EditorialDAO`):**
  * **Create (`crear`):** Inserta el registro y recupera la llave primaria autogenerada mediante `Statement.RETURN_GENERATED_KEYS`.
  * **Read (`buscarPorId`, `listarTodos`):** Consulta directa sobre su propia tabla (`stand` o `editorial`).
  * **Update (`actualizar`):** Modifica atributos propios (`numero`, `ubicacion`, `tamano_m2`, `precio` en Stand; `nombre`, `pais`, `email` en Editorial) filtrando por `id`.
  * **Delete (`eliminar`):** Antes de ejecutar el `DELETE` en el DAO, el controlador consulta `ReservacionDAO.tieneReservacionesAsociadas(...)` para evitar errores de clave foránea si existen reservaciones vinculadas.
* **Entidad Asociativa / Dependiente (`Reservacion` -> `ReservacionDAO`):**
  * **Create (`crear`):** Requiere validación previa en `ReservacionController` invocando `StandDAO.buscarPorId()` y `EditorialDAO.buscarPorId()` para garantizar que ambos padres existan, además de `existeReservacionActivaParaStand()` para impedir traslapes.
  * **Read (`buscarPorId`, `listarTodos`):** Ejecuta consultas con `INNER JOIN` hacia `stand` y `editorial` para hidratar tanto los IDs foráneos como los datos descriptivos (`stand_numero` y `editorial_nombre`).
  * **Update (`actualizar`):** Permite transicionar el ciclo de vida del estado (`PENDIENTE` -> `CONFIRMADA` / `CANCELADA`).
  * **Delete (`eliminar`):** Puede eliminarse directamente al ser una entidad hoja (no tiene tablas dependientes).

---

## 5. Manejo de Excepciones del Paquete

Todas las excepciones verificadas (*checked exceptions*) del sistema se encuentran centralizadas en el paquete **`com.pd4.standsapp.exception`**.

| Clase de Excepción | Paquete / Ubicación | Clases que la disparan | Argumentos del Constructor | Propósito |
| :--- | :--- | :--- | :--- | :--- |
| **`PersistenciaException`** | `com.pd4.standsapp.exception` | `StandDAO`, `EditorialDAO`, `ReservacionDAO` (capa `db`) | `(String operacion, String entidad, String mensaje, Throwable causa)` | Encapsula fallos técnicos de `SQLException` (caída de red, credenciales inválidas, violación de restricción `UNIQUE` o `FK`) preservando la causa original. |
| **`EntidadNoEncontradaException`** | `com.pd4.standsapp.exception` | `StandDAO`, `EditorialDAO`, `ReservacionDAO` (en `buscarPorId`, `actualizar`, `eliminar`) | `(String entidad, int idBuscado)` | Se dispara cuando `ResultSet` viene vacío o `executeUpdate()` retorna `0` filas afectadas para el ID solicitado. |
| **`ReglaNegocioException`** | `com.pd4.standsapp.exception` | `StandController`, `EditorialController`, `ReservacionController` (capa `controller`) | `(String reglaViolada, String detalle)` | Protege las invariantes del dominio: datos nulos, precios/tamaños <= 0, correos sin `@`, estados inválidos, stands ya ocupados o intentos de borrar padres con reservaciones activas. |

---

## 6. Cómo ejecutar el proyecto

### Requisitos
* **Java 17** o superior
* **Maven 3.8+**
* **Docker** (o una instancia local de MySQL 8+ ejecutando `sql/schema.sql`)

### Pasos
```bash
# 1. Levantar la base de datos MySQL en Docker
docker compose up -d

# 2. Esperar ~15 segundos a que inicialice schema.sql, luego compilar y ejecutar Main
mvn compile exec:java
```
