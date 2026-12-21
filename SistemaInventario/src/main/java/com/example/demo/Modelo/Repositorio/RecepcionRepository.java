package com.example.demo.Modelo.Repositorio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.Modelo.Recepcion;

public interface RecepcionRepository extends JpaRepository<Recepcion , Long> {

	Optional<Recepcion> findBynombreProvedor(String nombreprovedor );
	
	List<Recepcion> findAll();
	
}
