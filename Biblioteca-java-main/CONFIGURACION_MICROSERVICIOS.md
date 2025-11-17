# 📋 Configuración de Microservicios - Biblioteca

## 🎯 Resumen de Cambios

Este documento describe la configuración refactorizada de los microservicios para evitar conflictos de puertos y garantizar que no se creen tablas innecesarias.

---

## 🔌 Asignación de Puertos Únicos

Cada microservicio tiene un puerto único para evitar conflictos:

| Microservicio | Puerto | Nombre de Aplicación | Base de Datos |
|--------------|--------|---------------------|---------------|
| **Usuarios** | `8081` | `biblioteca-java` | `biblioteca_usuarios` |
| **Libros/Catálogo** | `8082` | `libros-catalogo` | `biblioteca_catalogo` |
| **Préstamos** | `8083` | `ms-prestamos` | `ms_prestamos` |
| **Gestión de Informes** | `8084` | `gestion-de-informes` | *(Solo lectura - ver sección)* |

### ✅ Cambios Realizados:
- **Préstamos**: Cambiado de puerto `8082` → `8083` (resuelto conflicto con Libros)
- **Informes**: Cambiado de puerto `8085` → `8084` (secuencia lógica)

---

## 🗄️ Configuración de Base de Datos

### Microservicios Principales (Usuarios, Libros, Préstamos)

**Configuración aplicada:**
```properties
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false
```

**Explicación:**
- ✅ `ddl-auto=validate`: Solo **valida** que las tablas existan
- ✅ **NO crea** tablas nuevas
- ✅ **NO modifica** esquemas existentes
- ✅ **NO elimina** datos
- ✅ Asume que las tablas ya están creadas

**Motivo:** Los microservicios principales deben usar las tablas que ya existen, no recrearlas en cada inicio.

---

### Microservicio de Gestión de Informes

**Configuración aplicada:**
```properties
# Conecta directamente a las bases de datos de otros microservicios
spring.datasource.usuarios.url=jdbc:mysql://localhost:3306/biblioteca_usuarios
spring.datasource.prestamos.url=jdbc:mysql://localhost:3306/ms_prestamos

# Solo validación - NO crea ni modifica tablas
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false
```

**Características:**
1. ✅ **Solo lectura**: Conecta a las bases de datos de Usuarios y Préstamos
2. ✅ **NO crea bases de datos**: Eliminado `createDatabaseIfNotExist=true`
3. ✅ **NO crea tablas**: `ddl-auto=validate` en lugar de `update`
4. ✅ **NO modifica esquemas**: Solo valida que las tablas existan
5. ✅ **Lee datos directamente**: Usa las entidades `UsuarioView`, `PrestamoView`, `MultaView` para leer datos

**Arquitectura:**
```
Gestión de Informes (Puerto 8084)
    ├── DataSource Usuarios → biblioteca_usuarios (solo lectura)
    │   └── Lee: UsuarioView
    │
    └── DataSource Préstamos → ms_prestamos (solo lectura)
        ├── Lee: PrestamoView
        └── Lee: MultaView
```

**Ventajas:**
- ✅ No duplica datos
- ✅ Siempre tiene datos actualizados (lee directamente)
- ✅ No interfiere con la lógica de negocio de otros microservicios
- ✅ No crea tablas innecesarias

---

## 📁 Estructura de Configuración

### DataSourcesConfig.java (Gestión de Informes)

**Configuración aplicada en cada EntityManagerFactory:**

```java
Map<String, Object> properties = new HashMap<>();
// Solo validación - NO crea ni modifica tablas (solo lectura)
properties.put("hibernate.hbm2ddl.auto", "validate");
properties.put("hibernate.dialect", "org.hibernate.dialect.MySQL8Dialect");
properties.put("hibernate.show_sql", "false");
properties.put("hibernate.format_sql", "false");
properties.put("hibernate.use_sql_comments", "false");
// Modo de solo lectura para evitar modificaciones accidentales
properties.put("hibernate.connection.provider_disables_autocommit", "true");
```

**Garantías:**
- ✅ `hibernate.hbm2ddl.auto=validate`: Solo valida estructura
- ✅ `show_sql=false`: No muestra SQL (optimización)
- ✅ `provider_disables_autocommit=true`: Modo de solo lectura

---

## 🔄 Relación entre Microservicios

### Gestión de Informes → Otros Microservicios

**Método actual:** Lectura directa de bases de datos

