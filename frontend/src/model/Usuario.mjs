import { encriptarPassword } from "../utils/Validacion.mjs";
import { Api } from "../utils/Api.mjs";

const _ADMIN_CORREO = "ADMIN@DULCECAPRICHO.COM";
const _ADMIN_PASSWORD = "7fcf4ba391c48784edde599889d6e3f1e47a27db36ecc050cc92f259bfac38afad2c68a1ae804d77075e8fb722503f3eca2b2c1006ee6f6c7b7628cb45fffd1d";

class RolUsuario {
	static #roles = {
		Admin: "Admin",
		Regular: "Regular"
	};

	static get Admin() { return this.#roles.Admin; }
	static get Regular() { return this.#roles.Regular; }

	static esRol(rol) {
		if (typeof rol !== "string")
			throw new Error("'rol' debe ser de tipo string");
		return this.#roles[rol] != null;
	}
}

export default class Usuario {
	static Rol = RolUsuario;

	static usuarios = [
		{
			id: 1,
			rol: this.Rol.Admin,
			pnombre: "ADMIN",
			snombre: "",
			apaterno: "",
			amaterno: "",
			correo: _ADMIN_CORREO,
			direccion: "",
			telefono: "",
			fechaRegistro: new Date(Date.UTC(2024, 0, 1)).toISOString(),
			password: _ADMIN_PASSWORD // admin123
		}
	];

	#id; #password;
	constructor({
		id = null,
		rol = Rol.Regular,
		pnombre,
		snombre = "",
		apaterno = "",
		amaterno = "",
		correo,
		direccion = "",
		telefono = "",
		fechaRegistro = new Date(Date.now()).toISOString(),
		password
	}) {
		if (typeof id === "string")
			id = Number(id);

		if (id && typeof id !== "number")
			throw new Error("'id' debe ser de tipo númerico");
		else if (typeof pnombre !== "string")
			throw new Error("'pnombre' debe ser de tipo string");
		else if (typeof snombre !== "string")
			throw new Error("'snombre' debe ser de tipo string");
		else if (typeof apaterno !== "string")
			throw new Error("'apaterno' debe ser de tipo string");
		else if (typeof amaterno !== "string")
			throw new Error("'amaterno' debe ser de tipo string");
		else if (typeof correo !== "string")
			throw new Error("'correo' debe ser de tipo string");
		else if (typeof direccion !== "string")
			throw new Error("'direccion' debe ser de tipo string");
		else if (typeof telefono !== "string")
			throw new Error("'telefono' debe ser de tipo string");
		else if (typeof fechaRegistro !== "string")
			throw new Error("'fechaRegistro' debe ser de tipo string");
		else if (typeof password !== "string")
			throw new Error("'password' debe ser de tipo string");

		this.#id = id != null ? id : Usuario.generarId();
		this.rol = rol;
		this.pnombre = pnombre.trim().toUpperCase();
		this.snombre = snombre.trim().toUpperCase();
		this.apaterno = apaterno.trim().toUpperCase();
		this.amaterno = amaterno.trim().toUpperCase();
		this.correo = correo.trim().toUpperCase();
		this.direccion = direccion.trim();
		this.telefono = telefono.trim();
		this.fechaRegistro = fechaRegistro;
		this.#password = password;
	}

	static generarId() {
		for (let i = 1; ; i++)
			if (i > Usuario.usuarios.length || Usuario.usuarios[i - 1]?.id != i)
				return i;
	}

	get id() { return this.#id; }

	async compararPassword(texto) {
		if (typeof texto !== "string")
			throw new Error("'texto' debe ser de tipo string");
		return await encriptarPassword(texto) === this.#password;
	}

	toJSON() {
		return {
			id: this.#id,
			rol: this.rol,
			pnombre: this.pnombre,
			snombre: this.snombre,
			apaterno: this.apaterno,
			amaterno: this.amaterno,
			correo: this.correo,
			direccion: this.direccion,
			telefono: this.telefono,
			fechaRegistro: this.fechaRegistro,
			password: this.#password,
		};
	}

	static idEsAdmin(id) {
		if (typeof id !== "number")
			throw new Error("'id' debe ser de tipo númerico");
		return Usuario.usuarios.find(x => x.id === id && x.rol === Usuario.Rol.Admin) != null;
	}

	static contieneId(id) {
		if (typeof id !== "number")
			throw new Error("'id' debe ser de tipo númerico");
		return Usuario.usuarios.find(x => x.id === id) != null;
	}

	static porId(id) {
		if (typeof id !== "number")
			throw new Error("'id' debe ser de tipo númerico");
		return Usuario.usuarios.find(x => x.id === id);
	}

	static correoEsAdmin(correo) {
		if (typeof correo !== "string")
			throw new Error("'correo' debe ser de tipo string");
		correo = correo.toUpperCase();
		return Usuario.usuarios.find(x => x.correo.toUpperCase() === correo && x.rol === Usuario.Rol.Admin) != null;
	}

	static contieneCorreo(correo) {
		if (typeof correo !== "string")
			throw new Error("'correo' debe ser de tipo string");
		correo = correo.toUpperCase();
		return Usuario.usuarios.find(x => x.correo.toUpperCase() === correo) != null;
	}

	static porCorreo(correo) {
		if (typeof correo !== "string")
			throw new Error("'correo' debe ser de tipo string");
		correo = correo.toUpperCase();
		return Usuario.usuarios.find(x => x.correo.toUpperCase() === correo);
	}

	static async registrar(datosUsuario) {
		const registrado = await Api.usuarios.registrar({
			primerNombre: datosUsuario.pnombre,
			segundoNombre: datosUsuario.snombre || null,
			apellidoPaterno: datosUsuario.apaterno,
			apellidoMaterno: datosUsuario.amaterno,
			correo: datosUsuario.correo,
			password: datosUsuario.password,
			direccion: datosUsuario.direccion,
			fechaNacimiento: datosUsuario.fechaNacimiento ?? datosUsuario.fechaRegistro?.slice(0, 10),
		});
		const usuario = Usuario.desdeRespuesta(registrado);
		Usuario.usuarios.push(usuario);
		return usuario;
	}

	static desdeRespuesta(usuario) {
		return new Usuario({
			id: usuario.idUsuario,
			rol: Usuario.Rol.Regular,
			pnombre: usuario.primerNombre,
			snombre: usuario.segundoNombre ?? "",
			apaterno: usuario.apellidoPaterno,
			amaterno: usuario.apellidoMaterno,
			correo: usuario.correo,
			direccion: usuario.direccion,
			fechaRegistro: usuario.fechaRegistro,
			password: "",
		});
	}

	static async actualizarPorId(id, datosActualizados) {
		const actual = Usuario.usuarios.find((usuario) => usuario.id === id);
		if (!actual)
			return null;
		const actualizado = await Api.usuarios.actualizar(id, {
			primerNombre: datosActualizados.pnombre ?? actual.pnombre,
			segundoNombre: datosActualizados.snombre ?? actual.snombre,
			apellidoPaterno: datosActualizados.apaterno ?? actual.apaterno,
			apellidoMaterno: datosActualizados.amaterno ?? actual.amaterno,
			correo: datosActualizados.correo ?? actual.correo,
			password: datosActualizados.password ?? "",
			direccion: datosActualizados.direccion ?? actual.direccion,
		});
		const usuario = Usuario.desdeRespuesta(actualizado);
		const indice = Usuario.usuarios.findIndex((item) => item.id === id);
		Usuario.usuarios[indice] = usuario;
		return usuario;
	}

	static async eliminarPorId(id) {
		if (!Usuario.usuarios.some((usuario) => usuario.id === id))
			return false;
		await Api.usuarios.eliminar(id);
		Usuario.usuarios = Usuario.usuarios.filter((usuario) => usuario.id !== id);
		return true;
	}

	static async cargarUsuarios() {
		const usuarios = await Api.usuarios.listar();
		Usuario.usuarios = usuarios.map(Usuario.desdeRespuesta);
		return Usuario.usuarios;
	}

	static actualizarUsuarios() {
		return Usuario.cargarUsuarios();
	}
}
