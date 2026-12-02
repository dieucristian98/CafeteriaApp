package com.blossom.dto;

/* DTO para buscar o cancelar una reserva/inscripción con el código y el email con que se hizo. */
public class ConsultaDTO {

  private String codigo;
  private String email;

  public String getCodigo() {
    return codigo;
  }

  public void setCodigo(String codigo) {
    this.codigo = codigo;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }
}
