package com.blossom.datasource;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Disposes;
import jakarta.enterprise.inject.Produces;
import org.postgresql.ds.PGSimpleDataSource;

import javax.sql.DataSource;

/* Aca se arma el DataSource para el PostgreSQL, levantando todo de las variables de
entorno (las que le pasa Docker Compose). Así ya no hay que configurar a mano ningún pool
en el servidor, simplemente se levanta el WAR y sale andando de una. */
@ApplicationScoped
public class DataSourceProducer {

    @Produces
    @ApplicationScoped
    public DataSource crearDataSource() {
        PGSimpleDataSource ds = new PGSimpleDataSource();
        ds.setServerNames(new String[] { env("DB_HOST", "db") });
        ds.setPortNumbers(new int[] { Integer.parseInt(env("DB_PORT", "5432")) });
        ds.setDatabaseName(env("DB_NAME", "blossom"));
        ds.setUser(env("DB_USER", "blossom"));
        ds.setPassword(env("DB_PASSWORD", "blossom"));
        return ds;
    }

    public void cerrarDataSource(@Disposes DataSource dataSource) {
        /* El PGSimpleDataSource no maneja pool de conexiones, así que no hace falta cerrarlo a mano. */
    }

    private String env(String key, String defaultValue) {
        String value = System.getenv(key);
        return (value == null || value.isBlank()) ? defaultValue : value;
    }
}