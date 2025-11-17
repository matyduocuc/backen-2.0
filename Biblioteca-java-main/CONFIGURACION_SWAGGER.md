# 📚 Configuración de Swagger/OpenAPI en Microservicios

## ✅ Resumen

Se ha habilitado Swagger/OpenAPI 3 en todos los microservicios del sistema de biblioteca. Cada microservicio tiene su propia documentación independiente y está lista para integrarse en un Swagger Gateway en el futuro.

---

## 🔧 Microservicios Configurados

### 1. **Gestión de Usuarios** (Puerto 8081)

**URL Swagger UI:** http://localhost:8081/swagger-ui.html  
**URL API Docs:** http://localhost:8081/v3/api-docs

**Configuración:**
- ✅ Dependencia: `springdoc-openapi-starter-webmvc-ui` v2.3.0
- ✅ Clase: `OpenApiConfig.java`
- ✅ Incluye configuración de seguridad JWT (bearerAuth)
- ✅ SecurityConfig permite acceso a `/v3/api-docs/**` y `/swagger-ui/**`

**Características:**
- Autenticación JWT configurada
- Servidores de desarrollo y producción definidos
- Información de contacto y licencia

---

### 2. **Catálogo de Libros** (Puerto 8082)

**URL Swagger UI:** http://localhost:8082/swagger-ui.html  
**URL API Docs:** http://localhost:8082/v3/api-docs

**Configuración:**
- ✅ Dependencia: `springdoc-openapi-starter-webmvc-ui` v2.3.0
- ✅ Clase: `OpenApiConfig.java`
- ✅ Configuración completa en `application.properties`

**Características:**
- Servidores de desarrollo y producción definidos
- Ordenamiento de operaciones y tags configurado
- Duración de peticiones visible

---

### 3. **Gestión de Préstamos** (Puerto 8083)

**URL Swagger UI:** http://localhost:8083/swagger-ui.html  
**URL API Docs:** http://localhost:8083/v3/api-docs

**Configuración:**
- ✅ Dependencia: `springdoc-openapi-starter-webmvc-ui` v2.3.0 (AGREGADA)
- ✅ Clase: `OpenApiConfig.java` (CREADA)
- ✅ SecurityConfig actualizado para permitir Swagger
- ✅ Configuración agregada en `application.properties`

**Características:**
- Servidores de desarrollo y producción definidos
- SecurityConfig permite acceso sin autenticación
- Configuración completa de Swagger UI

---

### 4. **Gestión de Informes** (Puerto 8084)

**URL Swagger UI:** http://localhost:8084/swagger-ui.html  
**URL API Docs:** http://localhost:8084/v3/api-docs

**Configuración:**
- ✅ Dependencia: `springdoc-openapi-starter-webmvc-ui` v2.5.0
- ✅ Clase: `OpenApiConfig.java` (CREADA)
- ✅ Configuración mejorada en `application.properties`

**Características:**
- Servidores de desarrollo y producción definidos
- Documentación específica para informes consolidados
- Sin restricciones de seguridad (solo lectura)

---

## 📋 Archivos Creados/Modificados

### Archivos Nuevos:

1. **Préstamos:**
   - `src/main/java/com/example/Gestion/de/prestamos/config/OpenApiConfig.java`

2. **Informes:**
   - `src/main/java/com/example/GestionDeInformes/config/OpenApiConfig.java`

### Archivos Modificados:

1. **Préstamos:**
   - `pom.xml` - Agregada dependencia springdoc-openapi
   - `src/main/java/com/example/Gestion/de/prestamos/config/SecurityConfig.java` - Permite acceso a Swagger
   - `src/main/resources/application.properties` - Configuración de Swagger agregada

2. **Usuarios:**
   - `src/main/java/com/example/Gestion/de/Usuarios/config/OpenApiConfig.java` - Mejorado con servidores y más información

3. **Libros:**
   - `src/main/java/com/example/LibrosCatalogo/config/OpenApiConfig.java` - Mejorado con servidores

4. **Informes:**
   - `src/main/resources/application.properties` - Configuración mejorada

---

## 🔒 Configuración de Seguridad

### Usuarios (con JWT):
```java
.requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
```
- Swagger accesible sin autenticación
- Endpoints de API requieren JWT (excepto `/api/auth/**`)

