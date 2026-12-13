import {useState} from 'react'
import {Link, useNavigate} from 'react-router-dom'
import {login} from '../api'
import {guardarSesion} from '../auth'
import ChristmasGarland from '../components/ChristmasGarland'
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
                <ChristmasGarland className="store-login__garland"/>
                <svg className="store-login__tree" viewBox="0 0 120 160" aria-hidden="true">
                    <defs>
                        <linearGradient id="login-tree-green" x1="30" x2="90" y1="32" y2="145" gradientUnits="userSpaceOnUse">
                            <stop stopColor="#386b4d"/>
                            <stop offset="1" stopColor="#103829"/>
                        </linearGradient>
                        <linearGradient id="login-tree-gold" x1="40" x2="80" y1="70" y2="146" gradientUnits="userSpaceOnUse">
                            <stop stopColor="#fff0b8"/>
                            <stop offset="1" stopColor="#b58a43"/>
                        </linearGradient>
                    </defs>
                    <path d="m60 5 4.3 9 10 .8-7.5 6.7 2.2 9.7-9-5.2-9 5.2 2.2-9.7-7.5-6.7 10-.8Z" fill="#f4d781" stroke="#fff1bc" strokeWidth="1.5"/>
                    <path d="M60 25 43 51h11L37 78h12l-22 31h66L71 78h12L66 51h11Z" fill="url(#login-tree-green)" stroke="#74a783" strokeWidth="1.6" strokeLinejoin="round"/>
                    <path d="M52 109h16v25H52z" fill="#80563b"/>
                    <path d="M48 60q12 11 24 0M40 86q20 16 40 0M32 113q28 19 56 0" fill="none" stroke="url(#login-tree-gold)" strokeWidth="2.5" strokeLinecap="round"/>
                    <g stroke="#fff2c7" strokeWidth="1">
                        <path d="M48 60v4m24-4v4M40 86v4m40-4v4M32 113v4m56-4v4"/>
                    </g>
                    <g stroke="#f8ead0" strokeWidth="1">
                        <circle cx="48" cy="68" r="3.2" fill="#d9b866"/>
                        <circle cx="68" cy="77" r="3.2" fill="#f3e5bf"/>
                        <circle cx="46" cy="97" r="3.2" fill="#e2bd62"/>
                        <circle cx="76" cy="101" r="3.2" fill="#d9b866"/>
                        <circle cx="59" cy="119" r="3.2" fill="#f3e5bf"/>
                    </g>
                    <ellipse cx="60" cy="139" rx="24" ry="3.5" fill="#f4ead6" opacity=".8"/>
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