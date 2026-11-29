package cl.dulcecapricho.productos.model;

/**
 * Los nombres coinciden exactamente con los que usa el front (Torta.Categoria),
 * así el JSON viaja como "Frutales", "Especiales" o "Individuales" sin conversiones.
 */
public enum Categoria {
	Frutales,
	Especiales,
	Individuales
}
