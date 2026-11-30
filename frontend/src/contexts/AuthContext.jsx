import { createContext, useEffect, useState } from "react";
import Usuario from "../model/Usuario.mjs";
import { Api } from "../utils/Api.mjs";

export const UsuarioContext = createContext({
	usuario: null,
	login: async () => false,
	logout: () => { },
	borrarCuenta: () => { },
	actualizarUsuario: () => null,
});

export function UsuarioProvider({ children }) {
	useEffect(() => {
		Usuario.cargarUsuarios().catch(() => { });
	}, []);

	const [usuario, setUsuario] = useState(null);

	async function login({ email, password }) {
		if (!email || !password)
			return false;
		try {
			const response = await fetch(`${Api.API.usuarios}/api/usuarios/login`, {
				method: "POST",
				headers: { "Content-Type": "application/json" },
				body: JSON.stringify({ correo: email, password }),
			});
			if (!response.ok)
				return false;
			const data = await response.json();
			let rol = Usuario.Rol.Regular;
			try {
				await Api.admins.obtener(data.idUsuario);
				rol = Usuario.Rol.Admin;
			} catch {}
			const usuarioSesion = {
				id: data.idUsuario,
				rol,
				pnombre: data.primerNombre,
				snombre: data.segundoNombre ?? "",
				apaterno: data.apellidoPaterno,
				amaterno: data.apellidoMaterno,
				correo: data.correo,
				direccion: data.direccion,
				fechaRegistro: data.fechaRegistro,
				password: "",
			};
			setUsuario(usuarioSesion);
			return true;
		} catch {
			return false;
		}
	}

	function logout() {
		setUsuario(null);
	}

	async function borrarCuenta() {
		if (!usuario)
			return;
		await Usuario.eliminarPorId(usuario.id);
		setUsuario(null);
	}

	async function actualizarUsuario(datosActualizados) {
		if (!usuario)
			return null;
		const usuarioActualizado = await Usuario.actualizarPorId(usuario.id, datosActualizados);
		if (!usuarioActualizado)
			return null;
		const sesion = usuarioActualizado.toJSON();
		setUsuario(sesion);
		return sesion;
	}

	return (
		<UsuarioContext.Provider value={{ usuario, login, logout, borrarCuenta, actualizarUsuario }}>
			{children}
		</UsuarioContext.Provider>
	);
}
