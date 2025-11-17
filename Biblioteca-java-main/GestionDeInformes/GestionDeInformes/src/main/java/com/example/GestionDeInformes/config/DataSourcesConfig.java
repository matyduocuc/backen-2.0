package com.example.GestionDeInformes.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

/**
 * Configuración de múltiples DataSources para el microservicio de Gestión de Informes.
 * 
 * Este microservicio se conecta a las bases de datos de otros microservicios:
 * - Usuarios (biblioteca_usuarios)
 * - Préstamos (ms_prestamos)
 * - Libros (biblioteca_catalogo)
 * 
 * Todo en modo SOLO LECTURA para generar informes sin modificar la lógica de negocio.
 * 
 * IMPORTANTE:
 * - NO crea tablas nuevas
 * - NO modifica esquemas existentes
 * - NO ejecuta scripts SQL de la carpeta database/
 * - Solo lee datos de las bases de datos existentes en MySQL/XAMPP
 * - Usa ddl-auto=none para garantizar que NO se generen estructuras
 */
@Configuration
@EnableTransactionManagement
public class DataSourcesConfig {

    // ============ DataSource USUARIOS ============
    // Conecta a la base de datos del microservicio de Usuarios (biblioteca_usuarios)
    // Solo lectura - NO modifica datos
    @Bean
    @Primary
    @ConfigurationProperties("spring.datasource.usuarios")
    public DataSourceProperties usuariosDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean(name = "usuariosDataSource")
    @Primary
    public DataSource usuariosDataSource(@Qualifier("usuariosDataSourceProperties") DataSourceProperties properties) {
        return properties.initializeDataSourceBuilder().build();
    }

    @Bean(name = "usuariosEntityManagerFactory")
    @Primary
    public LocalContainerEntityManagerFactoryBean usuariosEntityManagerFactory(
            EntityManagerFactoryBuilder builder,
            @Qualifier("usuariosDataSource") DataSource dataSource
    ) {
        Map<String, Object> properties = new HashMap<>();
        // NO crea ni modifica tablas - Solo lectura de tablas existentes
        properties.put("hibernate.hbm2ddl.auto", "none");
        properties.put("hibernate.dialect", "org.hibernate.dialect.MySQL8Dialect");
        properties.put("hibernate.show_sql", "false");
        properties.put("hibernate.format_sql", "false");
        properties.put("hibernate.use_sql_comments", "false");
        // Modo de solo lectura para evitar modificaciones accidentales
        properties.put("hibernate.connection.provider_disables_autocommit", "true");
        
        return builder
                .dataSource(dataSource)
                .packages("com.example.GestionDeInformes.usuarios.model")
                .persistenceUnit("usuariosPU")
                .properties(properties)
                .build();
    }

    @Bean(name = "usuariosTransactionManager")
    @Primary
    public PlatformTransactionManager usuariosTransactionManager(
            @Qualifier("usuariosEntityManagerFactory") LocalContainerEntityManagerFactoryBean emf
    ) {
        return new JpaTransactionManager(emf.getObject());
    }

    @Configuration
    @EnableJpaRepositories(
            basePackages = "com.example.GestionDeInformes.usuarios.repository",
            entityManagerFactoryRef = "usuariosEntityManagerFactory",
            transactionManagerRef = "usuariosTransactionManager"
    )
    static class UsuariosJpaRepositoriesConfig { }

    // ============ DataSource PRESTAMOS ============
    // Conecta a la base de datos del microservicio de Préstamos (ms_prestamos)
    // Solo lectura - NO modifica datos
    @Bean
    @ConfigurationProperties("spring.datasource.prestamos")
    public DataSourceProperties prestamosDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean(name = "prestamosDataSource")
    public DataSource prestamosDataSource(@Qualifier("prestamosDataSourceProperties") DataSourceProperties properties) {
        return properties.initializeDataSourceBuilder().build();
    }

    @Bean(name = "prestamosEntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean prestamosEntityManagerFactory(
            EntityManagerFactoryBuilder builder,
            @Qualifier("prestamosDataSource") DataSource dataSource
    ) {
        Map<String, Object> properties = new HashMap<>();
        // NO crea ni modifica tablas - Solo lectura de tablas existentes
        properties.put("hibernate.hbm2ddl.auto", "none");
        properties.put("hibernate.dialect", "org.hibernate.dialect.MySQL8Dialect");
        properties.put("hibernate.show_sql", "false");
        properties.put("hibernate.format_sql", "false");
        properties.put("hibernate.use_sql_comments", "false");
        // Modo de solo lectura para evitar modificaciones accidentales
        properties.put("hibernate.connection.provider_disables_autocommit", "true");
        
        return builder
                .dataSource(dataSource)
                .packages("com.example.GestionDeInformes.prestamos.model")
                .persistenceUnit("prestamosPU")
                .properties(properties)
                .build();
    }

    @Bean(name = "prestamosTransactionManager")
    public PlatformTransactionManager prestamosTransactionManager(
            @Qualifier("prestamosEntityManagerFactory") LocalContainerEntityManagerFactoryBean emf
    ) {
        return new JpaTransactionManager(emf.getObject());
    }

    @Configuration
    @EnableJpaRepositories(
            basePackages = "com.example.GestionDeInformes.prestamos.repository",
            entityManagerFactoryRef = "prestamosEntityManagerFactory",
            transactionManagerRef = "prestamosTransactionManager"
    )
    static class PrestamosJpaRepositoriesConfig { }

    // ============ DataSource LIBROS ============
    // Conecta a la base de datos del microservicio de Libros (biblioteca_catalogo)
    // Solo lectura - NO modifica datos
    @Bean
    @ConfigurationProperties("spring.datasource.libros")
    public DataSourceProperties librosDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean(name = "librosDataSource")
    public DataSource librosDataSource(@Qualifier("librosDataSourceProperties") DataSourceProperties properties) {
        return properties.initializeDataSourceBuilder().build();
    }

    @Bean(name = "librosEntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean librosEntityManagerFactory(
            EntityManagerFactoryBuilder builder,
            @Qualifier("librosDataSource") DataSource dataSource
    ) {
        Map<String, Object> properties = new HashMap<>();
        // NO crea ni modifica tablas - Solo lectura de tablas existentes
        properties.put("hibernate.hbm2ddl.auto", "none");
        properties.put("hibernate.dialect", "org.hibernate.dialect.MySQL8Dialect");
        properties.put("hibernate.show_sql", "false");
        properties.put("hibernate.format_sql", "false");
        properties.put("hibernate.use_sql_comments", "false");
        // Modo de solo lectura para evitar modificaciones accidentales
        properties.put("hibernate.connection.provider_disables_autocommit", "true");
        
        return builder
                .dataSource(dataSource)
                .packages("com.example.GestionDeInformes.libros.model")
                .persistenceUnit("librosPU")
                .properties(properties)
                .build();
    }

    @Bean(name = "librosTransactionManager")
    public PlatformTransactionManager librosTransactionManager(
            @Qualifier("librosEntityManagerFactory") LocalContainerEntityManagerFactoryBean emf
    ) {
        return new JpaTransactionManager(emf.getObject());
    }

    @Configuration
    @EnableJpaRepositories(
            basePackages = "com.example.GestionDeInformes.libros.repository",
            entityManagerFactoryRef = "librosEntityManagerFactory",
            transactionManagerRef = "librosTransactionManager"
    )
    static class LibrosJpaRepositoriesConfig { }
}