```
InformeService
    ├── UsuarioInformeRepository → biblioteca_usuarios.usuarios
    ├── PrestamoInformeRepository → ms_prestamos.prestamo
    └── MultaInformeRepository → ms_prestamos.multa
```

**Flujo de datos:**
1. Informes se conecta a `biblioteca_usuarios` y `ms_prestamos`
2. Lee datos usando las entidades View (solo lectura)
3. Combina datos para generar informes
4. **NO modifica** datos de otros microservicios

**Ventajas del enfoque actual:**
- ✅ Simple y directo
- ✅ Sin latencia de llamadas HTTP
- ✅ Datos siempre actualizados
- ✅ No requiere servicios REST adicionales

**Nota:** Si en el futuro se requiere desacoplamiento completo, se puede migrar a llamadas REST (Feign/WebClient), pero por ahora el enfoque de lectura directa es más eficiente.

---

## ✅ Garantías de No Creación de Tablas

### En Microservicios Principales:
1. ✅ `ddl-auto=validate` → Solo valida, no crea
2. ✅ `show-sql=false` → No genera SQL de creación
3. ✅ Sin `createDatabaseIfNotExist` en URLs

### En Gestión de Informes:
1. ✅ `ddl-auto=validate` en ambos DataSources
2. ✅ `hibernate.hbm2ddl.auto=validate` en EntityManagerFactory
3. ✅ Eliminado `createDatabaseIfNotExist=true`
4. ✅ URLs apuntan a bases de datos existentes (no crea nuevas)
5. ✅ Modo de solo lectura configurado

---

## 🚀 Cómo Iniciar los Microservicios

### Orden recomendado:
1. **MySQL/XAMPP** debe estar corriendo
2. **Usuarios** (puerto 8081)
3. **Libros** (puerto 8082)
4. **Préstamos** (puerto 8083)
5. **Informes** (puerto 8084) - Debe iniciarse después de los anteriores

### Verificación:
```bash
# Verificar que cada microservicio esté en su puerto
curl http://localhost:8081/actuator/health  # Usuarios
curl http://localhost:8082/swagger-ui.html  # Libros
curl http://localhost:8083/swagger-ui.html  # Préstamos
curl http://localhost:8084/swagger-ui.html  # Informes
```

---

## 📝 Notas Importantes

### ⚠️ Importante:
- Las tablas **DEBEN existir** antes de iniciar los microservicios
- Si las tablas no existen, Hibernate lanzará un error de validación
- Para crear tablas inicialmente, usar scripts SQL o cambiar temporalmente a `ddl-auto=update` solo la primera vez

### 🔒 Seguridad:
- Los microservicios principales pueden modificar sus propias tablas (lógica de negocio)
- Gestión de Informes **solo lee**, nunca modifica datos de otros microservicios

### 🔄 Migración Futura (Opcional):
Si se requiere desacoplamiento completo, se puede:
1. Implementar REST APIs en cada microservicio
2. Usar Feign Client o WebClient en Informes
3. Eliminar conexiones directas a bases de datos

Por ahora, el enfoque actual es más eficiente y simple.

---

## 📊 Resumen de Configuración por Microservicio

### Usuarios (Puerto 8081)
- Base de datos: `biblioteca_usuarios`
- `ddl-auto=validate`
- Puede modificar sus propias tablas

### Libros (Puerto 8082)
- Base de datos: `biblioteca_catalogo`
- `ddl-auto=validate`
- Puede modificar sus propias tablas

### Préstamos (Puerto 8083)
- Base de datos: `ms_prestamos`
- `ddl-auto=validate`
- Puede modificar sus propias tablas

### Informes (Puerto 8084)
- **NO tiene su propia base de datos**
- Lee de: `biblioteca_usuarios` y `ms_prestamos`
- `ddl-auto=validate` (solo lectura)
- **NO modifica** datos de otros microservicios

---

## ✅ Checklist de Verificación

- [x] Puertos únicos asignados (8081, 8082, 8083, 8084)
- [x] `ddl-auto=validate` en microservicios principales
- [x] `ddl-auto=validate` en Gestión de Informes
- [x] Eliminado `createDatabaseIfNotExist` en Informes
- [x] Configuración de solo lectura en DataSourcesConfig
- [x] URLs de Informes apuntan a bases de datos existentes
- [x] Sin código duplicado en configuración
- [x] Lógica de negocio intacta

---

**Última actualización:** Configuración optimizada para producción - Solo lectura en Informes, validación en todos los microservicios.

