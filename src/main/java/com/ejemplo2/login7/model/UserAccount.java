package com.ejemplo2.login7.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;


// Indica a JPA/Hibernate que esta clase es una ENTIDAD persistente, se usa para mapear a una tabla de base de datos.
@Entity
// Define el nombre de la tabla y restricciones únicas.
@Table(name = "users", uniqueConstraints = @UniqueConstraint(columnNames = "username"))
public class UserAccount {
    @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  // Columna obligatoria (NOT NULL), hasta 100 caracteres
  @Column(nullable = false, length = 100)
  private String username;

  @Column(nullable = false, length = 200)
  private String password; // para demo usaremos {noop}password

  @Column(nullable = false, length = 100)
  private String roles; // "USER" o "ADMIN"

  @Column(nullable = false)
  private boolean enabled = true;

  // --- Getters y Setters ---
  // Necesarios para que JPA y el framework puedan leer/escribir los campos 
  // A diferencia de C#, en Java no se pueden exponer los campos directamente
  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public String getUsername() { return username; }
  public void setUsername(String username) { this.username = username; }
  public String getPassword() { return password; }
  public void setPassword(String password) { this.password = password; }
  public String getRoles() { return roles; }
  public void setRoles(String roles) { this.roles = roles; }
  public boolean isEnabled() { return enabled; }
  public void setEnabled(boolean enabled) { this.enabled = enabled; }

}
