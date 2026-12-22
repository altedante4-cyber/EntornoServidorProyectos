package com.example.demo.Servicio;

import java.util.ArrayList;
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
	 
	 public boolean borrarRecepcion(Recepcion recepcion) {
		 	Recepcion r = encontrarRecepcion(recepcion.id);
		 	
		 	if(r == null ) {
		 		return false ;
		 	}
		 	
		 	repositorio.delete(r);
		 	return true ;
	 }
	 
	 public Recepcion encontrarRecepcion(Long idrecepcion) {
		    return repositorio.findById(idrecepcion).orElse(null);
		}
	 
	 
	

}
