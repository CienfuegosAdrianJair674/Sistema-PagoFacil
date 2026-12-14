# PagoFácil Servicios (RA4)

Sistema de pago de servicios del hogar (luz, agua, internet, paquetes e impuestos), construido con **arquitectura en capas, MVC y microservicios**, aplicando patrones de diseño.

- **Universidad:** Universidad Señor de Sipán
- **Curso:** Patrones de diseño de software y arquitectura (ciclo V)
- **Resultado de aprendizaje:** RA4, solución informática completa con patrones de arquitectura en capas, MVC y microservicios
- **ODS:** 9, industria, innovación e infraestructura

## Arquitectura

El sistema se compone de cinco proyectos independientes. Tres son servicios de negocio, y dos son de infraestructura (registro de servicios y puerta de entrada). Cada servicio de negocio tiene su propia base de datos MySQL.

```mermaid
flowchart LR
    U["Navegador / Postman"] --> G["gateway :9000"]
    U --> O
    G -->|"/api/ordenes"| O["ordenes :8080<br/>pantalla web (MVC) + API REST"]
    G -->|"/api/servicios"| C["catalogo :8081"]
    G -->|"/api/cobros"| P["pasarela :8082"]
    O -->|"GET /servicios"| C
    O -->|"POST /cobros"| P
    O --> DB1[("MySQL<br/>pagofacil_ordenes")]
    C --> DB2[("MySQL<br/>pagofacil_catalogo")]
    P --> DB3[("MySQL<br/>pagofacil_pasarela")]
    D["discovery :8761<br/>Eureka"]
    O -.->|"registro"| D
    C -.->|"registro"| D
    P -.->|"registro"| D
    G -.->|"consulta"| D
```

| Proyecto | Puerto | Responsabilidad |
|---|---|---|
| `gateway` | 9000 | Puerta de entrada a las API. Reenvía cada petición al servicio que corresponde. |
| `ordenes` | 8080 | Gestiona las órdenes de pago: carrito, condiciones, estados, recibo y pantalla web. Consulta al catálogo y cobra a través de la pasarela. |
| `catalogo` | 8081 | Lista los servicios que se pueden pagar. |
| `pasarela` | 8082 | Procesa el cobro según el medio de pago (tarjeta, billetera o pasarela externa) y guarda su historial. |
| `discovery` | 8761 | Servidor Eureka: registro donde los servicios se encuentran por nombre. |

### Arquitectura en capas
Cada servicio de negocio separa su código en capas. La dependencia va siempre en una sola dirección:

`controller` → `service` → `repository`

- **controller:** recibe las peticiones HTTP y responde. No contiene lógica de negocio.
- **service:** contiene la lógica de negocio.
- **repository** y **entity:** guardan y buscan los datos en MySQL.
- **dto:** objetos que viajan entre capas y hacia el exterior, para no exponer el modelo interno.
- **model:** el dominio (entidades de negocio y patrones de diseño).
- **client** (solo en `ordenes`): llamadas HTTP a los otros servicios.

### MVC (servicio `ordenes`)
- **Vista:** plantillas Thymeleaf en `ordenes/src/main/resources/templates`, con la hoja de estilos en `static/estilos.css`.
- **Controlador:** `OrdenWebController`, que recibe cada evento (crear orden, agregar servicio, confirmar, pagar...).
- **Modelo:** `OrdenService` y el dominio (orden, carrito, estados, recibo).

La pantalla de una orden muestra un recibo con un sello que refleja el estado de la orden (Borrador, Confirmada, Pagada, Rechazada o Anulada).

### Comunicación entre servicios
`ordenes` se comunica con `catalogo` y `pasarela` por HTTP/REST (RestClient). Los encuentra **por nombre** con Eureka, no por dirección fija. Cada llamada tiene tiempo máximo de espera de 2 s para conectar y 3 s para leer. Si otro servicio no responde, `ordenes` devuelve **503** y la orden se mantiene en su estado anterior, sin quedar a medias.

