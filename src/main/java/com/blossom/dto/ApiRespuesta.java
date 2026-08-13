package com.blossom.dto;

/* DTO para devolver todos los JSONs de contacto y newsletter con el mismo formato. */
public class ApiRespuesta {

  private boolean ok;
  private String mensaje;

  public ApiRespuesta() {
  }

  public ApiRespuesta(boolean ok, String mensaje) {
    this.ok = ok;
    this.mensaje = mensaje;
  }

  public boolean isOk() {
    return ok;
  }

  public void setOk(boolean ok) {
    this.ok = ok;
  }

  public String getMensaje() {
    return mensaje;
  }

  public void setMensaje(String mensaje) {
    this.mensaje = mensaje;
  }
}