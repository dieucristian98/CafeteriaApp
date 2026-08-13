package com.blossom.model;

public class Suscriptor {

  private Integer id;
  private String email;

  public Suscriptor() {
  }

  public Suscriptor(String email) {
    this.email = email;
  }

  public Integer getId() {
    return id;
  }

  public void setId(Integer id) {
    this.id = id;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }
}