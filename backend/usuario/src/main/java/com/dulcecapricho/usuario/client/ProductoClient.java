package com.dulcecapricho.usuario.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.dulcecapricho.usuario.dto.ProductoClientResponseDTO;

@FeignClient(name = "dulcecapricho-productos", url = "${params.productos.url}")
public interface ProductoClient {

	@GetMapping("/api/productos/{id}")
	ProductoClientResponseDTO obtenerProductoPorId(@PathVariable("id") Long id);

}
