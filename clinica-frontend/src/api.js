const API = import.meta.env.VITE_API_URL || (
    import.meta.env.DEV
        ? "http://localhost:8081"
        : "https://proyecto1-0s7x.onrender.com"
)

export const API_URL = API

async function solicitar(url, options) {
    try {
        return await fetch(url, options)
    } catch (error) {
        if (error instanceof TypeError) {
            throw new Error("No se pudo conectar con el servidor. Intenta de nuevo.", {cause: error})
        }
        throw error
    }
}

export async function login(correo, password) {
    const res = await fetch(`${API}/api/auth/login`, {
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify({correo, password}),
    })

    if (!res.ok) {
        const mensaje = await res.text()
        throw new Error(mensaje || "Correo o contraseña incorrectos")
    }

    return res.json()
}

export async function registrar(datos) {
    const res = await fetch(`${API}/api/auth/registro`, {
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify(datos),
    })

    if (!res.ok) {
        const mensaje = await res.text()
        throw new Error(mensaje || "No se pudo completar el registro")
    }

    return res.json()
}

export async function obtenerUsuarios(token) {
    const res = await fetch(`${API}/api/admin/usuarios`, {
        headers: {Authorization: `Bearer ${token}`},
    })

    if (!res.ok) {
        throw new Error("No se pudo obtener la lista de usuarios")
    }

    return res.json()
}

export async function obtenerProductos() {
    const res = await solicitar(`${API}/api/productos`)

    if (!res.ok) {
        throw new Error("No se pudo cargar la lista de productos")
    }

    return res.json()
}

export async function crearProducto(token, formData) {
    const res = await solicitar(`${API}/api/admin/productos`, {
        method: "POST",
        headers: {Authorization: `Bearer ${token}`},
        body: formData,
    })

    if (!res.ok) {
        const mensaje = await res.text()
        throw new Error(mensaje || "No se pudo guardar el producto")
    }

    return res.json()
}

export async function actualizarProducto(token, id, formData) {
    const res = await solicitar(`${API}/api/admin/productos/${id}`, {
        method: "PUT",
        headers: {Authorization: `Bearer ${token}`},
        body: formData,
    })

    if (!res.ok) {
        const mensaje = await res.text()
        throw new Error(mensaje || "No se pudieron guardar los cambios")
    }

    return res.json()
}

export async function ordenarImagenes(token, id, imagenes) {
    const res = await solicitar(`${API}/api/admin/productos/${id}/imagenes/orden`, {
        method: "PUT",
        headers: {
            Authorization: `Bearer ${token}`,
            "Content-Type": "application/json",
        },
        body: JSON.stringify(imagenes),
    })

    if (!res.ok) {
        const mensaje = await res.text()
        throw new Error(mensaje || "No se pudo guardar el orden de las fotos")
    }

    return res.json()
}

export async function migrarImagenesAGitHub(token) {
    const res = await solicitar(`${API}/api/admin/productos/migrar-imagenes-github`, {
        method: "POST",
        headers: {Authorization: `Bearer ${token}`},
    })

    if (!res.ok) {
        const mensaje = await res.text()
        throw new Error(mensaje || "No se pudieron guardar las fotos en GitHub")
    }

    return res.json()
}

export async function eliminarProducto(token, id) {
    const res = await solicitar(`${API}/api/admin/productos/${id}`, {
        method: "DELETE",
        headers: {Authorization: `Bearer ${token}`},
    })

    if (!res.ok) {
        const mensaje = await res.text()
        throw new Error(mensaje || "No se pudo eliminar el producto")
    }
}