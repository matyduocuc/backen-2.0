# 📋 Instrucciones para Configurar la Base de Datos - Gestión de Informes

## 🔍 Problemas Detectados y Corregidos

### ❌ Problemas Encontrados:
1. **`spring.jpa.hibernate.ddl-auto=none`** - Impedía la generación automática de tablas
2. **Falta de configuración específica de Hibernate** para cada DataSource (usuarios y préstamos)
3. **Base de datos no se creaba automáticamente** - Faltaba `createDatabaseIfNotExist=true`
4. **Configuración de Hibernate no aplicada** en los EntityManagerFactory

### ✅ Soluciones Aplicadas:
1. ✅ Cambiado `ddl-auto` a `update` para generar/actualizar tablas automáticamente
2. ✅ Agregada configuración específica de Hibernate en cada EntityManagerFactory
3. ✅ Agregado `createDatabaseIfNotExist=true` en las URLs de conexión
4. ✅ Configuradas propiedades de Hibernate directamente en los beans

---

## 🚀 Pasos para Configurar la Base de Datos

### Opción 1: Automático (Recomendado) ⚡

1. **Asegúrate de que XAMPP/MySQL esté corriendo**
   - Inicia XAMPP Control Panel
   - Inicia el servicio MySQL (puerto 3306)

2. **Inicia la aplicación Spring Boot**
   ```bash
   cd GestionDeInformes
   mvn spring-boot:run
   ```

3. **Las tablas se crearán automáticamente** cuando la aplicación inicie
   - La base de datos `biblioteca_informes` se creará si no existe
   - La base de datos `ms_prestamos` se creará si no existe
   - Las tablas se generarán/actualizarán automáticamente

4. **Verifica en phpMyAdmin**
   - Abre http://localhost/phpmyadmin
   - Deberías ver las bases de datos:
     - `biblioteca_informes` → tabla `usuarios`
     - `ms_prestamos` → tablas `prestamo` y `multa`

---

### Opción 2: Manual (Script SQL) 📝

Si prefieres crear las bases de datos manualmente:

1. **Abre phpMyAdmin** (http://localhost/phpmyadmin)

2. **Ejecuta el script SQL**:
   - Ve a la pestaña "SQL"
   - Copia y pega el contenido del archivo:
     ```
     src/main/resources/database/create-database.sql
   ```
   - Haz clic en "Continuar"

3. **Verifica que se crearon**:
   - Bases de datos: `biblioteca_informes` y `ms_prestamos`
   - Tablas: `usuarios`, `prestamo`, `multa`

4. **Inicia la aplicación** - Las tablas se actualizarán automáticamente si hay cambios

---

## 📊 Estructura de las Bases de Datos

### Base de Datos: `biblioteca_informes`
- **Tabla: `usuarios`**
  - `id` (BIGINT, PK, AUTO_INCREMENT)
  - `rut` (VARCHAR(20), UNIQUE, NOT NULL)
  - `nombre` (VARCHAR(100), NOT NULL)
  - `apellido` (VARCHAR(100), NOT NULL)
  - `email` (VARCHAR(255), UNIQUE, NOT NULL)

### Base de Datos: `ms_prestamos`
- **Tabla: `prestamo`**
  - `id` (BIGINT, PK, AUTO_INCREMENT)
  - `usuario_id` (BIGINT, NOT NULL)
  - `ejemplar_id` (BIGINT, NOT NULL)
  - `fecha_prestamo` (DATE, NOT NULL)
  - `fecha_vencimiento` (DATE, NOT NULL)
  - `fecha_devolucion` (DATE, NULL)
  - `estado` (VARCHAR(20), NOT NULL) - CHECK: ACTIVO, DEVUELTO, ATRASO, CANCELADO, PERDIDO
  - `renovaciones` (INT, NOT NULL, DEFAULT 0)
  - `created_at` (TIMESTAMP, NOT NULL)
  - `updated_at` (TIMESTAMP, NULL)

- **Tabla: `multa`**
  - `id` (BIGINT, PK, AUTO_INCREMENT)
  - `prestamo_id` (BIGINT, FK → prestamo.id, NOT NULL)
  - `dias_mora` (INT, NOT NULL)
  - `monto` (DECIMAL(12,2), NOT NULL)
  - `estado` (VARCHAR(20), NOT NULL) - CHECK: PENDIENTE, PAGADA, EXENTA
  - `motivo` (VARCHAR(255), NULL)
  - `fecha_generacion` (TIMESTAMP, NOT NULL)
  - `fecha_pago` (TIMESTAMP, NULL)

---

## ⚙️ Configuración Aplicada

### `application.properties`
```properties
# URLs con creación automática de base de datos
spring.datasource.usuarios.url=jdbc:mysql://localhost:3306/biblioteca_informes?createDatabaseIfNotExist=true&...
spring.datasource.prestamos.url=jdbc:mysql://localhost:3306/ms_prestamos?createDatabaseIfNotExist=true&...

# Hibernate configurado para actualizar tablas automáticamente
spring.jpa.hibernate.ddl-auto=update
```

### `DataSourcesConfig.java`
- Configuración específica de Hibernate para cada EntityManagerFactory
- Propiedades: `hibernate.hbm2ddl.auto=update`, `hibernate.dialect`, `show_sql`, etc.

---

## 🔧 Solución de Problemas

### ❌ Las tablas no aparecen en phpMyAdmin

**Verifica:**
1. ✅ MySQL está corriendo en XAMPP
2. ✅ Usuario: `root`, Contraseña: (vacía) - según tu configuración
3. ✅ Puerto: `3306`
4. ✅ Revisa los logs de la aplicación al iniciar
5. ✅ Busca errores de conexión en la consola

**Si hay errores de conexión:**
- Verifica que MySQL esté activo en XAMPP
- Revisa el usuario y contraseña en `application.properties`
- Asegúrate de que el puerto 3306 no esté bloqueado

### ❌ Error: "Access denied for user 'root'@'localhost'"

**Solución:**
- Si tu MySQL tiene contraseña, actualiza `application.properties`:
  ```properties
  spring.datasource.usuarios.password=tu_contraseña
  spring.datasource.prestamos.password=tu_contraseña
  ```

### ❌ Error: "Unknown database"

**Solución:**
- El parámetro `createDatabaseIfNotExist=true` debería crear la base de datos automáticamente
- Si no funciona, ejecuta el script SQL manualmente

---

## 📝 Notas Importantes

1. **`ddl-auto=update`**: 
   - ✅ Crea tablas si no existen
   - ✅ Actualiza esquema si hay cambios
   - ⚠️ NO elimina columnas/tablas existentes (seguro para producción)

2. **Si necesitas recrear todo desde cero**:
   - Cambia temporalmente a `ddl-auto=create-drop` (⚠️ CUIDADO: elimina datos)
   - O ejecuta el script SQL manualmente después de eliminar las bases de datos

3. **Para producción**:
   - Usa `ddl-auto=validate` o `none`
   - Usa migraciones con Flyway o Liquibase

---

## ✅ Verificación Final

Después de iniciar la aplicación, deberías ver en phpMyAdmin:

```
📁 biblioteca_informes
   └── 📄 usuarios

📁 ms_prestamos
   ├── 📄 prestamo
   └── 📄 multa
```

Si ves estas tablas, ¡todo está configurado correctamente! 🎉

