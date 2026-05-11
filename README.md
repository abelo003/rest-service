# REST Service - E-commerce API

Este proyecto es una API RESTful para una plataforma de comercio electrónico moderna, construida con Spring Boot. Emula el flujo de negocio de un sistema tipo Walmart, incluyendo perfiles de usuario, catálogo de productos, carrito de compras y un proceso de checkout completo.

## ✨ Características Principales

- **Gestión de Perfiles de Usuario**: Creación de usuarios y gestión de direcciones y métodos de pago.
- **Catálogo de Productos**: API para crear y listar productos.
- **Carrito de Compras Dinámico**: Añade múltiples artículos al carrito en una sola petición.
- **Proceso de Checkout Transaccional**: Crea una orden inmutable, calcula el total y limpia el carrito.
- **Integración con Kafka**: Publica un mensaje a un tópico de Kafka cada vez que se completa una orden.
- **Arquitectura en Capas**: Separación clara de responsabilidades (Controlador, Servicio, Repositorio).
- **Contrato de API Basado en DTOs**: Utiliza Java `record`s para una API segura y moderna.
- **Entorno Dockerizado**: Totalmente contenerizado con Docker Compose para un desarrollo consistente.

## 🚀 Stack Tecnológico

- **Lenguaje**: Java 21
- **Framework**: Spring Boot 3+
- **Acceso a Datos**: Spring Data JPA (Hibernate)
- **Base de Datos**: PostgreSQL
- **Mensajería Asíncrona**: Apache Kafka
- **Mapeo de Objetos**: MapStruct
- **Contenerización**: Docker & Docker Compose
- **Build Tool**: Maven

## 🏛️ Arquitectura

El proyecto sigue un conjunto de principios de diseño modernos para asegurar que el código sea mantenible, escalable y eficiente.

- **Arquitectura en Capas**:
  - `Controller`: Expone los endpoints REST. Responsable de la capa HTTP.
  - `Service`: Orquesta la lógica de negocio y las transacciones.
  - `Repository`: Define el acceso a la base de datos usando Spring Data JPA.
- **DTOs (Data Transfer Objects)**: La API nunca expone las entidades de la base de datos. En su lugar, utiliza DTOs implementados como **Java `record`s** para la comunicación.
- **Mapeo con MapStruct**: La conversión entre Entidades y DTOs es automatizada y libre de errores gracias a MapStruct.
- **Optimización de JPA**: Se utilizan consultas personalizadas con `JOIN FETCH` para evitar el problema de N+1 consultas y asegurar un rendimiento óptimo.

## 🏁 Cómo Empezar

### Prerrequisitos

- JDK 21 o superior
- Apache Maven
- Docker y Docker Compose
- Postman (o una herramienta similar para probar APIs)

### Ejecución con Docker (Recomendado)

La forma más sencilla de levantar todo el entorno (aplicación, base de datos y Kafka) es usando el `Makefile` proporcionado.

1.  **Construir y Levantar los Contenedores:**
    Abre una terminal en la raíz del proyecto y ejecuta:
    ```sh
    make up-build
    ```
    Este comando construirá la imagen de la aplicación y levantará todos los servicios definidos en `docker-compose.yml`.

2.  **Detener los Contenedores:**
    Para detener todos los servicios, ejecuta:
    ```sh
    make down
    ```

### Ejecución Local (Alternativa)

Si prefieres no usar Docker para la aplicación, puedes ejecutarla localmente.

1.  **Levantar Servicios Externos**: Asegúrate de tener instancias de PostgreSQL y Kafka corriendo y accesibles desde `localhost`. Puedes levantarlas usando Docker:
    ```sh
    # Inicia solo la base de datos y Kafka
    docker compose up -d postgres kafka zookeeper
    ```
2.  **Ejecutar la Aplicación**: Abre el proyecto en tu IDE (como IntelliJ IDEA) y ejecuta la clase principal `RestServiceApplication`. El perfil `local` de Spring se activará por defecto, conectándose a `localhost:5432` y `localhost:9092`.

## 🧪 Probando la API con Postman

Este proyecto incluye una colección de Postman para facilitar las pruebas de todos los endpoints.

1.  **Abrir Postman**.
2.  Ir a **File > Import...**.
3.  Selecciona el archivo de la colección ubicado en la carpeta `postman/` de este proyecto:
    `postman/rest-service-api.postman_collection.json`
4.  Una vez importada, tendrás una nueva colección llamada "REST Service API" con todas las peticiones listas para usar.

## 🧰 Comandos Útiles del Makefile

El `Makefile` incluye varios atajos para facilitar el desarrollo:

| Comando           | Descripción                                                              |
| ----------------- | ------------------------------------------------------------------------ |
| `make up`         | Inicia todos los servicios en segundo plano.                             |
| `make down`       | Detiene y elimina todos los contenedores.                                |
| `make logs`       | Muestra los logs de todos los servicios en tiempo real.                  |
| `make logs-app`   | Muestra los logs únicamente de la aplicación Spring Boot.                |
| `make rebuild-app`| Reconstruye la imagen de la aplicación y la reinicia sin tocar los demás servicios. |
| `make bash-kafka` | Abre una terminal dentro del contenedor de Kafka (útil para depurar).    |
| `make status`     | Muestra el estado de los contenedores en ejecución.                      |
| `make clean`      | Detiene los contenedores y elimina los volúmenes de datos.               |

## 📖 Endpoints de la API

Aquí hay un resumen de los principales endpoints disponibles:

### Perfiles de Usuario
- `POST /api/profiles`
  - Crea un nuevo perfil de usuario y su carrito asociado.
- `POST /api/profiles/{profileId}/addresses`
  - Añade una dirección a un perfil de usuario.
- `POST /api/profiles/{profileId}/payment-methods`
  - Añade un método de pago a un perfil de usuario.

### Productos
- `POST /api/products`
  - Crea un nuevo producto en el catálogo.
- `GET /api/products`
  - Obtiene una lista de todos los productos.

### Carrito de Compras
- `GET /api/carts/{cartId}`
  - Obtiene el contenido de un carrito de compras.
- `POST /api/carts/{cartId}/items`
  - Añade uno o más artículos al carrito.
  - **Cuerpo (Ejemplo)**:
    ```json
    [
      {
        "itemId": 1,
        "quantity": 2
      },
      {
        "itemId": 3,
        "quantity": 1
      }
    ]
    ```

### Checkout
- `POST /api/checkout`
  - Realiza el proceso de checkout para finalizar una compra.
  - **Cuerpo (Ejemplo)**:
    ```json
    {
      "cartId": 1,
      "addressId": 1,
      "paymentMethodId": 1
    }
    ```

## 👁️ Cómo Ver los Mensajes de Kafka

Cuando una orden se crea exitosamente, se envía un mensaje al tópico `orders-topic`. Puedes ver estos mensajes en tiempo real:

1.  **Accede al contenedor de Kafka:**
    ```sh
    make bash-kafka
    ```

2.  **Inicia el consumidor de consola:**
    Una vez dentro del contenedor, ejecuta:
    ```sh
    kafka-console-consumer --bootstrap-server localhost:9092 --topic orders-topic --from-beginning
    ```
    Ahora, cada vez que se complete un checkout, verás un nuevo mensaje aparecer en la terminal.
