package com.blossom.rest;

import com.blossom.dao.InscripcionDAO;
import com.blossom.dao.ReservaDAO;
import com.blossom.dto.ApiRespuesta;
import com.blossom.dto.ConsultaDTO;
import com.blossom.model.Inscripcion;
import com.blossom.model.Reserva;
import com.blossom.util.AgendaException;
import com.blossom.util.Codigos;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonObjectBuilder;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.sql.SQLException;

/* Autogestión: cualquier persona puede consultar o cancelar su reserva de mesa (código BLS-...) o su inscripción a un evento con el código y el email con que la hizo. Se usa POST para que el email no viaje en la URL. */
@Path("/mi-reserva")
@RequestScoped
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class MiReservaResource {

  @Inject
  private ReservaDAO reservaDAO;

  @Inject
  private InscripcionDAO inscripcionDAO;

  @POST
  @Path("/buscar")
  public Response buscar(ConsultaDTO dto) {
    if (!datosCompletos(dto)) {
      return error(Response.Status.BAD_REQUEST, "Ingresá el código y el email de tu reserva.");
    }
    String codigo = Codigos.normalizar(dto.getCodigo());
    String email = dto.getEmail().trim();

    try {
      if (codigo.startsWith("EVT-")) {
        Inscripcion i = inscripcionDAO.buscarPorCodigoYEmail(codigo, email);
        if (i != null) {
          return Response.ok(Json.createObjectBuilder()
                  .add("ok", true)
                  .add("tipo", "evento")
                  .add("codigo", i.getCodigo())
                  .add("titulo", i.getEventoTitulo())
                  .add("nombre", i.getNombre())
                  .add("lugares", i.getLugares())
                  .add("estado", i.getEstado())
                  .build()).build();
        }
      } else {
        Reserva r = reservaDAO.buscarPorCodigoYEmail(codigo, email);
        if (r != null) {
          JsonObjectBuilder o = Json.createObjectBuilder()
                  .add("ok", true)
                  .add("tipo", "mesa")
                  .add("codigo", r.getCodigo())
                  .add("nombre", r.getNombre())
                  .add("fecha", r.getFecha().toString())
                  .add("hora", r.getHora().toString())
                  .add("personas", r.getPersonas())
                  .add("estado", r.getEstado());
          return Response.ok(o.build()).build();
        }
      }
      return error(Response.Status.NOT_FOUND, "No encontramos ninguna reserva con ese código y email.");
    } catch (SQLException e) {
      return error(Response.Status.INTERNAL_SERVER_ERROR, "No pudimos consultar tu reserva. Intentá de nuevo en un momento.");
    }
  }

  @POST
  @Path("/cancelar")
  public Response cancelar(ConsultaDTO dto) {
    if (!datosCompletos(dto)) {
      return error(Response.Status.BAD_REQUEST, "Ingresá el código y el email de tu reserva.");
    }
    String codigo = Codigos.normalizar(dto.getCodigo());
    String email = dto.getEmail().trim();

    try {
      if (codigo.startsWith("EVT-")) {
        inscripcionDAO.cancelarPorCliente(codigo, email);
      } else {
        reservaDAO.cancelarPorCliente(codigo, email);
      }
      return Response.ok(new ApiRespuesta(true, "Tu reserva fue cancelada. ¡Gracias por avisarnos!")).build();
    } catch (AgendaException e) {
      return error(Response.Status.CONFLICT, e.getMessage());
    } catch (SQLException e) {
      return error(Response.Status.INTERNAL_SERVER_ERROR, "No pudimos cancelar tu reserva. Intentá de nuevo en un momento.");
    }
  }

  private boolean datosCompletos(ConsultaDTO dto) {
    return dto != null && dto.getCodigo() != null && !dto.getCodigo().isBlank()
            && dto.getEmail() != null && !dto.getEmail().isBlank();
  }

  private Response error(Response.Status status, String mensaje) {
    return Response.status(status).entity(new ApiRespuesta(false, mensaje)).build();
  }
}
