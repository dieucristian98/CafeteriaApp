package com.blossom.model;

import java.time.LocalDate;

public class DiaCerrado {

  private LocalDate fecha;
  private String motivo;

  public DiaCerrado() {
  }

  public DiaCerrado(LocalDate fecha, String motivo) {
    this.fecha = fecha;
    this.motivo = motivo;
  }

  public LocalDate getFecha() {
    return fecha;
  }

  public void setFecha(LocalDate fecha) {
    this.fecha = fecha;
  }

  public String getMotivo() {
    return motivo;
  }

  public void setMotivo(String motivo) {
    this.motivo = motivo;
  }
}
