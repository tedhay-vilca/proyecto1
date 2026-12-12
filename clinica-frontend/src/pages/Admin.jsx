import {useEffect, useRef, useState} from 'react'
import {useNavigate} from 'react-router-dom'
import {API_URL, actualizarProducto, crearProducto, eliminarProducto, obtenerProductos} from '../api'
import {cerrarSesion, obtenerSesion} from '../auth'
import '../css/store-admin.css'

const categorias = [
    {value: 'jeans', label: 'Jeans maternos'},
    {value: 'polos', label: 'Polos'},
    {value: 'blusas', label: 'Blusas'},
    {value: 'vestidos', label: 'Vestidos'},
    {value: 'overoles', label: 'Overoles'},
]

const formularioVacio = {
    nombre: '',
    categoria: '',
    precio: '',
    descripcion: '',
    tallas: 'S, M, L, XL',
    badge: '',
}

function urlImagen(imagenUrl) {
    return imagenUrl.startsWith('http') ? imagenUrl : `${API_URL}${imagenUrl}`
}

function Admin() {
    const sesion = obtenerSesion()
    const token = sesion?.token
    const navigate = useNavigate()
    const campoImagen = useRef(null)
    const [productos, setProductos] = useState([])
    const [formulario, setFormulario] = useState(formularioVacio)
    const [imagen, setImagen] = useState(null)
    const [productoEditando, setProductoEditando] = useState(null)
    const [cargando, setCargando] = useState(true)
    const [guardando, setGuardando] = useState(false)
    const [error, setError] = useState('')
    const [mensaje, setMensaje] = useState('')

    useEffect(() => {
        async function cargarProductos() {
            try {
                setProductos(await obtenerProductos())
            } catch (err) {
                setError(err.message)
            } finally {
                setCargando(false)
            }
        }

        cargarProductos()
    }, [token])

    function cambiarCampo(event) {
        setFormulario((actual) => ({...actual, [event.target.name]: event.target.value}))
    }

    function limpiarFormulario() {
        setFormulario(formularioVacio)
        setImagen(null)
        setProductoEditando(null)
        if (campoImagen.current) campoImagen.current.value = ''
    }

    function iniciarEdicion(producto) {
        setProductoEditando(producto)
        setFormulario({
            nombre: producto.nombre,
            categoria: producto.categoria,
            precio: String(producto.precio),
            descripcion: producto.descripcion,
            tallas: producto.tallas.join(', '),
            badge: producto.badge || '',
        })
        setImagen(null)
        setError('')
        setMensaje('')
        if (campoImagen.current) campoImagen.current.value = ''
        document.getElementById('formulario-producto')?.scrollIntoView({behavior: 'smooth'})
    }

    async function guardarProducto(event) {
        event.preventDefault()
        setError('')
        setMensaje('')

        if (!productoEditando && !imagen) {
            setError('Selecciona una foto para el producto.')
            return
        }

        setGuardando(true)
        const datos = new FormData()
        Object.entries(formulario).forEach(([campo, valor]) => datos.append(campo, valor))
        if (imagen) datos.append('imagen', imagen)

        try {
            if (productoEditando) {
                const actualizado = await actualizarProducto(token, productoEditando.id, datos)
                setProductos((actuales) => actuales.map((item) => (
                    item.id === actualizado.id ? actualizado : item
                )))
                setMensaje('Cambios guardados.')
            } else {
                const nuevo = await crearProducto(token, datos)
                setProductos((actuales) => [nuevo, ...actuales])
                setMensaje('Producto agregado a la tienda.')
            }
            limpiarFormulario()
        } catch (err) {
            setError(err.message)
        } finally {
            setGuardando(false)
        }
    }

    async function borrarProducto(producto) {
        if (!window.confirm(`¿Quieres eliminar "${producto.nombre}" de la tienda?`)) return

        setError('')
        setMensaje('')
        try {
            await eliminarProducto(token, producto.id)
            setProductos((actuales) => actuales.filter((item) => item.id !== producto.id))
            setMensaje('Producto eliminado.')
        } catch (err) {
            setError(err.message)
        }
    }

    function salir() {
        cerrarSesion()
        navigate('/')
    }

    return (
        <main className="store-admin">
            <header className="store-admin__header">
                <a className="store-admin__logo" href="/">Tóxica como tú</a>
                <div className="store-admin__header-actions">
                    <span>Hola, {sesion?.nombre || 'administrador'}</span>
                    <button className="store-admin__secondary" type="button" onClick={salir}>
                        Cerrar sesión
                    </button>
                </div>
            </header>

            <div className="store-admin__content">
                <div className="store-admin__intro">
                    <p className="store-admin__eyebrow">Administración de la tienda</p>
                    <h1>Panel de productos</h1>
                    <p>Agrega productos nuevos o edita cualquiera del catálogo.</p>
                </div>

                <section className="store-admin__form-card" id="formulario-producto">
                    <h2>{productoEditando ? 'Editar producto' : 'Agregar un producto'}</h2>
                    <form className="store-admin__form" onSubmit={guardarProducto}>
                        <label>
                            Nombre del producto
                            <input
                                name="nombre"
                                type="text"
                                maxLength="120"
                                value={formulario.nombre}
                                onChange={cambiarCampo}
                                required
                            />
                        </label>

                        <label>
                            Categoría
                            <select
                                name="categoria"
                                value={formulario.categoria}
                                onChange={cambiarCampo}
                                required
                            >
                                <option value="" disabled>Elige una categoría</option>
                                {categorias.map((categoria) => (
                                    <option key={categoria.value} value={categoria.value}>
                                        {categoria.label}
                                    </option>
                                ))}
                            </select>
                        </label>

                        <label>
                            Precio (S/)
                            <input
                                name="precio"
                                type="number"
                                min="0.01"
                                step="0.01"
                                value={formulario.precio}
                                onChange={cambiarCampo}
                                required
                            />
                        </label>

                        <label>
                            Tallas
                            <input
                                name="tallas"
                                type="text"
                                value={formulario.tallas}
                                onChange={cambiarCampo}
                                required
                            />
                            <small>Escríbelas separadas por coma. Ejemplo: S, M, L, XL.</small>
                        </label>

                        <label>
                            Etiqueta
                            <select name="badge" value={formulario.badge} onChange={cambiarCampo}>
                                <option value="">Sin etiqueta</option>
                                <option value="NUEVO">Nuevo</option>
                                <option value="OFERTA">Oferta</option>
                                <option value="POPULAR">Popular</option>
                            </select>
                        </label>

                        <label className="store-admin__full">
                            Descripción
                            <textarea
                                name="descripcion"
                                rows="3"
                                maxLength="1000"
                                value={formulario.descripcion}
                                onChange={cambiarCampo}
                                required
                            />
                        </label>

                        {productoEditando && (
                            <div className="store-admin__image-preview">
                                <img src={urlImagen(productoEditando.imagenUrl)} alt="" />
                                <span>Foto actual</span>
                            </div>
                        )}

                        <label className="store-admin__full">
                            {productoEditando ? 'Cambiar foto (opcional)' : 'Foto del producto'}
                            <input
                                ref={campoImagen}
                                name="imagen"
                                type="file"
                                accept="image/jpeg,image/png,image/webp"
                                required={!productoEditando}
                                onChange={(event) => setImagen(event.target.files?.[0] || null)}
                            />
                            <small>
                                {productoEditando
                                    ? 'Si no eliges otra foto, se conservará la actual.'
                                    : 'JPG, PNG o WebP. Tamaño máximo: 5 MB.'}
                            </small>
                        </label>

                        {error && <p className="store-admin__message store-admin__message--error" role="alert">{error}</p>}
                        {mensaje && <p className="store-admin__message" role="status">{mensaje}</p>}

                        <div className="store-admin__form-actions">
                            <button className="store-admin__submit" type="submit" disabled={guardando}>
                                {guardando
                                    ? 'Guardando...'
                                    : productoEditando
                                        ? 'Guardar cambios'
                                        : 'Agregar producto'}
                            </button>
                            {productoEditando && (
                                <button
                                    className="store-admin__secondary"
                                    type="button"
                                    onClick={limpiarFormulario}
                                >
                                    Cancelar edición
                                </button>
                            )}
                        </div>
                    </form>
                </section>

                <section className="store-admin__list">
                    <div className="store-admin__list-heading">
                        <div>
                            <h2>Productos de la tienda</h2>
                            <p>{productos.length} {productos.length === 1 ? 'producto' : 'productos'}</p>
                        </div>
                    </div>

                    {cargando ? (
                        <p className="store-admin__empty">Cargando productos...</p>
                    ) : productos.length === 0 ? (
                        <p className="store-admin__empty">Todavía no hay productos en la tienda.</p>
                    ) : (
                        <div className="store-admin__products">
                            {productos.map((producto) => (
                                <article className="store-admin__product" key={producto.id}>
                                    <img src={urlImagen(producto.imagenUrl)} alt={producto.nombre} />
                                    <div className="store-admin__product-info">
                                        <span>{producto.categoria}</span>
                                        <h3>{producto.nombre}</h3>
                                        <p>S/ {Number(producto.precio).toFixed(2)}</p>
                                        <small>Tallas: {producto.tallas.join(', ')}</small>
                                    </div>
                                    <div className="store-admin__product-actions">
                                        <button
                                            className="store-admin__edit"
                                            type="button"
                                            onClick={() => iniciarEdicion(producto)}
                                        >
                                            Editar
                                        </button>
                                        {producto.codigoBase == null && (
                                            <button
                                                className="store-admin__delete"
                                                type="button"
                                                onClick={() => borrarProducto(producto)}
                                                aria-label={`Eliminar ${producto.nombre}`}
                                            >
                                                Eliminar
                                            </button>
                                        )}
                                    </div>
                                </article>
                            ))}
                        </div>
                    )}
                </section>
            </div>
        </main>
    )
}

export default Admin
