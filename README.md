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

## Guardar fotos de productos en GitHub

Las fotos nuevas se guardan en `tedhay-vilca/proyecto1`, dentro de
`clinica-frontend/public/images/product-uploads`, y la tienda las sirve desde
GitHub. Para activar esta función en Render, crea un token de acceso personal
de tipo fine-grained para ese repositorio, con permiso **Contents: Read and
write**, y guárdalo en las variables privadas del servicio backend:

- `GITHUB_IMAGES_TOKEN`: token de GitHub. No lo compartas ni lo agregues al código.
- `GITHUB_IMAGES_OWNER`: propietario del repositorio (por defecto `tedhay-vilca`).
- `GITHUB_IMAGES_REPO`: repositorio (por defecto `proyecto1`).
- `GITHUB_IMAGES_BRANCH`: rama (por defecto `main`).
- `GITHUB_IMAGES_PATH`: carpeta de fotos (por defecto
  `clinica-frontend/public/images/product-uploads`).

Después de guardar el token y desplegar el backend, usa **Guardar fotos antiguas
en GitHub** en el panel para migrar las imágenes que ya estaban guardadas en la
base de datos y publicar el catálogo actual. A partir de entonces, las fotos y
los cambios de productos se sincronizan con GitHub. La tienda carga primero ese
catálogo público, así que los clientes en un teléfono nuevo no tienen que esperar
a que Render despierte para ver los últimos productos. Si el catálogo público no
está disponible, la tienda sigue usando la API de Render como respaldo.

## Iniciar el frontend

En otra terminal, desde la carpeta principal del proyecto:

```powershell
cd clinica-frontend
npm install
npm run dev
```

Abre la direccion que muestre Vite, normalmente `http://localhost:5173`.
