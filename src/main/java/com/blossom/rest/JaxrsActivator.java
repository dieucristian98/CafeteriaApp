package com.blossom.rest;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/* Aca Habilitamos el JAX-RS y lo fijamos para todas rutas REST correspondiente a "/api". */
@ApplicationPath("/api")
public class JaxrsActivator extends Application {

}