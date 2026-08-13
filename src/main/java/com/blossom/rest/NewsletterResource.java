package com.blossom.rest;

import com.blossom.dao.SuscriptorDAO;
import com.blossom.dto.ApiRespuesta;
import com.blossom.dto.SuscriptorDTO;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.sql.SQLException;
import java.util.regex.Pattern;

/* API REST para manejar las suscripciones al newsletter. */
@Path("/newsletter")
@RequestScoped
public class NewsletterResource {

  private static final Pattern EMAIL_REGEX =
          Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$");

  @Inject
  private SuscriptorDAO suscriptorDAO;

  @POST
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  public Response suscribir(SuscriptorDTO dto) {
    if (dto == null || dto.getEmail() == null || !EMAIL_REGEX.matcher(dto.getEmail()).matches()) {
      return Response.status(Response.Status.BAD_REQUEST)
              .entity(new ApiRespuesta(false, "Ingresá un email válido para suscribirte."))
              .build();
    }

    try {
      suscriptorDAO.guardar(dto.getEmail().trim());
    } catch (SQLException e) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
              .entity(new ApiRespuesta(false, "No pudimos completar la suscripción. Probá de nuevo más tarde."))
              .build();
    }

    return Response.ok(new ApiRespuesta(true, "¡Listo! Ya estás suscripto a las novedades de Blossom.")).build();
  }
}