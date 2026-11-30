import { createContext, useContext, useEffect, useReducer, useState } from "react";
import PopupConfirmar from "../components/PopupConfirmar";
import Torta from "../model/Torta.mjs";
import { Api } from "../utils/Api.mjs";
import { UsuarioContext } from "./AuthContext.jsx";

const initialState = {
	items: [],
	total: 0,
};

function carroReducer(state, action) {
	switch (action.type) {
		case "AGREGAR": {
			const item = action.payload;
			if (!item || typeof item.precio !== "number") return state;

			const idNormalizado = Number(item.id);
			const itemExistente = state.items.find((producto) => Number(producto.id) === idNormalizado);
			const items = itemExistente
				? state.items.map((producto) =>
					Number(producto.id) === idNormalizado
						? { ...producto, id: idNormalizado, quantity: Number(producto.quantity ?? 1) + 1 }
						: producto
				)
				: [...state.items, { ...item, id: idNormalizado, quantity: 1 }];

			const total = items.reduce((sum, producto) => sum + Number(producto.precio) * Number(producto.quantity ?? 1), 0);
			return { items, total };
		}
		case "INCREMENTAR": {
			const id = Number(action.payload);
			const items = state.items.map((producto) =>
				Number(producto.id) === id
					? { ...producto, quantity: Number(producto.quantity ?? 1) + 1 }
					: producto
			);
			const total = items.reduce((sum, producto) => sum + Number(producto.precio) * Number(producto.quantity ?? 1), 0);
			return { items, total };
		}
		case "DISMINUIR": {
			const id = Number(action.payload);
			const items = state.items.flatMap((producto) => {
				if (Number(producto.id) !== id) return [producto];
				const nextQuantity = Number(producto.quantity ?? 1) - 1;
				return nextQuantity <= 0 ? [] : [{ ...producto, quantity: nextQuantity }];
			});
			const total = items.reduce((sum, producto) => sum + Number(producto.precio) * Number(producto.quantity ?? 1), 0);
			return { items, total };
		}
		case "ELIMINAR": {
			const id = Number(action.payload);
			const items = state.items.filter((producto) => Number(producto.id) !== id);
			const total = items.reduce((sum, producto) => sum + Number(producto.precio) * Number(producto.quantity ?? 1), 0);
			return { items, total };
		}
		case "VACIAR":
			return initialState;
		case "CARGAR": {
			return action.payload;
		}
		default:
			return state;
	}
}

export const CarroContext = createContext({
	carro: initialState,
	agregarItem: () => { },
	quitarItem: () => { },
	incrementarItem: () => { },
	disminuirItem: () => { },
	vaciarCarrito: () => { },
	vaciarCarritoSilencioso: () => { }
});

export function CarroProvider({ children }) {
	const { usuario } = useContext(UsuarioContext);
	const [carro, dispatch] = useReducer(carroReducer, initialState);
	const [confirmState, setConfirmState] = useState(null);

	useEffect(() => {
		if (!usuario?.id) {
			dispatch({ type: "VACIAR" });
			return;
		}
		Api.carrito.listar(usuario.id).then((items) => {
			const normalized = items.map((item) => ({
				id: item.idProducto,
				nombre: item.nombreProducto,
				precio: item.precioFinal,
				descripcion: item.descripcionProducto,
				categoria: item.categoria,
				imagen: item.linkImagen,
				quantity: item.cantidad,
			}));
			const total = normalized.reduce((sum, item) => sum + item.precio * item.quantity, 0);
			dispatch({ type: "CARGAR", payload: { items: normalized, total } });
		}).catch(() => dispatch({ type: "VACIAR" }));
	}, [usuario?.id]);

	function confirmarAccion({ title, mensaje, onConfirm }) {
		setConfirmState({ title, mensaje, onConfirm });
	}

	async function recargarCarrito() {
		if (!usuario?.id) return;
		const items = await Api.carrito.listar(usuario.id);
		const normalized = items.map((item) => ({
			id: item.idProducto,
			nombre: item.nombreProducto,
			precio: item.precioFinal,
			descripcion: item.descripcionProducto,
			categoria: item.categoria,
			imagen: item.linkImagen,
			quantity: item.cantidad,
		}));
		const total = normalized.reduce((sum, item) => sum + item.precio * item.quantity, 0);
		dispatch({ type: "CARGAR", payload: { items: normalized, total } });
	}

	function agregarItem(item) {
		if (!usuario?.id) return;
		Api.carrito.agregar(usuario.id, Number(item.id)).then(recargarCarrito).catch(console.error);
	}

	function incrementarItem(id) {
		if (!usuario?.id) return;
		Api.carrito.agregar(usuario.id, Number(id)).then(recargarCarrito).catch(console.error);
	}

	function disminuirItem(id) {
		const producto = carro.items.find((item) => Number(item.id) === Number(id));
		if (!producto || !usuario?.id) return;

		if (Number(producto.quantity ?? 1) <= 1) {
			const torta = Torta.porId(Number(id));
			confirmarAccion({
				title: "Eliminar producto",
				mensaje: torta ? `¿Eliminar '${torta.nombre}' del carro?` : "¿Eliminar este producto del carro?",
				onConfirm: () => Api.carrito.eliminar(usuario.id, Number(id)).then(recargarCarrito).catch(console.error),
			});
			return;
		}

		Api.carrito.eliminar(usuario.id, Number(id)).then(recargarCarrito).catch(console.error);
	}

	function quitarItem(id) {
		const torta = Torta.porId(Number(id));
		confirmarAccion({
			title: "Eliminar producto",
			mensaje: torta ? `¿Eliminar '${torta.nombre}' del carro?` : "¿Eliminar este producto del carro?",
			onConfirm: () => usuario?.id
				? Api.carrito.eliminar(usuario.id, Number(id)).then(recargarCarrito).catch(console.error)
				: null,
		});
	}

	function vaciarCarritoSilencioso() {
		if (!usuario?.id) {
			dispatch({ type: "VACIAR" });
			return;
		}
		Api.carrito.vaciar(usuario.id).then(recargarCarrito).catch(console.error);
	}

	function vaciarCarrito() {
		confirmarAccion({
			title: "Vaciar carrito",
			mensaje: "¿Seguro que quieres vaciar el carro de compras?",
			onConfirm: vaciarCarritoSilencioso,
		});
	}

	return (
		<CarroContext.Provider value={{ carro, agregarItem, quitarItem, incrementarItem, disminuirItem, vaciarCarrito, vaciarCarritoSilencioso }}>
			{children}
			{confirmState && (
				<PopupConfirmar
					open={true}
					title={confirmState.title}
					mensaje={confirmState.mensaje}
					onConfirm={() => {
						confirmState.onConfirm?.();
						setConfirmState(null);
					}}
					onCancel={() => setConfirmState(null)}
					onClose={() => setConfirmState(null)}
				/>
			)}
		</CarroContext.Provider>
	);
}
