package com.blossom.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Reserva {

  private Integer id;
  private String nombre;
  private String email;
  private String telefono;
  private String codigo;
  private LocalDate fecha;
  private LocalTime hora;
  private int personas;
  private String mensaje;
  private String estado;
  private java.time.LocalDateTime creadoEn;

  public Reserva() {
  }

  public String getCodigo() {
    return codigo;
  }

  public void setCodigo(String codigo) {
    this.codigo = codigo;
  }

  public LocalTime getHora() {
    return hora;
  }

  public void setHora(LocalTime hora) {
    this.hora = hora;
  }

  /* Para mostrar la hora en los JSP como "09:30" (el toString de LocalTime ya lo hace, pero así queda explícito). */
  public String getHoraTexto() {
    return hora != null ? hora.toString() : "";
  }

  public String getEstado() {
    return estado;
  }

  public void setEstado(String estado) {
    this.estado = estado;
  }

  public java.time.LocalDateTime getCreadoEn() {
    return creadoEn;
  }

  public void setCreadoEn(java.time.LocalDateTime creadoEn) {
    this.creadoEn = creadoEn;
  }

  public Integer getId() {
    return id;
  }

  public void setId(Integer id) {
    this.id = id;
  }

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

  public LocalDate getFecha() {
    return fecha;
  }

  public void setFecha(LocalDate fecha) {
    this.fecha = fecha;
  }

  public int getPersonas() {
    return personas;
  }

  public void setPersonas(int personas) {
    this.personas = personas;
  }

  public String getMensaje() {
    return mensaje;
  }

  public void setMensaje(String mensaje) {
    this.mensaje = mensaje;
  }
}