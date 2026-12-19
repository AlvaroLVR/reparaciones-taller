# Taller Móvil — Sistema de Gestión de Reparaciones (Proyecto de Estudio)

Aplicación full-stack para gestionar el flujo operativo de un taller de reparación de dispositivos electrónicos: recepción de equipos, registro de clientes recurrentes, control de presupuestos/señas y validación de entregas.

> **Nota sobre la autoría y propósito de este repositorio:**  
> Este proyecto fue desarrollado de forma guiada con asistencia de **Inteligencia Artificial (Gemini)** como material práctico de aprendizaje y referencia arquitectónica.  
> **¿Cómo se dividió el trabajo?** La IA diseñó la arquitectura en capas, generó el código base del backend en Spring Boot y el prototipo del frontend en JavaScript vanilla; por mi parte ejecuté el modelado y despliegue de la base de datos en MySQL, configuré el entorno en IntelliJ IDEA, depuré errores de compilación/ejecución y realicé las pruebas funcionales end-to-end.  
> El objetivo de mantener este código documentado es **desmenuzar cómo viajan los datos entre capas** para luego migrar la interfaz a **ReactJS** y construir un proyecto equivalente 100% desde cero por cuenta propia.

---

## Stack Tecnológico

* **Base de Datos:** MySQL 8.0 (`phone_repair_shop`, charset `utf8mb4`)
* **Backend:** Java 17 + Spring Boot 4.2.1 (Spring Web, Spring Data JPA / Hibernate, Jakarta Validation)
* **Frontend (Prototipo v1):** HTML5, CSS3 y JavaScript Vanilla (`fetch` API)
* **Herramientas:** IntelliJ IDEA, MySQL Workbench, Maven

---

## Arquitectura y Flujo de Datos

El backend sigue una arquitectura en capas desacoplada donde cada petición HTTP recorre el siguiente circuito:

```text
Frontend (fetch JSON)
   └──► Controller  (Expone rutas REST y valida formato de entrada)
           └──► Service     (Aplica reglas de negocio y transacciones @Transactional)
                   └──► Repository  (Consultas SQL / JPQL con Spring Data JPA)
                           └──► Entity      (Mapeo objeto-relacional contra MySQL)
```

### Estructura de paquetes (`com.taller.phone_repair_api`)

* **`entity/`**: Mapeo de las tablas `CLIENT`, `DEVICE` y `REPAIR_ORDER`, junto con el `enum OrderState` y su `AttributeConverter` para traducir los estados entre Java y MySQL.
* **`repository/`**: Interfaces `JpaRepository` (`ClientRepository`, `DeviceRepository`, `RepairOrderRepository`) con búsqueda dinámica por estado y texto libre (cliente, teléfono, marca o modelo).
* **`dto/`**: `Java records` inmutables (`CreateOrderRequest`, `UpdateOrderStateRequest`, `UpdatePaymentRequest`, `OrderResponse`, `ClientWithDevicesResponse`, `DeviceSummaryDto`) para desacoplar la API pública de las entidades internas.
* **`service/`**: Lógica transaccional (`ClientService` y `RepairOrderService`).
* **`exception/`**: Manejo centralizado de errores (`@RestControllerAdvice`) que traduce excepciones de negocio a respuestas JSON limpias (`400 Bad Request` y `404 Not Found`).
* **`controller/`**: Controladores REST (`ClientController` y `RepairOrderController`) con soporte CORS habilitado.

---

## Modelo de Datos y Reglas de Negocio

1. **Clientes recurrentes (`CLIENT`):** Identificados por número de teléfono (`TELEPHONE` único). Al ingresar una orden nueva con un teléfono ya registrado, el sistema reutiliza el cliente y permite seleccionar alguno de sus equipos previos o asociarle uno nuevo.
2. **Equipos (`DEVICE`):** Relación `1:N` con cliente y control de unicidad opcional por `IMEI`.
3. **Órdenes y saldo automático (`REPAIR_ORDER`):**
   * Ciclo de estados: `Recibido` → `En reparación` → `Listo` → `Entregado`.
   * La columna `BALANCE_DUE` es una columna generada en MySQL (`GENERATED ALWAYS AS (BUDGET - AMOUNT_PAID)`). Tras guardar o actualizar pagos, el servicio ejecuta `entityManager.refresh()` para devolver el saldo recalculado por el motor de base de datos.
   * **Bloqueo de entrega con deuda:** No se permite cambiar una orden a `Entregado` si no tiene presupuesto definido o si `amountPaid < budget`. Al completar el pago y entregar, se registra automáticamente `dateDelivery`.
   * **Control de sobrepago:** El monto abonado nunca puede superar el presupuesto asignado.

---

## Endpoints de la API (`http://localhost:8080`)

| Método | Ruta | Descripción |
| :--- | :--- | :--- |
| `GET` | `/api/orders?state=&q=` | Lista órdenes con filtro opcional por estado y búsqueda rápida. |
| `GET` | `/api/orders/{id}` | Obtiene el detalle de una orden por su ID. |
| `POST` | `/api/orders` | Crea una orden (reutilizando o creando cliente y equipo en una sola transacción). |
| `PATCH` | `/api/orders/{id}/state` | Actualiza el estado de la orden validando saldo pendiente antes de entregar. |
| `PATCH` | `/api/orders/{id}/payment` | Actualiza el presupuesto y/o suma un abono adicional. |
| `GET` | `/api/clients/by-phone/{telephone}` | Busca un cliente por teléfono junto con su historial de equipos. |

---

## Cómo ejecutarlo en local

1. **Base de datos:** Ejecutar el script SQL de creación del esquema `phone_repair_shop` en MySQL Workbench y asegurarse de contar con el usuario configurado en `src/main/resources/application.properties` (`taller_api` en `localhost:3306`).
2. **Backend:** Abrir la carpeta `phone-repair-api` en IntelliJ IDEA, verificar JDK 17 y ejecutar `PhoneRepairApiApplication` (levanta en `http://localhost:8080`).
3. **Frontend:** Abrir `frontend/index.html` en el navegador.

---

## Próximos pasos de práctica (Roadmap de aprendizaje)

* [ ] Analizar el flujo completo de creación de orden (`POST /api/orders`) siguiendo las llamadas desde `RepairOrderController` hasta `RepairOrderRepository`.
* [ ] Agregar un campo nuevo de punta a punta (ej. técnico asignado o notas internas) modificando tabla, entidad, DTO, servicio y vista.
* [ ] Reemplazar la carpeta `frontend/` por una aplicación hecha en **ReactJS** consumiendo esta misma API REST.
* [ ] Construir un segundo proyecto similar desde cero sin asistencia para publicarlo como trabajo autónomo.