### Persistencia
Cada servicio tiene su propia base de datos MySQL, que se crea sola la primera vez que arranca:

| Servicio | Base de datos |
|---|---|
| `catalogo` | `pagofacil_catalogo` |
| `pasarela` | `pagofacil_pasarela` |
| `ordenes` | `pagofacil_ordenes` |

Ningún servicio accede a la base de otro: para obtener datos ajenos usa su API. Al reiniciar `ordenes`, se recuperan desde la base el número del último recibo y las estadísticas de pagos.

## Patrones de diseño aplicados y justificación

| Patrón | Dónde | Por qué se usa |
|---|---|---|
| **Composite** | `catalogo` (servicios y paquetes) y `ordenes` (el carrito) | Un servicio simple y un paquete de servicios se tratan igual al calcular el monto. |
| **Factory Method** | `pasarela` (`FabricaTarjeta`, `FabricaBilletera`) | La creación de cada procesador de pago queda en su fábrica. |
| **Adapter** | `pasarela` (`AdaptadorPasarela`) | Adapta la pasarela externa, que tiene otra interfaz, a la que usa el sistema. |
| **Strategy** | `pasarela` (`EstrategiaPago`) | El medio de pago se elige y se cambia sin tocar el resto del código. |
| **Decorator** | `ordenes` (`DescuentoPuntualidad`, `RecargoMora`) | Agrega descuento o recargo a un servicio sin modificar su clase. |
| **Singleton** | `ordenes` (`ConfiguracionSistema`) | Una única configuración compartida (moneda, tasa de mora, descuento). |
| **Builder** | `ordenes` (`ReciboBuilder`, `ReciboDirector`) | El recibo se arma paso a paso y se valida antes de crearse. |
| **State** | `ordenes` (`EstadoOrden` y sus estados) | Lo que se puede hacer con una orden depende de su estado. |
| **Observer** | `ordenes` (`RegistroActividad`, `NotificadorCliente`, `EstadisticasRecaudacion`) | Registro de actividad, notificaciones y estadísticas reaccionan a los cambios sin acoplarse a la orden. |

Otros principios y patrones aplicados:
- **Inversión de dependencias (SOLID):** la orden depende de la interfaz `ProcesadorCobro`, y la implementación que llama por HTTP (`PasarelaClient`) vive en otra capa.
- **Repository y DTO:** separan el acceso a datos y los datos que se exponen.
- **Service Discovery y API Gateway:** Eureka y Spring Cloud Gateway.

## Requisitos

- JDK 21
- Un servidor MySQL en el puerto 3306 (por ejemplo, XAMPP o MySQL Server)
- Postman (opcional, para las pruebas)

No hace falta instalar Maven: cada proyecto incluye el Maven Wrapper.

### Configuración de la base de datos
Cada servicio de negocio tiene en su `src/main/resources/application.properties` el usuario y la contraseña de MySQL. Por defecto:

```
spring.datasource.username=root
spring.datasource.password=
```

## Cómo ejecutar

Se ejecutan los cinco proyectos, cada uno por separado, **en este orden**:

1. `discovery`
2. `catalogo`
3. `pasarela`
4. `ordenes`
5. `gateway`

En una terminal por proyecto, dentro de su carpeta:

```
cd discovery
./mvnw spring-boot:run
```

En Windows se usa `mvnw.cmd spring-boot:run`. También se puede ejecutar la clase `*Application` de cada proyecto desde el IDE.

Espera unos 30 segundos después de arrancar para que Eureka muestre los servicios registrados.

### Direcciones

| Qué | URL |
|---|---|
| Pantalla web | http://localhost:8080 |
| Panel de Eureka | http://localhost:8761 |
| API por el gateway | http://localhost:9000/api |
| Swagger de órdenes | http://localhost:8080/swagger-ui/index.html |
| Swagger de catálogo | http://localhost:8081/swagger-ui/index.html |
| Swagger de pasarela | http://localhost:8082/swagger-ui/index.html |

## API principal

