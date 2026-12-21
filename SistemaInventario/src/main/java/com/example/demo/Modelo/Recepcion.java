package com.example.demo.Modelo;

import jakarta.annotation.Generated;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name="recepcion")
public class Recepcion {

	 @Id
	 @GeneratedValue(strategy = GenerationType.IDENTITY)
	 public Long id;
	 
	 @Column(nullable=false )
	 public String fecha ;
	 
	 
	 @Column(nullable = false )
	 public String nombreProvedor ;
	 
	 @Column(nullable = false)
	 public Integer  cantidad ;
	 
	 @Column(nullable = false)
	 public String nombreProducto ;

	 
	 public Recepcion() {}
	 public Long getId() {
		 return id;
	 }
	 

	 public void setId(Long id) {
		 this.id = id;
	 }

	 public String getFecha() {
		 return fecha;
	 }

	 public void setFecha(String fecha) {
		 this.fecha = fecha;
	 }

	 public String getNombreProvedor() {
		 return nombreProvedor;
	 }

	 public void setNombreProvedor(String nombreProvedor) {
		 this.nombreProvedor = nombreProvedor;
	 }

	 public Integer getCantidad() {
		 return cantidad;
	 }

	 public void setCantidad(Integer cantidad) {
		 this.cantidad = cantidad;
	 }

	 public String getNombreProducto() {
		 return nombreProducto;
	 }

	 public void setNombreProducto(String nombreProducto) {
		 this.nombreProducto = nombreProducto;
	 } 
	 
	 
	 
	 
}
