import {useEffect, useState} from 'react'
import {useNavigate} from 'react-router-dom'
import {API_URL, crearProducto, eliminarProducto, obtenerProductos} from '../api'
import {cerrarSesion, obtenerSesion} from '../auth'
import '../css/store-admin.css'

const categorias = [
    {value: 'jeans', label: 'Jeans maternos'},
    {value: 'polos', label: 'Polos'},
    {value: 'blusas', label: 'Blusas'},
    {value: 'vestidos', label: 'Vestidos'},
    {value: 'overoles', label: 'Overoles'},
]

function Admin() {
    const sesion = obtenerSesion()
    const token = sesion?.token
    const navigate = useNavigate()
    const [productos, setProductos] = useState([])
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

    async function guardarProducto(event) {
        event.preventDefault()
        setError('')
        setMensaje('')
        setGuardando(true)
        const formulario = event.currentTarget

        try {
            const producto = await crearProducto(token, new FormData(formulario))
            setProductos((actuales) => [producto, ...actuales])
            formulario.reset()
            setMensaje('Producto agregado a la tienda.')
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
                    <p>Agrega nuevos productos. Aparecerán en el catálogo de la página principal.</p>
                </div>

                <section className="store-admin__form-card">
                    <h2>Agregar un producto</h2>
                    <form className="store-admin__form" onSubmit={guardarProducto}>
                        <label>
                            Nombre del producto
                            <input name="nombre" type="text" maxLength="120" required />
                        </label>

                        <label>
                            Categoría
                            <select name="categoria" defaultValue="" required>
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
                            <input name="precio" type="number" min="0.01" step="0.01" required />
                        </label>

                        <label>
                            Tallas
                            <input name="tallas" type="text" defaultValue="S, M, L, XL" required />
                            <small>Escríbelas separadas por coma. Ejemplo: S, M, L, XL.</small>
                        </label>

                        <label className="store-admin__full">
                            Descripción
                            <textarea name="descripcion" rows="3" maxLength="1000" required />
                        </label>

                        <label className="store-admin__full">
                            Foto del producto
                            <input name="imagen" type="file" accept="image/jpeg,image/png,image/webp" required />
                            <small>JPG, PNG o WebP. Tamaño máximo: 5 MB.</small>
                        </label>

                        {error && <p className="store-admin__message store-admin__message--error" role="alert">{error}</p>}
                        {mensaje && <p className="store-admin__message" role="status">{mensaje}</p>}

                        <button className="store-admin__submit" type="submit" disabled={guardando}>
                            {guardando ? 'Guardando...' : 'Agregar producto'}
                        </button>
                    </form>
                </section>

                <section className="store-admin__list">
                    <div className="store-admin__list-heading">
                        <div>
                            <h2>Productos agregados</h2>
                            <p>{productos.length} {productos.length === 1 ? 'producto' : 'productos'}</p>
                        </div>
                    </div>

                    {cargando ? (
                        <p className="store-admin__empty">Cargando productos...</p>
                    ) : productos.length === 0 ? (
                        <p className="store-admin__empty">Todavía no has agregado productos.</p>
                    ) : (
                        <div className="store-admin__products">
                            {productos.map((producto) => (
                                <article className="store-admin__product" key={producto.id}>
                                    <img src={`${API_URL}${producto.imagenUrl}`} alt={producto.nombre} />
                                    <div className="store-admin__product-info">
                                        <span>{producto.categoria}</span>
                                        <h3>{producto.nombre}</h3>
                                        <p>S/ {Number(producto.precio).toFixed(2)}</p>
                                        <small>Tallas: {producto.tallas.join(', ')}</small>
                                    </div>
                                    <button
                                        className="store-admin__delete"
                                        type="button"
                                        onClick={() => borrarProducto(producto)}
                                        aria-label={`Eliminar ${producto.nombre}`}
                                    >
                                        Eliminar
                                    </button>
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