Las rutas de la tabla son las de cada servicio. Por el gateway llevan el prefijo `/api` y la primera parte indica el servicio: `/api/servicios/...`, `/api/cobros/...` y `/api/ordenes/...`.

| Servicio | Método y ruta | Qué hace |
|---|---|---|
| catalogo | `GET /servicios` | Lista los servicios. |
| catalogo | `GET /servicios/{id}` | Busca un servicio (404 si no existe). |
| pasarela | `POST /cobros` | Procesa un cobro (400 si los datos no son válidos). |
| pasarela | `GET /cobros` | Historial de cobros. |
| ordenes | `POST /ordenes` | Crea una orden. |
| ordenes | `POST /ordenes/{id}/servicios` | Agrega un servicio del catálogo. |
| ordenes | `DELETE /ordenes/{id}/servicios/{posicion}` | Quita un servicio de la orden. |
| ordenes | `PUT /ordenes/{id}/condicion` | Cambia la condición (NINGUNA, PUNTUAL o MORA). |
| ordenes | `PUT /ordenes/{id}/medio-pago` | Cambia el medio de pago. |
| ordenes | `POST /ordenes/{id}/confirmar` | Confirma la orden. |
| ordenes | `POST /ordenes/{id}/pagar` | Paga la orden a través de la pasarela. |
| ordenes | `POST /ordenes/{id}/editar` y `/anular` | Vuelve a Borrador o anula la orden. |
| ordenes | `GET /ordenes`, `/ordenes/{id}`, `/ordenes/{id}/actividad`, `/ordenes/estadisticas` | Consultas. |

La documentación completa de cada servicio está en su Swagger. Códigos de respuesta: 200 y 201 para éxito, 400 para datos inválidos, 404 para recursos inexistentes, 409 para operaciones que el estado de la orden no permite, y 503 cuando otro servicio no responde.

## Pruebas

En la carpeta `postman` está la colección `PagoFacil-RA4.postman_collection.json`, con 30 peticiones y sus verificaciones automáticas. Para usarla:

1. Importarla en Postman.
2. Con los cinco proyectos corriendo, ejecutar **Run collection**.

Cubre el flujo de pago normal, el rechazo con reintento, los errores (400, 404 y 409) y las consultas.

### Probar por el gateway
Por defecto la colección llama directo a cada servicio. Para ejecutarla por el gateway, en las **variables de la colección** cambia el *Current value* de estas tres a `http://localhost:9000/api` (sin barra final):

- `catalogo_url`
- `pasarela_url`
- `ordenes_url`

## Estructura del repositorio

```
Sistema-PagoFacil/
├── catalogo/    servicio de catálogo
├── pasarela/    servicio de pasarela de pagos
├── ordenes/     servicio de órdenes y pantalla web
├── discovery/   servidor de registro (Eureka)
├── gateway/     puerta de entrada (Spring Cloud Gateway)
└── postman/     colección de pruebas
```

## Tecnologías

Java 21, Spring Boot 4.2, Spring Data JPA (Hibernate), MySQL, Thymeleaf, Spring Cloud 2026.0 (Eureka y Gateway), springdoc-openapi (Swagger), Maven, Postman, Git y GitHub.

## Control de versiones

Se trabaja con **GitHub Flow**: la rama `main` está siempre estable y cada avance se desarrolla en una rama `feature/...` que se integra mediante Pull Request.

## Decisiones y límites

- **Microservicios con un equipo pequeño:** la sesión 15 del curso advierte que los microservicios no son lo más conveniente para equipos de menos de 5 personas. Se usaron porque el resultado de aprendizaje lo exige, con un alcance controlado de tres servicios de negocio.
- **Sin autenticación:** el sistema no incluye autenticación ni autorización. Es una mejora pendiente (por ejemplo, Spring Security con tokens validados en el gateway).
- **Credenciales en la configuración:** el usuario y la contraseña de MySQL están en los `application.properties`. En un entorno real deben pasarse como variables de entorno.
- **Una instancia por servicio:** cada servicio y el servidor Eureka corren en una sola instancia.