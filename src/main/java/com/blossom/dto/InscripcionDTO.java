package com.blossom.dto;

/* DTO para parsear lo que manda el formulario de inscripción a un evento. */
public class InscripcionDTO {

  private String nombre;
  private String email;
  private String telefono;
  private int lugares;

  public String getNombre() {
    return nombre;
  }

  public void setNombre(String nombre) {
    this.nombre = nombre;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public String getTelefono() {
    return telefono;
  }

  public void setTelefono(String telefono) {
    this.telefono = telefono;
  }

  public int getLugares() {
    return lugares;
  }

  public void setLugares(int lugares) {
    this.lugares = lugares;
  }
}
