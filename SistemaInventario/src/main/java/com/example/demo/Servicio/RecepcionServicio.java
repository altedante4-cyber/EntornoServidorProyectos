package com.example.demo.Servicio;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.demo.Modelo.Recepcion;
import com.example.demo.Modelo.Repositorio.RecepcionRepository;

@Service
public class RecepcionServicio {

	 private final RecepcionRepository repositorio ;
	 
	 public RecepcionServicio(RecepcionRepository repositorio ) {
		 this.repositorio = repositorio ;
	 }
	 
	 public Optional<Recepcion> obtenerRecepcion(Recepcion recepcion){
		 return repositorio.findBynombreProvedor(recepcion.getNombreProducto());
	 }
	 
	 public Recepcion guardarRecepcion(Recepcion recepcion) {
		 return repositorio.save(recepcion);
	 }
	 
	 public List<Recepcion> listarRecepcion(){
		 return repositorio.findAll();
	 }
}
