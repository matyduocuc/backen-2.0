# 📋 Refactorización del Microservicio de Gestión de Informes

## 🎯 Resumen de Cambios

Este documento describe la refactorización realizada en el microservicio de **Gestión de Informes** para:
- Eliminar dependencia de scripts SQL
- Configurar solo lectura de bases de datos existentes
- Integrar datos de Usuarios, Libros y Préstamos

---

## ✅ Cambios Realizados

### 1. Eliminación de Scripts SQL

**Archivo eliminado:**
- ❌ `src/main/resources/database/create-database.sql`

**Motivo:**
- El microservicio de Informes NO debe crear sus propias tablas
- Las tablas ya existen en MySQL/XAMPP (creadas por otros microservicios)
- No se necesita ejecutar scripts SQL al iniciar

**Resultado:**
- ✅ No se ejecutan scripts SQL automáticamente
- ✅ No se crean bases de datos nuevas
- ✅ Solo se leen datos de bases de datos existentes

---

### 2. Configuración de Solo Lectura

#### `application.properties`

**Cambios aplicados:**
```properties
# ANTES:
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.usuarios.hibernate.ddl-auto=validate
spring.jpa.prestamos.hibernate.ddl-auto=validate

# AHORA:
spring.jpa.hibernate.ddl-auto=none
spring.jpa.usuarios.hibernate.ddl-auto=none
spring.jpa.prestamos.hibernate.ddl-auto=none
spring.jpa.libros.hibernate.ddl-auto=none
```

**Explicación:**
- `ddl-auto=none`: **NO crea, NO modifica, NO valida** - Solo usa tablas existentes
- Más estricto que `validate` - Garantiza que no se generen estructuras
- Asume que todas las tablas ya existen en MySQL/XAMPP

#### `DataSourcesConfig.java`

**Cambios aplicados:**
```java
// ANTES:
properties.put("hibernate.hbm2ddl.auto", "validate");

// AHORA:
properties.put("hibernate.hbm2ddl.auto", "none");
```

**Aplicado en:**
- ✅ `usuariosEntityManagerFactory`
- ✅ `prestamosEntityManagerFactory`
- ✅ `librosEntityManagerFactory` (nuevo)

---

### 3. Integración con Libros

#### Nuevo DataSource para Libros

**`application.properties`:**
```properties
# ============ DataSource LIBROS ============
spring.datasource.libros.url=jdbc:mysql://localhost:3306/biblioteca_catalogo
spring.datasource.libros.username=root
spring.datasource.libros.password=
spring.datasource.libros.driver-class-name=com.mysql.cj.jdbc.Driver
```

**`DataSourcesConfig.java`:**
- ✅ Agregado `librosDataSourceProperties()`
- ✅ Agregado `librosDataSource()`
- ✅ Agregado `librosEntityManagerFactory()` con configuración de solo lectura
- ✅ Agregado `librosTransactionManager()`
- ✅ Agregado `LibrosJpaRepositoriesConfig` para habilitar repositorios

#### Nueva Entidad: `LibroView`

**Ubicación:** `libros/model/LibroView.java`

**Características:**
- ✅ Entidad de solo lectura
- ✅ Mapea a la tabla `libros` de `biblioteca_catalogo`
- ✅ Campos simplificados (solo los necesarios para informes)
- ✅ Incluye `autorId` y `categoriaId` como Long (no relaciones complejas)

**Campos principales:**
- `id`, `titulo`, `isbn`, `cantidadTotal`, `cantidadDisponible`, `activo`
- `autorId`, `categoriaId` (para consultas)

#### Nuevo Repositorio: `LibroInformeRepository`

**Ubicación:** `libros/repository/LibroInformeRepository.java`

**Métodos disponibles:**
- `countByActivoTrue()` - Cuenta libros activos
- `countLibrosDisponibles()` - Cuenta libros con stock disponible
- `countLibrosNoDisponibles()` - Cuenta libros sin stock
- `findByActivoTrue()` - Obtiene todos los libros activos
- `findByCategoriaId(Long)` - Filtra por categoría
- `findByAutorId(Long)` - Filtra por autor

#### Nuevo DTO: `LibrosResumenDTO`

**Ubicación:** `application/dto/LibrosResumenDTO.java`

**Campos:**
- `totalLibros` - Total de libros activos
- `librosActivos` - Libros activos
- `librosDisponibles` - Libros con stock disponible
- `librosNoDisponibles` - Libros sin stock
- `totalEjemplares` - Total de ejemplares en el catálogo
- `ejemplaresDisponibles` - Ejemplares disponibles para préstamo
- `ejemplaresPrestados` - Ejemplares actualmente prestados

#### Servicio Actualizado: `InformeService`

**Nuevo método:**
```java
@Transactional(readOnly = true)
public LibrosResumenDTO obtenerResumenLibros()
```

**Funcionalidad:**
- Combina datos de la base de datos de Libros
- Calcula estadísticas de disponibilidad
- Calcula ejemplares prestados (total - disponibles)

**Dependencias agregadas:**
- ✅ `LibroInformeRepository` inyectado en el constructor

#### Controller Actualizado: `InformeController`

**Nuevo endpoint:**
```java
@GetMapping("/libros/resumen")
public ResponseEntity<ApiResponse<LibrosResumenDTO>> obtenerResumenLibros()
```

**URL:** `GET /api/informes/libros/resumen`

---

## 🔗 Vinculación con Microservicios

### Arquitectura Actual

