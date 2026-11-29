package cl.dulcecapricho.productos.util;

public final class Precios {
	private Precios() {
	}

	/** Aplica un % de descuento a un precio en CLP (redondeado al peso). */
	public static int conDescuento(int precio, int porcentaje) {
		if (porcentaje <= 0)
			return precio;
		return (int) Math.round(precio * (100 - porcentaje) / 100.0);
	}
}
