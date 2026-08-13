package com.blossom.rest;

import com.blossom.dao.ReservaDAO;
import com.blossom.dto.ApiRespuesta;
import com.blossom.dto.ReservaDTO;
import com.blossom.model.Reserva;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/* API REST con JAX-RS para recibir las consultas y reservas que vienen del formulario de contacto. */
@Path("/contacto")
@RequestScoped
public class ContactoResource {

  private static final Pattern EMAIL_REGEX =
          Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$");

  @Inject
  private ReservaDAO reservaDAO;

  @POST
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  public Response crear(ReservaDTO dto) {
    if (dto == null || dto.getNombre() == null || dto.getNombre().isBlank()
            || dto.getEmail() == null || !EMAIL_REGEX.matcher(dto.getEmail()).matches()
            || dto.getFecha() == null || dto.getFecha().isBlank()
            || dto.getPersonas() < 1) {
      return Response.status(Response.Status.BAD_REQUEST)
              .entity(new ApiRespuesta(false, "Revisá los datos del formulario: nombre, email, fecha y cantidad de personas son obligatorios."))
              .build();
    }

    LocalDate fecha;
    try {
      fecha = LocalDate.parse(dto.getFecha());
    } catch (DateTimeParseException e) {
      return Response.status(Response.Status.BAD_REQUEST)
              .entity(new ApiRespuesta(false, "La fecha ingresada no es válida."))
              .build();
    }

    if (fecha.isBefore(LocalDate.now())) {
      return Response.status(Response.Status.BAD_REQUEST)
              .entity(new ApiRespuesta(false, "La fecha de la reserva no puede ser anterior a hoy."))
              .build();
    }

    Reserva reserva = new Reserva();
    reserva.setNombre(dto.getNombre().trim());
    reserva.setEmail(dto.getEmail().trim());
    reserva.setTelefono(dto.getTelefono());
    reserva.setFecha(fecha);
    reserva.setPersonas(dto.getPersonas());
    reserva.setMensaje(dto.getMensaje());

    try {
      reservaDAO.guardar(reserva);
    } catch (SQLException e) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
              .entity(new ApiRespuesta(false, "Ocurrió un error al guardar tu consulta. Intentá nuevamente más tarde."))
              .build();
    }

    return Response.ok(new ApiRespuesta(true, "¡Gracias, " + reserva.getNombre()
            + "! Recibimos tu consulta y te contactaremos a la brevedad.")).build();
  }
}