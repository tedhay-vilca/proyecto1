import {useState} from 'react'
import {Link, useNavigate} from 'react-router-dom'
import {login} from '../api'
import {guardarSesion} from '../auth'
import StoreSnowfall from '../components/StoreSnowfall'
import '../css/store-login.css'
import {useStoreTheme} from '../useStoreTheme'

function Login() {
    const [correo, setCorreo] = useState('')
    const [password, setPassword] = useState('')
    const [mostrarPassword, setMostrarPassword] = useState(false)
    const [error, setError] = useState('')
    const {darkMode, toggleDarkMode} = useStoreTheme()
    const navigate = useNavigate()

    async function manejarLogin(e) {
        e.preventDefault()
        setError('')

        try {
            const data = await login(correo, password)

            if (data.rol !== 'ADMINISTRADOR') {
                setError('Solo el administrador puede entrar a esta sección.')
                return
            }

            guardarSesion(data, correo)
            navigate('/admin')
        } catch (err) {
            setError(err.message)
        }
    }

    return (
        <div className="store-login" data-theme={darkMode ? 'dark' : 'light'}>
            <StoreSnowfall/>
            <section className="store-login__brand">
                <svg className="store-login__tree" viewBox="0 0 120 160" aria-hidden="true">
                    <path d="M60 8 65 20 78 21 68 29 71 42 60 35 49 42 52 29 42 21 55 20Z" fill="#f1d88e"/>
                    <path d="m60 31-20 29h14L34 83h18L27 112h66L68 83h18L66 60h14Z" fill="#28744d" stroke="#8bb79a" strokeWidth="2"/>
                    <path d="M52 112h16v29H52z" fill="#8b583a"/>
                    <circle cx="49" cy="68" r="4" fill="#e56d78"/>
                    <circle cx="70" cy="82" r="4" fill="#f1d88e"/>
                    <circle cx="45" cy="98" r="4" fill="#f5eee0"/>
                    <circle cx="76" cy="105" r="4" fill="#e56d78"/>
                </svg>
                <Link className="store-login__logo" to="/">Tóxica como tú</Link>
                <h1>Tu tienda, a tu manera.</h1>
                <p>Ingresa para agregar y administrar los productos de tu catálogo.</p>
                <Link className="store-login__back" to="/">Volver a la tienda</Link>
            </section>

            <div className="store-login__content">
                <button
                    className="store-login__theme-toggle"
                    type="button"
                    onClick={toggleDarkMode}
                    aria-label={darkMode ? 'Activar modo claro' : 'Activar modo oscuro'}
                    aria-pressed={darkMode}
                >
                    <span aria-hidden="true">{darkMode ? '☀️' : '🌙'}</span>
                    {darkMode ? 'Modo claro' : 'Modo oscuro'}
                </button>
                <div className="store-login__card">
                    <h2>Iniciar sesión</h2>
                    <p className="store-login__subtitle">Acceso solo para el administrador</p>

                    <form className="store-login__form" onSubmit={manejarLogin}>
                        <label htmlFor="login-correo">Correo del administrador</label>
                        <input
                            id="login-correo"
                            type="email"
                            value={correo}
                            onChange={(e) => setCorreo(e.target.value)}
                            autoComplete="username"
                            required
                        />

                        <label htmlFor="login-password">Contraseña</label>
                        <div className="store-login__password">
                            <input
                                id="login-password"
                                type={mostrarPassword ? 'text' : 'password'}
                                value={password}
                                onChange={(e) => setPassword(e.target.value)}
                                autoComplete="current-password"
                                required
                            />
                            <button
                                className="store-login__toggle"
                                type="button"
                                onClick={() => setMostrarPassword((mostrar) => !mostrar)}
                                aria-label={mostrarPassword ? 'Ocultar contraseña' : 'Mostrar contraseña'}
                                aria-pressed={mostrarPassword}
                            >
                                <svg viewBox="0 0 24 24" aria-hidden="true">
                                    {mostrarPassword ? (
                                        <>
                                            <path d="M3 3l18 18" />
                                            <path d="M10.6 10.6a2 2 0 0 0 2.8 2.8" />
                                            <path d="M9.9 5.1A10.8 10.8 0 0 1 12 4.9c5 0 8.7 3.2 10 7.1a11.8 11.8 0 0 1-3.1 4.1" />
                                            <path d="M6.2 6.2A12.6 12.6 0 0 0 2 12c1.3 3.9 5 7.1 10 7.1 1.2 0 2.3-.2 3.3-.6" />
                                        </>
                                    ) : (
                                        <>
                                            <path d="M2 12s3.6-7.1 10-7.1S22 12 22 12s-3.6 7.1-10 7.1S2 12 2 12Z" />
                                            <circle cx="12" cy="12" r="3" />
                                        </>
                                    )}
                                </svg>
                            </button>
                        </div>

                        {error && <p className="store-login__error">{error}</p>}

                        <button className="store-login__submit" type="submit">Entrar al panel</button>
                    </form>
                </div>
            </div>
        </div>
    )
}

export default Login