import { render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { CarroContext } from "../contexts/CarroContext.jsx";
import { UsuarioContext } from "../contexts/AuthContext.jsx";
import Torta from "../model/Torta.mjs";
import Contacto from "../pages/Contacto.jsx";
import E404 from "../pages/E404.jsx";
import Inicio from "../pages/Inicio.jsx";
import Login from "../pages/Login.jsx";
import Tortas from "../pages/Tortas.jsx";

const renderWithProviders = (ui, usuario = null) => {
	const value = {
		usuario,
		login: vi.fn(),
		logout: vi.fn(),
		borrarCuenta: vi.fn(),
		actualizarUsuario: vi.fn(),
	};

	const carroValue = {
		carro: { items: [] },
		agregarItem: vi.fn(),
		quitarItem: vi.fn(),
		incrementarItem: vi.fn(),
		disminuirItem: vi.fn(),
		vaciarCarrito: vi.fn(),
		vaciarCarritoSilencioso: vi.fn(),
	};

	return render(
		<UsuarioContext.Provider value={value}>
			<CarroContext.Provider value={carroValue}>
				<MemoryRouter>{ui}</MemoryRouter>
			</CarroContext.Provider>
		</UsuarioContext.Provider>,
	);
};

const usuarioAdmin = {
	id: 1,
	rol: "Admin",
	pnombre: "ANA",
	snombre: "",
	apaterno: "PEREZ",
	amaterno: "",
	correo: "ANA@CORREO.COM",
	direccion: "CALLE AVENIDA 123",
	telefono: "+56912345678",
	fechaRegistro: "2024-01-01T00:00:00.000Z",
	password: "hash",
};

describe("Page render tests", () => {
	beforeEach(() => {
		Torta.tortas = Torta.tortas.map((torta) => new Torta(torta));
	});

	it("renders the home page hero content", () => {
		renderWithProviders(<Inicio />);

		expect(screen.getByText(/repostería artesanal hecha con amor/i)).toBeInTheDocument();
		expect(screen.getByRole("button", { name: /ver catálogo/i })).toBeInTheDocument();
	});

	it("renders the contact form and info", () => {
		renderWithProviders(<Contacto />);

		expect(screen.getByRole("heading", { name: /contacto/i })).toBeInTheDocument();
		expect(screen.getByLabelText(/nombre/i)).toBeInTheDocument();
		expect(screen.getByLabelText(/correo electrónico/i)).toBeInTheDocument();
		expect(screen.getByRole("button", { name: /enviar mensaje/i })).toBeInTheDocument();
	});

	it("renders the login card", () => {
		renderWithProviders(<Login />);

		expect(screen.getByRole("heading", { name: /bienvenido/i })).toBeInTheDocument();
		expect(screen.getByLabelText(/correo/i)).toBeInTheDocument();
		expect(screen.getByLabelText(/contraseña/i)).toBeInTheDocument();
	});

	it("renders the not found page", () => {
		renderWithProviders(<E404 />);

		expect(screen.getByText(/pagina no encontrada/i)).toBeInTheDocument();
		expect(screen.getByRole("button", { name: /volver/i })).toBeInTheDocument();
	});

	it("renders the cakes catalog with admin actions", () => {
		renderWithProviders(<Tortas />, usuarioAdmin);

		expect(screen.getByText(/nuestras tortas/i)).toBeInTheDocument();
		expect(screen.getByText(/categoría:/i)).toBeInTheDocument();
		expect(screen.getByRole("button", { name: /añadir torta/i })).toBeInTheDocument();
		expect(screen.getByText(/torta blueberry/i)).toBeInTheDocument();
	});
});