```
Gestión de Informes (Puerto 8084)
    │
    ├── DataSource Usuarios → biblioteca_usuarios
    │   └── Lee: UsuarioView (solo lectura)
    │
    ├── DataSource Préstamos → ms_prestamos
    │   ├── Lee: PrestamoView (solo lectura)
    │   └── Lee: MultaView (solo lectura)
    │
    └── DataSource Libros → biblioteca_catalogo
        └── Lee: LibroView (solo lectura)
```

### Método de Integración

**Enfoque:** Acceso directo a MySQL (lectura de tablas existentes)

**Ventajas:**
- ✅ Simple y directo
- ✅ Sin latencia de llamadas HTTP
- ✅ Datos siempre actualizados
- ✅ No requiere servicios REST adicionales
- ✅ No interfiere con la lógica de negocio

**Desventajas (aceptables por ahora):**
- ⚠️ Acoplamiento a estructura de base de datos
- ⚠️ Si cambia el esquema, hay que actualizar las entidades View

**Nota:** Si en el futuro se requiere desacoplamiento completo, se puede migrar a llamadas REST (Feign/WebClient).

---

## 📊 Endpoints Disponibles

### Informes de Préstamos
- `GET /api/informes/prestamos/resumen` - Resumen general de préstamos

### Informes de Usuarios
- `GET /api/informes/usuarios/{usuarioId}/resumen` - Resumen de un usuario específico

### Informes de Multas
- `GET /api/informes/multas/resumen` - Resumen general de multas

### Informes de Libros (NUEVO)
- `GET /api/informes/libros/resumen` - Resumen general de libros

---

## 🗄️ Bases de Datos Utilizadas

| DataSource | Base de Datos | Tablas Leídas | Microservicio Origen |
|-----------|---------------|---------------|---------------------|
| `usuarios` | `biblioteca_usuarios` | `usuarios` | Usuarios (8081) |
| `prestamos` | `ms_prestamos` | `prestamo`, `multa` | Préstamos (8083) |
| `libros` | `biblioteca_catalogo` | `libros` | Libros (8082) |

**Importante:**
- ✅ Todas las conexiones son de **solo lectura**
- ✅ NO se crean tablas nuevas
- ✅ NO se modifican datos existentes
- ✅ Las tablas DEBEN existir antes de iniciar el microservicio

---

## 🔒 Garantías de Solo Lectura

### Configuración Aplicada:

1. **`ddl-auto=none`** en todos los DataSources
   - NO crea tablas
   - NO modifica esquemas
   - NO valida estructura (solo usa lo que existe)

2. **`hibernate.hbm2ddl.auto=none`** en EntityManagerFactory
   - Garantía a nivel de Hibernate

3. **`@Transactional(readOnly = true)`** en todos los métodos del servicio
   - Garantía a nivel de transacciones

4. **Sin scripts SQL** en la carpeta `database/`
   - No se ejecutan scripts al iniciar

5. **URLs sin `createDatabaseIfNotExist`**
   - No se crean bases de datos automáticamente

---

## 📝 Estructura de Archivos

### Archivos Nuevos:
```
GestionDeInformes/
├── src/main/java/com/example/GestionDeInformes/
│   ├── libros/
│   │   ├── model/
│   │   │   └── LibroView.java (NUEVO)
│   │   └── repository/
│   │       └── LibroInformeRepository.java (NUEVO)
│   └── application/dto/
│       └── LibrosResumenDTO.java (NUEVO)
```

### Archivos Modificados:
- ✅ `application.properties` - Agregado DataSource de Libros, cambiado `ddl-auto` a `none`
- ✅ `DataSourcesConfig.java` - Agregado configuración para Libros, cambiado a `none`
- ✅ `InformeService.java` - Agregado método `obtenerResumenLibros()`
- ✅ `InformeController.java` - Agregado endpoint `/libros/resumen`

### Archivos Eliminados:
- ❌ `src/main/resources/database/create-database.sql`

---

## ✅ Checklist de Verificación

- [x] Script SQL eliminado
- [x] `ddl-auto=none` en todos los DataSources
- [x] DataSource de Libros configurado
- [x] Entidad `LibroView` creada
- [x] Repositorio `LibroInformeRepository` creado
- [x] DTO `LibrosResumenDTO` creado
- [x] Servicio actualizado con datos de Libros
- [x] Controller con endpoint de Libros
- [x] Solo lectura configurado en todas las conexiones
- [x] Sin creación de tablas nuevas
- [x] Lógica de negocio intacta

---

## 🚀 Cómo Usar

1. **Asegúrate de que las bases de datos existan:**
   - `biblioteca_usuarios` con tabla `usuarios`
   - `ms_prestamos` con tablas `prestamo` y `multa`
   - `biblioteca_catalogo` con tabla `libros`

2. **Inicia el microservicio de Informes:**
   ```bash
   cd GestionDeInformes/GestionDeInformes
   mvn spring-boot:run
   ```

3. **Accede a los informes:**
   - Swagger UI: http://localhost:8084/swagger-ui.html
   - Endpoint Libros: http://localhost:8084/api/informes/libros/resumen

---

## 📌 Notas Importantes

1. **Las tablas DEBEN existir** antes de iniciar el microservicio
2. **NO se crean tablas automáticamente** - Si faltan, el microservicio fallará al iniciar
3. **Solo lectura** - El microservicio nunca modifica datos de otros microservicios
4. **Datos actualizados** - Lee directamente de las bases de datos, siempre tiene datos actuales

---

**Última actualización:** Refactorización completa - Integración con Usuarios, Libros y Préstamos en modo solo lectura.

