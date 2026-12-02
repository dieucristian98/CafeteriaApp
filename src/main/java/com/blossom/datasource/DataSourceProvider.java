package com.blossom.datasource;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;

/* Pool de conexiones a PostgreSQL (HikariCP), configurado con las variables de entorno (las que pasan Docker Compose o Railway). O sea antes cada consulta abría una conexión nueva pero ahora con el pool se reutilizan, que es lo que más acelera la app y evita que se cuelgue cuando hay muchas visitas juntas. */
public final class DataSourceProvider {

    private static volatile HikariDataSource dataSource;

    private DataSourceProvider() {
    }

    public static DataSource get() {
        HikariDataSource ds = dataSource;
        if (ds == null) {
            synchronized (DataSourceProvider.class) {
                ds = dataSource;
                if (ds == null) {
                    ds = crear();
                    dataSource = ds;
                }
            }
        }
        return ds;
    }

    public static synchronized void cerrar() {
        if (dataSource != null) {
            dataSource.close();
            dataSource = null;
        }
    }

    private static HikariDataSource crear() {
        HikariConfig cfg = new HikariConfig();
        cfg.setPoolName("blossom");
        cfg.setDriverClassName("org.postgresql.Driver");
        cfg.setJdbcUrl("jdbc:postgresql://" + env("DB_HOST", "db") + ":" + env("DB_PORT", "5432") + "/" + env("DB_NAME", "blossom"));
        cfg.setUsername(env("DB_USER", "blossom"));
        cfg.setPassword(env("DB_PASSWORD", "blossom"));

        /* Pool chico: alcanza para esta app y gasta poca memoria en la base. */
        cfg.setMaximumPoolSize(Integer.parseInt(env("DB_POOL_MAX", "8")));
        cfg.setMinimumIdle(0);
        cfg.setIdleTimeout(120_000);
        cfg.setMaxLifetime(600_000);

        /* Si la base está dormida (Railway serverless) se espera a que despierte en vez de fallar al instante,
        y la app arranca igual aunque la base todavía no responda. */
        cfg.setConnectionTimeout(Long.parseLong(env("DB_CONNECT_TIMEOUT_MS", "20000")));
        cfg.setInitializationFailTimeout(-1);

        cfg.addDataSourceProperty("tcpKeepAlive", "true");
        cfg.addDataSourceProperty("connectTimeout", "10");
        return new HikariDataSource(cfg);
    }

    private static String env(String key, String defecto) {
        String v = System.getenv(key);
        return (v == null || v.isBlank()) ? defecto : v;
    }
}
