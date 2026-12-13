# Sistema de Inventarios — Backend

Backend para la gestión de activos fijos por responsable de la Facultad de Ingeniería
(División de Servicios Logísticos, UdeA). Toda la información entra y sale en los
formatos Excel oficiales: el inventario («Control de Bienes»), el traslado y el reintegro.

## Flujo de negocio

El sistema implementa este flujo de extremo a extremo:

1. Un responsable (p. ej. Víctor) sube su «Control de Bienes» en Excel.
2. El sistema lee el archivo, registra al responsable y sus bienes.
3. Se genera una solicitud de traslado hacia otra persona (p. ej. Rubén) con los bienes a entregar.
4. El documento de traslado se genera en Excel y se envía por correo al destinatario.
5. El responsable destino sube su «Control de Bienes» actualizado, ya con esos bienes.
6. El sistema **cruza automáticamente** los inventarios: si todos los bienes de un
   traslado enviado aparecen en el inventario del destino, el traslado se marca como
   `COMPLETADO` y la propiedad de los bienes se reasigna al nuevo responsable.

El mismo principio aplica al reintegro: se genera el documento Excel de «Solicitud de
Reintegro» listo para enviar a partir de los bienes a cargo de un responsable.

### Cómo se identifican y cruzan los bienes

La clave de negocio de un bien es la combinación **código de activo + número de
inventario** (normalizada, ver `ClaveBien`). Es el dato común y estable entre el Control
de Bienes y los documentos de traslado/reintegro, y es lo que permite el cruce automático.

### Estados

- **Bien**: `ACTIVO` → `EN_TRASLADO` → `TRASLADADO`/`ACTIVO` (reasignado), `REINTEGRADO`, `DADO_DE_BAJA`.
- **Traslado**: `BORRADOR` → `ENVIADO` → `COMPLETADO` (cruce automático), o `ANULADO`.

## Arquitectura

Arquitectura en capas, sin dependencias circulares:

```
controller  → REST + OpenAPI (entrada/salida HTTP, validación)
service     → reglas de negocio y orquestación del flujo
excel       → lectura (ControlBienesReader) y escritura (TrasladoWriter, ReintegroWriter)
repository  → acceso a datos (Spring Data JPA)
domain      → entidades JPA y enums
dto/mapper  → transporte y conversión entidad↔DTO
exception   → jerarquía de errores + manejador global (ApiError)
```

Los índices de fila/columna de cada formato Excel están centralizados en
`excel/ExcelLayout.java`, derivados del análisis de los archivos reales suministrados.

## Endpoints principales

| Método | Ruta                                              | Descripción                                            |
|--------|---------------------------------------------------|--------------------------------------------------------|
| POST   | `/api/v1/inventarios/cargar`                      | Carga/actualiza un Control de Bienes (multipart .xlsx) |
| GET    | `/api/v1/inventarios/responsables/{cedula}/bienes`| Lista los bienes a cargo de un responsable             |
| POST   | `/api/v1/traslados`                               | Crea una solicitud de traslado                         |
| GET    | `/api/v1/traslados`                               | Lista los traslados                                    |
| GET    | `/api/v1/traslados/{id}`                          | Detalle de un traslado                                 |
| GET    | `/api/v1/traslados/{id}/documento`                | Descarga el Excel del traslado                         |
| POST   | `/api/v1/traslados/{id}/enviar`                   | Genera y envía el traslado por correo                  |
| POST   | `/api/v1/reintegros/documento`                    | Genera y descarga el Excel de reintegro                |

Documentación interactiva (Swagger UI): `http://localhost:8080/api/swagger-ui.html`.

## Requisitos

- **JDK 17** (el proyecto fija `java.version=17`; no usar JDK 24 con Spring Boot 3.2).
- Maven Wrapper incluido (`./mvnw`), no requiere Maven global.
- PostgreSQL solo para el perfil de producción; el perfil `dev` usa H2 en memoria.

## Ejecución

Perfil de desarrollo (H2 en memoria, sin correo, sin Postgres):

```bash
# En Windows, exporta JAVA_HOME al JDK 17 antes de ejecutar
./mvnw spring-boot:run
```

La consola H2 queda disponible en `http://localhost:8080/api/h2-console`
(JDBC URL: `jdbc:h2:mem:inventario_dev`).

Pruebas:

```bash
./mvnw test
```

## Configuración

Variables de entorno relevantes (con valores por defecto en `application.yml`):

| Variable           | Descripción                                  | Defecto                  |
|--------------------|----------------------------------------------|--------------------------|
| `SPRING_PROFILES_ACTIVE` | Perfil activo (`dev` / `default`)      | `dev`                    |
| `DB_URL`           | URL JDBC PostgreSQL (perfil prod)            | `localhost:5432/inventario_db` |
| `DB_USERNAME`/`DB_PASSWORD` | Credenciales de base de datos       | —                        |
| `EMAIL_ENABLED`    | Habilita el envío real de correos            | `false`                  |
| `MAIL_USERNAME`/`MAIL_PASSWORD` | Credenciales SMTP               | —                        |
| `EMAIL_FROM`       | Remitente de los correos                     | `no-reply@udea.edu.co`   |

Con `EMAIL_ENABLED=false` el envío se registra en el log pero no se realiza, lo que
permite probar el flujo completo sin un servidor SMTP.

## Notas de seguridad

Esta versión se centra en la lógica de negocio del flujo de inventario y **no incluye
autenticación**. Antes de exponer la API fuera de un entorno controlado debe añadirse
una capa de seguridad (p. ej. Spring Security + LDAP/JWT institucional) y restringir
los endpoints de carga y envío. El esqueleto del proyecto está preparado para
incorporarla sin reestructurar las capas.

## Migraciones de base de datos

El esquema de PostgreSQL se gestiona con Flyway (`src/main/resources/db/migration`).
En `dev` (H2) se usa `ddl-auto: create-drop` y Flyway está deshabilitado. En producción
se usa `ddl-auto: validate` con Flyway activo, de modo que el esquema declarado en SQL es
la fuente de verdad y debe mantenerse consistente con las entidades.
