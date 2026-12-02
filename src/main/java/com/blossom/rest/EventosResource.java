package com.blossom.rest;

import com.blossom.dao.EventoDAO;
import com.blossom.dao.InscripcionDAO;
import com.blossom.dto.ApiRespuesta;
import com.blossom.dto.InscripcionDTO;
import com.blossom.model.Evento;
import com.blossom.model.Inscripcion;
import com.blossom.util.AgendaConfig;
import com.blossom.util.AgendaException;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/* API REST del calendario de eventos: listado por rango de fechas (con cupos) e inscripción a un evento. */
@Path("/eventos")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
public class EventosResource {

  private static final Pattern EMAIL_REGEX =
          Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$");
  private static final int MAX_LUGARES_POR_INSCRIPCION = 6;

  @Inject
  private EventoDAO eventoDAO;

  @Inject
  private InscripcionDAO inscripcionDAO;

  @GET
  public Response listar(@QueryParam("desde") String desde, @QueryParam("hasta") String hasta) {
    LocalDate d;
    LocalDate h;
    try {
      d = LocalDate.parse(desde);
      h = LocalDate.parse(hasta);
    } catch (DateTimeParseException | NullPointerException e) {
      return error(Response.Status.BAD_REQUEST, "Los parámetros desde y hasta deben tener el formato AAAA-MM-DD.");
    }
    if (h.isBefore(d) || d.plusDays(100).isBefore(h)) {
      return error(Response.Status.BAD_REQUEST, "El rango de fechas no es válido.");
    }

    try {
      JsonArrayBuilder arr = Json.createArrayBuilder();
      for (Evento e : eventoDAO.listarEntre(d, h)) {
        arr.add(Json.createObjectBuilder()
                .add("id", e.getId())
                .add("titulo", e.getTitulo())
                .add("descripcion", e.getDescripcion() == null ? "" : e.getDescripcion())
                .add("fecha", e.getFecha().toString())
                .add("hora", e.getHoraTexto())
                .add("imagen", e.getImagen())
                .add("cupos", e.getCupos())
                .add("disponibles", e.getDisponibles())
                .add("enEspera", e.getEnEspera()));
      }
      return Response.ok(Json.createObjectBuilder().add("hoy", AgendaConfig.hoy().toString()).add("eventos", arr).build()).build();
    } catch (SQLException ex) {
      return error(Response.Status.INTERNAL_SERVER_ERROR, "No pudimos cargar los eventos en este momento.");
    }
  }

  @POST
  @Path("/{id}/inscripciones")
  @Consumes(MediaType.APPLICATION_JSON)
  public Response inscribir(@PathParam("id") int id, InscripcionDTO dto) {
    if (dto == null || dto.getNombre() == null || dto.getNombre().isBlank() || dto.getNombre().length() > 150
            || dto.getEmail() == null || !EMAIL_REGEX.matcher(dto.getEmail().trim()).matches()
            || dto.getLugares() < 1 || dto.getLugares() > MAX_LUGARES_POR_INSCRIPCION) {
      return error(Response.Status.BAD_REQUEST, "Revisá los datos: nombre, email y entre 1 y "
              + MAX_LUGARES_POR_INSCRIPCION + " lugares.");
    }
    String telefono = dto.getTelefono() == null ? null : dto.getTelefono().trim();
    if (telefono != null && (telefono.length() > 50)) {
      return error(Response.Status.BAD_REQUEST, "El teléfono es demasiado largo.");
    }

    try {
      Inscripcion i = inscripcionDAO.inscribir(id, dto.getNombre().trim(), dto.getEmail().trim(),
              telefono == null || telefono.isEmpty() ? null : telefono, dto.getLugares());
      boolean enEspera = Inscripcion.ESPERA.equals(i.getEstado());
      return Response.status(Response.Status.CREATED).entity(Json.createObjectBuilder()
              .add("ok", true)
              .add("estado", i.getEstado())
              .add("codigo", i.getCodigo())
              .add("mensaje", enEspera
                      ? "El evento está completo, pero te anotamos en la lista de espera. Si se libera un lugar te confirmamos automáticamente."
                      : "¡Lugar reservado, " + i.getNombre() + "! Te esperamos.")
              .build()).build();
    } catch (AgendaException e) {
      return error(Response.Status.CONFLICT, e.getMessage());
    } catch (SQLException e) {
      return error(Response.Status.INTERNAL_SERVER_ERROR, "No pudimos registrar tu inscripción. Intentá nuevamente más tarde.");
    }
  }

  private Response error(Response.Status status, String mensaje) {
    return Response.status(status).entity(new ApiRespuesta(false, mensaje)).build();
  }
}
