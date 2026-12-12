# Clinica Citas

Proyecto con frontend en React y backend en Spring Boot.

## Requisitos

- Java 17 o superior
- Node.js y npm
- MySQL

Crea una base de datos vacia llamada `avance1_clinicacitas` en MySQL.

## Iniciar el backend

En PowerShell, abre una terminal y ejecuta:

```powershell
cd clinica-backend
$bytes = New-Object byte[] 32
$rng = [Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
# Opcional: define APP_ADMIN_PASSWORD y/o APP_PATIENT_PASSWORD
# con tus propias claves si quieres crear cuentas de prueba.
.\mvnw.cmd spring-boot:run
```

La clave JWT se genera solo para esa terminal. Las cuentas de prueba solo se crean si configuras `APP_ADMIN_PASSWORD` o `APP_PATIENT_PASSWORD` con tus propias claves en esa misma terminal. Si tu usuario de MySQL tiene contrasena, define `DB_PASSWORD` antes de iniciar Spring Boot. El backend usa el puerto `8081`.

## Iniciar el frontend

En otra terminal, desde la carpeta principal del proyecto:

```powershell
cd clinica-frontend
npm install
npm run dev
```

Abre la direccion que muestre Vite, normalmente `http://localhost:5173`.