### Préstamos:
```java
.requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html", 
                 "/swagger-resources/**", "/webjars/**").permitAll()
```
- Swagger accesible sin autenticación
- Todos los endpoints permitidos (configuración actual)

### Libros e Informes:
- Sin SecurityConfig que bloquee Swagger
- Acceso libre a Swagger UI

---

## ⚙️ Configuración en application.properties

### Propiedades comunes en todos los microservicios:

```properties
# Habilitar Swagger
springdoc.api-docs.enabled=true
springdoc.swagger-ui.enabled=true
springdoc.swagger-ui.path=/swagger-ui.html
springdoc.api-docs.path=/v3/api-docs

# Opciones adicionales (donde aplica)
springdoc.swagger-ui.operations-sorter=method
springdoc.swagger-ui.tags-sorter=alpha
springdoc.swagger-ui.display-request-duration=true
```

---

## 🚀 Cómo Usar

### 1. Iniciar los microservicios:

```bash
# Usuarios
cd "Gestión de Usuarios"
mvn spring-boot:run

# Libros
cd LibrosCatalogo
mvn spring-boot:run

# Préstamos
cd "Gestión de prestamos"
mvn spring-boot:run

# Informes
cd GestionDeInformes/GestionDeInformes
mvn spring-boot:run
```

### 2. Acceder a Swagger UI:

- **Usuarios:** http://localhost:8081/swagger-ui.html
- **Libros:** http://localhost:8082/swagger-ui.html
- **Préstamos:** http://localhost:8083/swagger-ui.html
- **Informes:** http://localhost:8084/swagger-ui.html

### 3. Ver documentación JSON:

- **Usuarios:** http://localhost:8081/v3/api-docs
- **Libros:** http://localhost:8082/v3/api-docs
- **Préstamos:** http://localhost:8083/v3/api-docs
- **Informes:** http://localhost:8084/v3/api-docs

---

## 🔗 Integración Futura con Swagger Gateway

Todos los microservicios están preparados para integrarse en un Swagger Gateway:

1. **URLs de API Docs consistentes:** Todos usan `/v3/api-docs`
2. **Estructura OpenAPI 3.0:** Compatible con herramientas de agregación
3. **Servidores definidos:** Fácil de reconfigurar en un gateway
4. **Sin dependencias cruzadas:** Cada microservicio es independiente

### Ejemplo de configuración para Gateway:

```yaml
# Configuración de Swagger Gateway (ejemplo con Spring Cloud Gateway)
springdoc:
  api-docs:
    groups:
      enabled: true
  swagger-ui:
    urls:
      - name: Usuarios
        url: http://localhost:8081/v3/api-docs
      - name: Libros
        url: http://localhost:8082/v3/api-docs
      - name: Préstamos
        url: http://localhost:8083/v3/api-docs
      - name: Informes
        url: http://localhost:8084/v3/api-docs
```

---

## 📝 Notas Importantes

1. **Versiones de springdoc-openapi:**
   - Usuarios, Libros, Préstamos: v2.3.0
   - Informes: v2.5.0 (puede actualizarse a 2.3.0 si se desea uniformidad)

2. **Spring Boot Versions:**
   - Usuarios, Libros: 3.2.0
   - Préstamos: 3.4.10
   - Informes: 3.5.6
   - Todas compatibles con springdoc-openapi 2.x

3. **Path Matching:**
   - No se requiere `spring.mvc.pathmatch.matching-strategy=ant-path-matcher`
   - Spring Boot 3.x usa PathPattern por defecto (más eficiente)

4. **Seguridad:**
   - Swagger UI está accesible sin autenticación en todos los microservicios
   - Los endpoints de API pueden requerir autenticación según la configuración de cada servicio

---

## ✅ Checklist de Verificación

- [x] Dependencia springdoc-openapi agregada en todos los microservicios
- [x] OpenApiConfig creado/mejorado en todos los microservicios
- [x] SecurityConfig actualizado para permitir Swagger (donde aplica)
- [x] application.properties configurado en todos los microservicios
- [x] URLs de Swagger UI funcionando en cada puerto
- [x] Información de servidores definida (desarrollo y producción)
- [x] Documentación con títulos y descripciones apropiadas
- [x] Sin conflictos de seguridad
- [x] Listo para integración en Swagger Gateway

---

**Última actualización:** Configuración completa de Swagger/OpenAPI en todos los microservicios.

