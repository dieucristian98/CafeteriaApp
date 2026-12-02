package com.blossom.model;

import java.sql.Date;
import java.sql.Time;

public class Evento {

  private Integer id;
  private String titulo;
  private String descripcion;
  private Date fecha;
  private Time hora;
  private int cupos;
  private int ocupados;
  private int enEspera;
  private String imagen;

  public Integer getId() {
    return id;
  }

  public void setId(Integer id) {
    this.id = id;
  }

  public String getTitulo() {
    return titulo;
  }

  public void setTitulo(String titulo) {
    this.titulo = titulo;
  }

  public String getDescripcion() {
    return descripcion;
  }

  public void setDescripcion(String descripcion) {
    this.descripcion = descripcion;
  }

  public Date getFecha() {
    return fecha;
  }

  public void setFecha(Date fecha) {
    this.fecha = fecha;
  }

  public String getImagen() {
    return imagen;
  }

  public void setImagen(String imagen) {
    this.imagen = imagen;
  }

  public Time getHora() {
    return hora;
  }

  public void setHora(Time hora) {
    this.hora = hora;
  }

  public int getCupos() {
    return cupos;
  }

  public void setCupos(int cupos) {
    this.cupos = cupos;
  }

  /* Lugares ya confirmados (suma de los "lugares" de las inscripciones confirmadas). */
  public int getOcupados() {
    return ocupados;
  }

  public void setOcupados(int ocupados) {
    this.ocupados = ocupados;
  }

  public int getEnEspera() {
    return enEspera;
  }

  public void setEnEspera(int enEspera) {
    this.enEspera = enEspera;
  }

  public int getDisponibles() {
    return Math.max(0, cupos - ocupados);
  }

  public String getHoraTexto() {
    return hora != null ? hora.toString().substring(0, 5) : "";
  }
}
