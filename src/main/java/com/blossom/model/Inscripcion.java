package com.blossom.model;

import java.time.LocalDateTime;

/* Inscripción de una persona (o grupo) a un evento. Estados: confirmada, espera, cancelada. */
public class Inscripcion {

  public static final String CONFIRMADA = "confirmada";
  public static final String ESPERA = "espera";
  public static final String CANCELADA = "cancelada";

  private Integer id;
  private Integer eventoId;
  private String eventoTitulo;
  private String codigo;
  private String nombre;
  private String email;
  private String telefono;
  private int lugares;
  private String estado;
  private LocalDateTime creadoEn;

  public Integer getId() {
    return id;
  }

  public void setId(Integer id) {
    this.id = id;
  }

  public Integer getEventoId() {
    return eventoId;
  }

  public void setEventoId(Integer eventoId) {
    this.eventoId = eventoId;
  }

  public String getEventoTitulo() {
    return eventoTitulo;
  }

  public void setEventoTitulo(String eventoTitulo) {
    this.eventoTitulo = eventoTitulo;
  }

  public String getCodigo() {
    return codigo;
  }

  public void setCodigo(String codigo) {
    this.codigo = codigo;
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

  public int getLugares() {
    return lugares;
  }

  public void setLugares(int lugares) {
    this.lugares = lugares;
  }

  public String getEstado() {
    return estado;
  }

  public void setEstado(String estado) {
    this.estado = estado;
  }

  public LocalDateTime getCreadoEn() {
    return creadoEn;
  }

  public void setCreadoEn(LocalDateTime creadoEn) {
    this.creadoEn = creadoEn;
  }
}
