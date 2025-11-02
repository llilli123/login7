package com.ejemplo2.login7.repo;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ejemplo2.login7.model.UserAccount;

// Esta interfaz define el "Repositorio" para la entidad UserAccount.
// Un repositorio es la capa que maneja el acceso a la base de datos.
// Con Spring Data JPA no necesitamos escribir la implementación, 
// Spring genera el código automáticamente en tiempo de ejecución.
public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
  // Método personalizado para buscar un usuario por su username.
  // El "Optional" representa que puede o no existir ese usuario en la BD.
  Optional<UserAccount> findByUsername(String username);
}