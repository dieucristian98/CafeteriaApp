package com.blossom.rest;

import com.blossom.dto.ApiRespuesta;
import com.blossom.dto.ReservaDTO;
import com.blossom.model.Reserva;
import com.blossom.service.AgendaService;
import com.blossom.util.AgendaConfig;
import com.blossom.util.AgendaException;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObjectBuilder;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/* API REST de la agenda de reservas de mesa: disponibilidad por día, horarios libres de un día y alta de la reserva. */
@Path("/reservas")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
public class ReservasResource {

  private static final Pattern EMAIL_REGEX =
          Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$");

  @Inject
  private AgendaService agenda;

  /* Parámetros de la agenda para que el frontend no los tenga duplicados. */
  @GET
  @Path("/config")
  public Response config() {
    return Response.ok(Json.createObjectBuilder()
            .add("maxPersonas", AgendaConfig.MAX_PERSONAS_RESERVA)
            .add("capacidadPorFranja", AgendaConfig.CAPACIDAD_POR_FRANJA)
            .add("diasAdelante", AgendaConfig.DIAS_ADELANTE)
            .add("hoy", AgendaConfig.hoy().toString())
            .add("apertura", AgendaConfig.APERTURA.toString())
            .add("cierre", AgendaConfig.CIERRE.toString())
            .build()).build();
  }

  @GET
  @Path("/disponibilidad")
  public Response disponibilidad(@QueryParam("mes") String mes, @QueryParam("personas") Integer personas) {
    YearMonth ym;
    try {
      ym = YearMonth.parse(mes);
    } catch (DateTimeParseException | NullPointerException e) {
      return error(Response.Status.BAD_REQUEST, "El mes debe tener el formato AAAA-MM.");
    }
    int cant = personas == null ? 1 : personas;

    try {
      JsonArrayBuilder arr = Json.createArrayBuilder();
      for (AgendaService.Dia d : agenda.diasDelMes(ym, cant)) {
        JsonObjectBuilder o = Json.createObjectBuilder()
                .add("fecha", d.fecha().toString())
                .add("estado", d.estado());
        if (d.motivo() != null) {
          o.add("motivo", d.motivo());
        }
        arr.add(o);
      }
      return Response.ok(Json.createObjectBuilder().add("mes", ym.toString()).add("dias", arr).build()).build();
    } catch (SQLException e) {
      return error(Response.Status.INTERNAL_SERVER_ERROR, "No pudimos consultar la agenda. Intentá de nuevo en un momento.");
    }
  }

  @GET
  @Path("/horarios")
  public Response horarios(@QueryParam("fecha") String fecha, @QueryParam("personas") Integer personas) {
    LocalDate f;
    try {
      f = LocalDate.parse(fecha);
    } catch (DateTimeParseException | NullPointerException e) {
      return error(Response.Status.BAD_REQUEST, "La fecha no es válida.");
    }
    int cant = personas == null ? 1 : personas;

    try {
      AgendaService.HorariosDia h = agenda.horariosDelDia(f, cant);
      JsonArrayBuilder arr = Json.createArrayBuilder();
      for (AgendaService.Franja fr : h.franjas()) {
        arr.add(Json.createObjectBuilder()
                .add("hora", fr.hora().toString())
                .add("libres", fr.libres())
                .add("estado", fr.estado()));
      }
      JsonObjectBuilder o = Json.createObjectBuilder()
              .add("fecha", h.fecha().toString())
              .add("estado", h.estadoDia())
              .add("franjas", arr);
      if (h.motivo() != null) {
        o.add("motivo", h.motivo());
      }
      return Response.ok(o.build()).build();
    } catch (SQLException e) {
      return error(Response.Status.INTERNAL_SERVER_ERROR, "No pudimos consultar los horarios. Intentá de nuevo en un momento.");
    }
  }

  @POST
  @Consumes(MediaType.APPLICATION_JSON)
  public Response crear(ReservaDTO dto) {
    if (dto == null || dto.getNombre() == null || dto.getNombre().isBlank() || dto.getNombre().length() > 150
            || dto.getEmail() == null || !EMAIL_REGEX.matcher(dto.getEmail().trim()).matches()
            || dto.getFecha() == null || dto.getHora() == null || dto.getPersonas() < 1) {
      return error(Response.Status.BAD_REQUEST,
              "Revisá los datos: nombre, email, día, horario y cantidad de personas son obligatorios.");
    }

    LocalDate fecha;
    LocalTime hora;
    try {
      fecha = LocalDate.parse(dto.getFecha());
      hora = LocalTime.parse(dto.getHora());
    } catch (DateTimeParseException e) {
      return error(Response.Status.BAD_REQUEST, "El día o el horario elegido no es válido.");
    }

    String telefono = dto.getTelefono() == null ? null : dto.getTelefono().trim();
    String mensaje = dto.getMensaje() == null ? null : dto.getMensaje().trim();
    if ((telefono != null && telefono.length() > 50) || (mensaje != null && mensaje.length() > 500)) {
      return error(Response.Status.BAD_REQUEST, "El teléfono o el mensaje son demasiado largos.");
    }

    try {
      Reserva r = agenda.reservar(dto.getNombre().trim(), dto.getEmail().trim(),
              telefono == null || telefono.isEmpty() ? null : telefono, fecha, hora, dto.getPersonas(),
              mensaje == null || mensaje.isEmpty() ? null : mensaje);
      return Response.status(Response.Status.CREATED).entity(Json.createObjectBuilder()
              .add("ok", true)
              .add("mensaje", "¡Listo, " + r.getNombre() + "! Tu mesa está reservada.")
              .add("codigo", r.getCodigo())
              .add("fecha", r.getFecha().toString())
              .add("hora", r.getHora().toString())
              .add("personas", r.getPersonas())
              .build()).build();
    } catch (AgendaException e) {
      return error(Response.Status.CONFLICT, e.getMessage());
    } catch (SQLException e) {
      return error(Response.Status.INTERNAL_SERVER_ERROR, "Ocurrió un error al guardar tu reserva. Intentá nuevamente más tarde.");
    }
  }

  private Response error(Response.Status status, String mensaje) {
    return Response.status(status).entity(new ApiRespuesta(false, mensaje)).build();
  }
}
