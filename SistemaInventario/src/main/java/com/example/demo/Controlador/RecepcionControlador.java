package com.example.demo.Controlador;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.Modelo.Recepcion;
import com.example.demo.Servicio.RecepcionServicio;

@Controller
public class RecepcionControlador {

	private final RecepcionServicio recepcionservicio ; 
	
	public RecepcionControlador(RecepcionServicio recepcion ) {
		 this.recepcionservicio = recepcion ; 
	}
	@GetMapping("/")
	public String inicioRecepcion(Model model) {
		model.addAttribute("Recepcion", new Recepcion());
		
		return "recepcion";
	}
	
	@PostMapping("/guardar")
	public String guardarRecepcion(@ModelAttribute("Recepcion") Recepcion recepcion , Model model  , RedirectAttributes redirect) {
		
		Recepcion guardar = recepcionservicio.guardarRecepcion(recepcion);
		
		if(guardar == null ) {
			redirect.addFlashAttribute("guardado","no se ha podido guardar en la base de datos");
		}
	redirect.addFlashAttribute("guardado", "se ha guardado correctamente en la base de datos");
		
		return "redirect:/listarstock";
	
	}
	
	@GetMapping("/guardado")
	public String guardarRecepcion() {
		return "info-guardado";
	}
	
	@GetMapping("/listarstock")
	public String listarStock(Model model) {
		model.addAttribute("listastock",recepcionservicio.listarRecepcion());
		return "stock";
	}
	
	@GetMapping("/borrarelemento/{idelemento}")
	public String borrarElemento(@PathVariable("idelemento")String elemento , Model model ) {
		Long convertir = Long.valueOf(elemento);	
		Recepcion r = recepcionservicio.encontrarRecepcion(convertir);
		
		boolean borrar = recepcionservicio.borrarRecepcion(r);
		
		if(!borrar) model.addAttribute("borrado","no se ha podido borrar elemento");
		
		 model.addAttribute("borrado","Se ha borrado correctamente"); 
		 return "redirect:/listarstock";
	}

	
	
}
