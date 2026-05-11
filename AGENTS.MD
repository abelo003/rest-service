# Contexto del Proyecto para el Asistente de IA (Gemini)

Este documento proporciona el contexto esencial sobre el proyecto `rest-service` para asegurar que la asistencia de IA sea consistente, relevante y siga las convenciones establecidas.

## 1. Resumen del Proyecto

**Propósito:** `rest-service` es una API RESTful para una aplicación de comercio electrónico, siguiendo un modelo similar al de Walmart.

**Stack Tecnológico Principal:**
- **Lenguaje:** Java 21
- **Framework:** Spring Boot
- **Acceso a Datos:** Spring Data JPA (Hibernate)
- **Base de Datos:** PostgreSQL
- **Mensajería:** Apache Kafka
- **Contenerización:** Docker (con Docker Compose)
- **Build Tool:** Maven

## 2. Principios de Arquitectura y Estilo

Al generar o modificar código, sigue estrictamente estos principios:

### a. Arquitectura en Capas
El proyecto utiliza una arquitectura de 3 capas bien definida. El flujo de una petición es siempre:
`Controller` -> `Service` -> `Repository`

- **Controller**: Solo maneja HTTP, validación de entrada y delegación al servicio.
- **Service**: Contiene toda la lógica de negocio y la gestión de transacciones (`@Transactional`).
- **Repository**: Define el acceso a la base de datos.

### b. Contrato de API con DTOs
- **Regla de Oro**: La capa de API (Controladores) **NUNCA** debe exponer las entidades de JPA (`*Entity`). Siempre debe usar DTOs (Data Transfer Objects).
- **Implementación**: Los DTOs se implementan como **Java `record`s** para inmutabilidad y concisión.
- **Ejemplo**: `public record UserProfileDto(Long id, String name, String email) {}`

### c. Mapeo con MapStruct
- La conversión entre Entidades (`*Entity`) y DTOs (`*Dto`) se realiza exclusivamente con **MapStruct**.
- Al crear una nueva entidad y DTO, crea también su `Mapper` correspondiente.
- **Ejemplo**: `@Mapper(componentModel = "spring") public interface UserProfileMapper { ... }`

### d. Capa de Persistencia (JPA)
- **Nomenclatura**: Las entidades de base de datos llevan el sufijo `*Entity` (e.g., `CartEntity`, `ItemEntity`).
- **Relaciones**: Las relaciones (`@OneToMany`, `@ManyToOne`) deben ser `FetchType.LAZY` por defecto para evitar problemas de rendimiento.
- **Optimización (N+1)**: Para lecturas complejas que involucren relaciones, no uses `findById`. Crea un método de repositorio personalizado con una `@Query` que utilice `LEFT JOIN FETCH` para cargar todas las entidades necesarias en una sola consulta.
- **Operaciones Masivas**: Para borrados o actualizaciones de múltiples filas, utiliza métodos de repositorio con anotaciones `@Modifying` y `@Query` para mayor eficiencia.
- **Beans**:Usar patrón de fábrica para los beans, utiliza sealed interfaces y final or non-sealed implementaciones

### e. Inyección de Dependencias
- Utiliza siempre la **inyección de dependencias por constructor**. No uses `@Autowired` en campos.
- Usa @AllArgsConstructor de lombok para crear el constructor

## 3. Flujo de Negocio Principal (E-commerce)

1.  **Creación de Perfil**: Un `UserProfileEntity` es creado. Automáticamente se le asocia un `CartEntity` vacío.
2.  **Gestión de Perfil**: El usuario puede añadir `AddressEntity` y `PaymentMethodEntity` a su perfil.
3.  **Llenado del Carrito**: El usuario añade `ItemEntity` a su `CartEntity` a través de la entidad de unión `CartItemEntity`.
4.  **Checkout**: El usuario realiza el checkout. El `CheckoutService` toma el `CartEntity`, una `AddressEntity` y un `PaymentMethodEntity` para:
    - Crear una `OrderEntity` inmutable con `OrderItemEntity` (copias de los productos y precios).
    - Guardar la `OrderEntity` en la base de datos.
    - Limpiar el `CartEntity` (borrando sus `CartItemEntity`).
    - Enviar un mensaje a un tópico de Kafka para notificar la nueva orden.

## 4. Ejemplo de Código a Seguir

**Creación de un nuevo endpoint:**

```java
// 1. DTO (record)
public record NewFeatureDto(...) {}

// 2. Controller
@RestController
@RequestMapping("/api/v1/features")
public class FeatureController {
    private final FeatureService featureService;

    public FeatureController(FeatureService featureService) {
        this.featureService = featureService;
    }

    @PostMapping
    public ResponseEntity<NewFeatureDto> create(@RequestBody NewFeatureDto dto) {
        NewFeatureDto created = featureService.createFeature(dto);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }
}

// 3. Service Interface
public interface FeatureService {
    NewFeatureDto createFeature(NewFeatureDto dto);
}

// 4. Service Implementation
@Service
public class FeatureServiceImpl implements FeatureService {
    private final FeatureRepository repository;
    private final FeatureMapper mapper;

    // ... constructor ...

    @Override
    @Transactional
    public NewFeatureDto createFeature(NewFeatureDto dto) {
        FeatureEntity entity = mapper.toEntity(dto);
        // ... lógica de negocio ...
        FeatureEntity saved = repository.save(entity);
        return mapper.toDto(saved);
    }
}
```
