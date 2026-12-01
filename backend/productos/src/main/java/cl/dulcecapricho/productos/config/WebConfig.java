package cl.dulcecapricho.productos.config;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import cl.dulcecapricho.productos.service.ImagenService;
import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {
	private final ImagenService imagenes;

	@Value("${app.cors.origins:http://localhost:5173}")
	private String[] origenesPermitidos;

	/** Permite que el front (Vite) llame a la API desde otro puerto. */
	@Override
	public void addCorsMappings(CorsRegistry registry) {
		registry.addMapping("/api/**")
			.allowedOrigins(origenesPermitidos)
			.allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
			.allowedHeaders("*");
	}

	/** Sirve las imágenes subidas en GET /imagenes/{archivo}. */
	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		String ubicacion = imagenes.getDirectorio().toUri().toString();
		if (!ubicacion.endsWith("/"))
			ubicacion += "/";
		registry.addResourceHandler(ImagenService.PREFIJO + "**")
			.addResourceLocations(ubicacion)
			// el nombre del archivo es un UUID que nunca se reutiliza, se puede cachear bastante
			.setCacheControl(CacheControl.maxAge(Duration.ofDays(30)).cachePublic());
	}
}
