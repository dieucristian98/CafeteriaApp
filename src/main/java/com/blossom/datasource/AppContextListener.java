package com.blossom.datasource;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/* Al arrancar, abre el pool en segundo plano (así la primera visita no paga ese costo) y al apagar lo cierra. */
@WebListener
public class AppContextListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        Thread calentar = new Thread(() -> {
            try {
                DataSourceProvider.get().getConnection().close();
            } catch (Exception e) {
                sce.getServletContext().log("La base todavía no responde; el pool reintenta en la primera consulta: " + e.getMessage());
            }
        }, "blossom-pool-warmup");
        calentar.setDaemon(true);
        calentar.start();
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        DataSourceProvider.cerrar();
    }
}
