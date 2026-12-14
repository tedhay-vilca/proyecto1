import {useEffect, useRef, useState} from 'react'
import {useNavigate} from 'react-router-dom'
import {API_URL, actualizarProducto, crearProducto, eliminarProducto, migrarImagenesAGitHub, obtenerProductos, ordenarImagenes} from '../api'
import {cerrarSesion, obtenerSesion} from '../auth'
import StoreSnowfall from '../components/StoreSnowfall'
import '../css/store-admin.css'
import {useStoreTheme} from '../useStoreTheme'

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
    material: '',
    calce: '',
    cuidados: '',
    colores: '',
    ocasiones: '',
    guiaTallas: '',
    opiniones: '',
}

const PRODUCTOS_POR_PAGINA = 8

function urlImagen(imagenUrl) {
    return imagenUrl.startsWith('http') ? imagenUrl : `${API_URL}${imagenUrl}`
}

function normalizarTexto(texto) {
    return String(texto ?? '')
        .normalize('NFD')
        .replace(/[\u0300-\u036f]/g, '')
        .toLowerCase()
}

function Admin() {
    const sesion = obtenerSesion()
    const token = sesion?.token
    const navigate = useNavigate()
    const {darkMode, toggleDarkMode} = useStoreTheme()
    const campoImagen = useRef(null)
    const imagenesPrevisualizadasRef = useRef([])
    const [productos, setProductos] = useState([])
    const [pagina, setPagina] = useState(1)
    const [busqueda, setBusqueda] = useState('')
    const [formulario, setFormulario] = useState(formularioVacio)
    const [imagenes, setImagenes] = useState([])
    const [imagenesPrevisualizadas, setImagenesPrevisualizadas] = useState([])
    const [imagenesOrdenadas, setImagenesOrdenadas] = useState([])
    const [indiceImagenArrastrada, setIndiceImagenArrastrada] = useState(null)
    const [productoEditando, setProductoEditando] = useState(null)
    const [cargando, setCargando] = useState(true)
    const [guardando, setGuardando] = useState(false)
    const [migrandoImagenes, setMigrandoImagenes] = useState(false)
    const [error, setError] = useState('')
    const [mensaje, setMensaje] = useState('')

    useEffect(() => () => {
        imagenesPrevisualizadasRef.current.forEach(({url}) => URL.revokeObjectURL(url))
    }, [])


    const textoBuscado = normalizarTexto(busqueda.trim())
    const productosFiltrados = textoBuscado
        ? productos.filter((producto) => normalizarTexto([
            producto.nombre,
            producto.categoria,
            producto.descripcion,
            `S/ ${producto.precio}`,
            ...(producto.tallas || []),
            producto.material,
            producto.calce,
            producto.cuidados,
            producto.colores,
            ...(producto.ocasiones || []),
        ].join(' ')).includes(textoBuscado))
        : productos
    const totalPaginas = Math.ceil(productosFiltrados.length / PRODUCTOS_POR_PAGINA)
    const paginaActual = Math.min(pagina, Math.max(totalPaginas, 1))
    const primeraPagina = Math.max(1, Math.min(paginaActual - 2, totalPaginas - 4))
    const paginasVisibles = Array.from(
        {length: Math.min(totalPaginas, 5)},
        (_, indice) => primeraPagina + indice,
    )
    const productosPaginados = productosFiltrados.slice(
        (paginaActual - 1) * PRODUCTOS_POR_PAGINA,
        paginaActual * PRODUCTOS_POR_PAGINA,
    )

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

    function actualizarImagenes(archivos) {
        imagenesPrevisualizadasRef.current.forEach(({url}) => URL.revokeObjectURL(url))
        const previsualizaciones = archivos.map((archivo) => ({
            nombre: archivo.name,
            url: URL.createObjectURL(archivo),
        }))
        imagenesPrevisualizadasRef.current = previsualizaciones
        setImagenes(archivos)
        setImagenesPrevisualizadas(previsualizaciones)
    }

    function limpiarFormulario() {
        setFormulario(formularioVacio)
        actualizarImagenes([])
        setImagenesOrdenadas([])
        setIndiceImagenArrastrada(null)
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
            material: producto.material || '',
            calce: producto.calce || '',
            cuidados: producto.cuidados || '',
            colores: producto.colores || '',
            ocasiones: (producto.ocasiones || []).join(', '),
            guiaTallas: producto.guiaTallas || '',
            opiniones: (producto.opiniones || []).join('\n'),
        })
        actualizarImagenes([])
        setImagenesOrdenadas(producto.imagenes?.length
            ? producto.imagenes
            : [producto.imagenUrl])
        setIndiceImagenArrastrada(null)
        setError('')
        setMensaje('')
        if (campoImagen.current) campoImagen.current.value = ''
        document.getElementById('formulario-producto')?.scrollIntoView({behavior: 'smooth'})
    }

    async function guardarProducto(event) {
        event.preventDefault()
        setError('')
        setMensaje('')

        if (!productoEditando && imagenes.length === 0) {
            setError('Selecciona al menos una foto para el producto.')
            return
        }

        setGuardando(true)
        const datos = new FormData()
        Object.entries(formulario).forEach(([campo, valor]) => datos.append(campo, valor))
        imagenes.forEach((imagen) => datos.append('imagenes', imagen))

        try {
            if (productoEditando) {
                let actualizado = await actualizarProducto(token, productoEditando.id, datos)
                const imagenesOriginales = new Set(
                    productoEditando.imagenes?.length
                        ? productoEditando.imagenes
                        : [productoEditando.imagenUrl],
                )
                const ordenDeseado = [
                    ...imagenesOrdenadas.filter((url) => actualizado.imagenes.includes(url)),
                    ...actualizado.imagenes.filter((url) => !imagenesOriginales.has(url)),
                ]
                if (ordenDeseado.length !== actualizado.imagenes.length
                    || ordenDeseado.some((url, index) => url !== actualizado.imagenes[index])) {
                    actualizado = await ordenarImagenes(token, actualizado.id, ordenDeseado)
                }
                setProductos((actuales) => [
                    actualizado,
                    ...actuales.filter((item) => item.id !== actualizado.id),
                ])
                setMensaje('Cambios guardados.')
            } else {
                const nuevo = await crearProducto(token, datos)
                setProductos((actuales) => [nuevo, ...actuales])
                setMensaje('Producto agregado a la tienda.')
            }
            setPagina(1)
            limpiarFormulario()
        } catch (err) {
            setError(err.message)
        } finally {
            setGuardando(false)
        }
    }

    function moverImagen(origen, destino) {
        if (origen === destino) return
        setImagenesOrdenadas((actuales) => {
            if (origen < 0 || destino < 0 || origen >= actuales.length || destino >= actuales.length) {
                return actuales
            }
            const nuevas = [...actuales]
            const [imagenMovida] = nuevas.splice(origen, 1)
            nuevas.splice(destino, 0, imagenMovida)
            return nuevas
        })
    }

    function quitarImagen(indice) {
        setImagenesOrdenadas((actuales) => actuales.filter((_, index) => index !== indice))
    }

    async function migrarImagenesExistentes() {
        if (!window.confirm('¿Quieres guardar en GitHub las fotos que todavía están en Render?')) return

        setError('')
        setMensaje('')
        setMigrandoImagenes(true)
        try {
            const resultado = await migrarImagenesAGitHub(token)
            setProductos(await obtenerProductos())
            setMensaje(
                `Se guardaron ${resultado.imagenesMigradas} fotos y se publicó el catálogo para otros dispositivos.`,
            )
        } catch (err) {
            setError(err.message)
        } finally {
            setMigrandoImagenes(false)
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
        <main className="store-admin" data-theme={darkMode ? 'dark' : 'light'}>
            <StoreSnowfall/>
            <header className="store-admin__header">
                <img className="store-admin__header-garland" src="/images/holiday-garland.svg" alt="" aria-hidden="true"/>
                <a className="store-admin__logo" href="/">Tóxica como tú</a>
                <div className="store-admin__header-actions">
                    <span>Hola, Karen</span>
                    <button
                        className="store-admin__theme-toggle"
                        type="button"
                        onClick={toggleDarkMode}
                        aria-label={darkMode ? 'Activar modo claro' : 'Activar modo oscuro'}
                        aria-pressed={darkMode}
                    >
                        <span aria-hidden="true">{darkMode ? '☀️' : '🌙'}</span>
                        {darkMode ? 'Modo claro' : 'Modo oscuro'}
                    </button>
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
                    <button
                        className="store-admin__secondary store-admin__github-migrate"
                        type="button"
                        onClick={migrarImagenesExistentes}
                        disabled={migrandoImagenes}
                    >
                        {migrandoImagenes ? 'Guardando fotos en GitHub...' : 'Guardar fotos antiguas en GitHub'}
                    </button>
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

                        <details className="store-admin__full store-admin__extra-details">
                            <summary>Más información del producto (opcional)</summary>
                            <p>Completa solo los datos que hayas confirmado.</p>
                            <div className="store-admin__extra-grid">
                                <label>
                                    Material
                                    <input
                                        name="material"
                                        type="text"
                                        maxLength="120"
                                        value={formulario.material}
                                        onChange={cambiarCampo}
                                        placeholder="Ejemplo: algodón"
                                    />
                                </label>
                                <label>
                                    Calce o ajuste
                                    <input
                                        name="calce"
                                        type="text"
                                        maxLength="120"
                                        value={formulario.calce}
                                        onChange={cambiarCampo}
                                        placeholder="Ejemplo: holgado"
                                    />
                                </label>
                                <label>
                                    Cuidados
                                    <input
                                        name="cuidados"
                                        type="text"
                                        maxLength="300"
                                        value={formulario.cuidados}
                                        onChange={cambiarCampo}
                                        placeholder="Ejemplo: lavar a mano"
                                    />
                                </label>
                                <label>
                                    Colores disponibles
                                    <input
                                        name="colores"
                                        type="text"
                                        maxLength="200"
                                        value={formulario.colores}
                                        onChange={cambiarCampo}
                                        placeholder="Separa los colores con coma"
                                    />
                                </label>
                                <label>
                                    Ocasiones
                                    <input
                                        name="ocasiones"
                                        type="text"
                                        maxLength="300"
                                        value={formulario.ocasiones}
                                        onChange={cambiarCampo}
                                        placeholder="Ejemplo: diario, baby shower"
                                    />
                                    <small>Escribe solo ocasiones que sí correspondan a la prenda.</small>
                                </label>
                                <label>
                                    Medidas reales por talla
                                    <textarea
                                        name="guiaTallas"
                                        rows="3"
                                        maxLength="1000"
                                        value={formulario.guiaTallas}
                                        onChange={cambiarCampo}
                                        placeholder="Escribe las medidas confirmadas para cada talla"
                                    />
                                    <small>Usa centímetros. Si no tienes las medidas, déjalo vacío.</small>
                                </label>
                                <label className="store-admin__full">
                                    Opiniones reales de clientas
                                    <textarea
                                        name="opiniones"
                                        rows="3"
                                        maxLength="4000"
                                        value={formulario.opiniones}
                                        onChange={cambiarCampo}
                                        placeholder="Escribe una opinión por línea"
                                    />
                                    <small>Agrega solo opiniones reales y autorizadas.</small>
                                </label>
                            </div>
                        </details>

                        {productoEditando && (
                            <>
                                <div className="store-admin__image-preview" role="list" aria-label="Fotos actuales del producto">
                                    {imagenesOrdenadas.map((imagenUrlActual, index) => (
                                        <div
                                            className={`store-admin__image-item${indiceImagenArrastrada === index ? ' is-dragging' : ''}`}
                                            key={`${imagenUrlActual}-${index}`}
                                            draggable
                                            role="listitem"
                                            aria-label={`Foto ${index + 1}. Arrastra para cambiar su orden.`}
                                            onDragStart={(event) => {
                                                setIndiceImagenArrastrada(index)
                                                event.dataTransfer.effectAllowed = 'move'
                                                event.dataTransfer.setData('text/plain', String(index))
                                            }}
                                            onDragOver={(event) => event.preventDefault()}
                                            onDrop={(event) => {
                                                event.preventDefault()
                                                moverImagen(Number(event.dataTransfer.getData('text/plain')), index)
                                                setIndiceImagenArrastrada(null)
                                            }}
                                            onDragEnd={() => setIndiceImagenArrastrada(null)}
                                        >
                                            <img
                                                src={urlImagen(imagenUrlActual)}
                                                alt={`Foto actual ${index + 1}`}
                                                draggable="false"
                                            />
                                            <span>{index === 0 ? 'Principal' : `Foto ${index + 1}`}</span>
                                            <button
                                                className="store-admin__image-remove"
                                                type="button"
                                                onClick={() => quitarImagen(index)}
                                                disabled={imagenesOrdenadas.length <= 1}
                                                aria-label={`Quitar foto ${index + 1}`}
                                            >
                                                Quitar
                                            </button>
                                        </div>
                                    ))}
                                </div>
                                <small className="store-admin__full">
                                    Arrastra las fotos para cambiar su orden. La primera será la foto principal; luego pulsa “Guardar cambios”.
                                </small>
                            </>
                        )}

                        <label className="store-admin__full">
                            {productoEditando ? 'Agregar fotos (opcional)' : 'Fotos del producto'}
                            <input
                                ref={campoImagen}
                                name="imagenes"
                                type="file"
                                accept="image/jpeg,image/png,image/webp"
                                multiple
                                required={!productoEditando}
                                onChange={(event) => actualizarImagenes(Array.from(event.target.files || []))}
                            />
                            <small>
                                {productoEditando
                                    ? 'Las fotos nuevas se suman a las actuales. Máximo 5 fotos guardadas por producto; 5 MB por foto.'
                                    : 'Puedes elegir hasta 5 fotos. JPG, PNG o WebP; máximo 5 MB por foto.'}
                            </small>
                        </label>
                        {imagenes.length > 0 && (
                            <div className="store-admin__full">
                                <small>
                                    Seleccionaste {imagenes.length} {imagenes.length === 1 ? 'foto' : 'fotos'}.
                                </small>
                                <div
                                    className="store-admin__selected-images"
                                    role="list"
                                    aria-label="Vista previa de las fotos seleccionadas"
                                >
                                    {imagenesPrevisualizadas.map((imagen, index) => (
                                        <figure
                                            className="store-admin__selected-image"
                                            key={`${imagen.nombre}-${index}`}
                                            role="listitem"
                                        >
                                            <img src={imagen.url} alt={`Vista previa de ${imagen.nombre}`} />
                                            <figcaption title={imagen.nombre}>{imagen.nombre}</figcaption>
                                        </figure>
                                    ))}
                                </div>
                            </div>
                        )}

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
                            <p>
                                {busqueda.trim()
                                    ? `${productosFiltrados.length} de ${productos.length} productos`
                                    : `${productos.length} ${productos.length === 1 ? 'producto' : 'productos'}`}
                            </p>
                        </div>
                        <div className="store-admin__list-search" role="search">
                            <svg
                                className="store-admin__search-icon"
                                viewBox="0 0 24 24"
                                fill="none"
                                stroke="currentColor"
                                strokeWidth="2"
                                strokeLinecap="round"
                                strokeLinejoin="round"
                                aria-hidden="true"
                            >
                                <circle cx="11" cy="11" r="7" />
                                <path d="m20 20-4-4" />
                            </svg>
                            <input
                                type="search"
                                value={busqueda}
                                onChange={(event) => {
                                    setBusqueda(event.target.value)
                                    setPagina(1)
                                }}
                                placeholder="Buscar productos..."
                                aria-label="Buscar por nombre, categoría, descripción, precio o talla"
                            />
                        </div>
                    </div>

                    {cargando ? (
                        <p className="store-admin__empty">Cargando productos...</p>
                    ) : productos.length === 0 ? (
                        <p className="store-admin__empty">Todavía no hay productos en la tienda.</p>
                    ) : productosFiltrados.length === 0 ? (
                        <p className="store-admin__empty">No encontramos productos con esa búsqueda.</p>
                    ) : (
                        <div className="store-admin__products">
                            {productosPaginados.map((producto) => (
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
                                        <button
                                            className="store-admin__delete"
                                            type="button"
                                            onClick={() => borrarProducto(producto)}
                                            aria-label={`Eliminar ${producto.nombre}`}
                                        >
                                            Eliminar
                                        </button>
                                    </div>
                                </article>
                            ))}
                        </div>
                    )}
                    {!cargando && totalPaginas > 1 && (
                        <nav className="store-admin__pagination" aria-label="Páginas de productos">
                            {paginaActual > 1 && (
                                <button
                                    type="button"
                                    className="store-admin__page-button"
                                    onClick={() => setPagina(paginaActual - 1)}
                                    aria-label="Página anterior"
                                >
                                    ‹
                                </button>
                            )}
                            {paginasVisibles.map((numero) => (
                                <button
                                    type="button"
                                    className={`store-admin__page-button${numero === paginaActual ? ' is-active' : ''}`}
                                    key={numero}
                                    onClick={() => setPagina(numero)}
                                    aria-current={numero === paginaActual ? 'page' : undefined}
                                >
                                    {numero}
                                </button>
                            ))}
                            {paginaActual < totalPaginas && (
                                <button
                                    type="button"
                                    className="store-admin__page-button"
                                    onClick={() => setPagina(paginaActual + 1)}
                                    aria-label="Página siguiente"
                                >
                                    ›
                                </button>
                            )}
                        </nav>
                    )}
                </section>
            </div>
        </main>
    )
}

export default Admin
