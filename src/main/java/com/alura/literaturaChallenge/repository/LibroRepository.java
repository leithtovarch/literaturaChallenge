package com.alura.literaturaChallenge.repository;

import com.alura.literaturaChallenge.model.Libro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LibroRepository extends JpaRepository<Libro, Long>{

    Optional<Libro> findByTituloContainsIgnoreCase(String titulo);

    Optional<Libro> findByTituloIgnoreCase(String titulo);

    List<Libro> findByIdioma(String idioma);
}