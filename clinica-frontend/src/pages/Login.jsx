import {useState} from 'react'
import {useNavigate, Link} from 'react-router-dom'
import {login} from '../api'
import {guardarSesion} from '../auth'
import '../css/login.css'

function Login() {
    const [correo, setCorreo] = useState('')
    const [password, setPassword] = useState('')
    const [mostrarPassword, setMostrarPassword] = useState(false)
    const [error, setError] = useState('')
    const navigate = useNavigate()

    async function manejarLogin(e) {
        e.preventDefault()
        setError('')

        try {
            const data = await login(correo, password)
            guardarSesion(data, correo)

            if (data.rol === 'ADMINISTRADOR') {
                navigate('/admin')
            } else {
                navigate('/paciente')
            }
        } catch (err) {
            setError(err.message)
        }
    }

    return (
        <div className="login">
            <div className="side">
                <div className="icon">+</div>
                <div className="logo">Clínica InnovaSalud</div>
                <p>Tu salud, en buenas manos. Reserva y gestiona tus citas desde un solo lugar.</p>
            </div>

            <div className="main">
                <div className="card box">
                    <h1 className="title">Iniciar sesión</h1>
                    <p className="sub">Ingresa con tu correo y contraseña</p>

                    <form className="form" onSubmit={manejarLogin}>
                        <label htmlFor="login-correo">Correo</label>
                        <input
                            id="login-correo"
                            type="email"
                            value={correo}
                            onChange={(e) => setCorreo(e.target.value)}
                            autoComplete="username"
                            required
                        />

                        <label htmlFor="login-password">Contraseña</label>
                        <div className="password-field">
                            <input
                                id="login-password"
                                type={mostrarPassword ? 'text' : 'password'}
                                value={password}
                                onChange={(e) => setPassword(e.target.value)}
                                autoComplete="current-password"
                                required
                            />
                            <button
                                className="password-toggle"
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

                        {error && <p className="error">{error}</p>}

                        <button className="btn" type="submit">Iniciar sesión</button>
                    </form>

                    <Link className="link" to="/registro">¿No tienes cuenta? Crea una aquí</Link>
                </div>
            </div>
        </div>
    )
}

export default Login