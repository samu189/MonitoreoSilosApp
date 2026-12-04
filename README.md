# 🚜 MonitoreoSilosApp (SiloControl)

Aplicación móvil Android desarrollada en Kotlin para el monitoreo, gestión y control en tiempo real de niveles de alimento en silos agrícolas, conectada a un microservicio REST en Spring Boot. Proyecto desarrollado para la asignatura **Desarrollo de Aplicaciones Móviles (DSY1105)** en Duoc UC.

---

## 👥 Integrantes del Equipo
- **Samuel Berrios** (@samu189) — Arquitectura MVVM, persistencia local con Room, consumo de API del clima y pruebas unitarias con cobertura.
- **Benjamín Quintanilla** (@Benjamin-q10) — Microservicio Backend (Spring Boot / H2), integración Retrofit CRUD en Android y firma digital (`equipo6.jks`).

---

## 📝 Descripción del Proyecto
`MonitoreoSilosApp` es una solución móvil diseñada para optimizar el control de almacenamiento agrícola. Permite a los administradores de granjas registrar, editar y eliminar silos sincronizados con un servidor backend, monitorear los niveles de capacidad promedio, consultar condiciones climáticas, recibir alertas de stock crítico y respaldar la información en el dispositivo.

---

## 🚀 Funcionalidades Implementadas

- 🌐 **Sincronización con Microservicio REST:** Operaciones CRUD completas (`GET`, `POST`, `PUT`, `DELETE`) conectadas al servidor Spring Boot mediante Retrofit.
- 📊 **Dashboard Principal (`HomeScreen`):** Visualización modular de resumen de granjas, silos registrados, contador de estados de alerta/críticos e indicador circular de capacidad promedio.
- 📝 **Formulario Validador (`SiloFormScreen`):** Registro y edición de silos con retroalimentación visual en tiempo real, íconos explicativos y validaciones desasociadas de la UI (`SiloValidator`).
- 🌦️ **Consulta Meteorológica:** Consumo de API externa del clima para visualizar condiciones ambientales relevantes para el almacenamiento.
- 💾 **Persistencia Local (Room DB):** Gestión de base de datos SQLite con almacenamiento reactivo (`Flow`) y operaciones en segundo plano mediante Corrutinas Kotlin (`SiloDao`).
- 🧭 **Navegación Fluida:** Control de flujo de pantallas mediante `NavHost`, `NavController` y gestión de retorno con `popBackStack()`.
- 📷 **Acceso a Recursos Nativos:** Integración segura y presentación visual personalizada de imágenes (Galería/Cámara) y permisos del sistema.
- 🎨 **Interfaz Moderna:** Diseñada completamente con Jetpack Compose y componentes Material Design 3.

---

## 🛠️ Arquitectura y Tecnologías

### Aplicación Móvil (`app/`)
- **Lenguaje:** Kotlin
- **UI Framework:** Jetpack Compose + Material Design 3
- **Patrón de Arquitectura:** MVVM (Model - View - ViewModel)
- **Consumo de APIs:** Retrofit 2.11.0 + Gson (Microservicio propio y API externa del clima)
- **Base de Datos Local:** Room DB / SQLite
- **Gestión de Estado:** `StateFlow` / `collectAsState()`
- **Pruebas Unitarias:** JUnit 4 y MockK

### Microservicio Backend (`silos-backend/`)
- **Framework:** Spring Boot (Java 17+), Spring Web, Spring Data JPA
- **Base de Datos:** H2 Database (Puerto `8081`)
- **Endpoints principales (`/api/silos`):**
   - `GET /api/silos` — Obtiene el listado completo de silos.
   - `POST /api/silos` — Crea un nuevo silo o carga registros iniciales.
   - `PUT /api/silos/{id}` — Actualiza un silo existente.
   - `DELETE /api/silos/{id}` — Elimina un silo por ID.

---

## 📂 Estructura del Proyecto

```text
MonitoreoSilosApp/
├── app/                  # Código fuente de la aplicación Android (Kotlin / Compose)
├── silos-backend/        # Microservicio REST en Spring Boot (puerto 8081)
├── entrega/              # Artefactos finales firmados
│   ├── app-release.apk   # Instalador Android compilado en variante release
│   └── equipo6.jks       # Llave de firma digital del equipo
├── equipo6.jks           # Keystore raíz referenciado por Gradle
└── README.md             # Documentación técnica del proyecto
```

---

## 💻 Pasos para Ejecutar el Proyecto

### Requisitos previos:
- Android Studio Ladybug (o superior) y JDK 17+.
- IntelliJ IDEA (para ejecutar el microservicio Spring Boot).
- SDK de Android 26 (Android 8.0) o superior.
- Emulador Android (`10.0.2.2`) o dispositivo físico en la misma red local.

### Instrucciones de ejecución:
1. **Clonar el repositorio:**
   ```bash
   git clone [https://github.com/samu189/MonitoreoSilosApp.git](https://github.com/samu189/MonitoreoSilosApp.git)
   ```
2. **Levantar el Backend en Spring Boot:**
   - Abrir la carpeta `silos-backend/` en IntelliJ IDEA.
   - Ejecutar la clase principal `SilosBackendApplication`.
   - Confirmar en la consola que Tomcat inició en el puerto **`8081`**.
3. **Ejecutar la Aplicación Android:**
   - Abrir la carpeta raíz `MonitoreoSilosApp/` en Android Studio y ejecutar el módulo `app`, o bien arrastrar el archivo **`entrega/app-release.apk`** directamente sobre el emulador.
   - Iniciar sesión y presionar **Cargar datos de prueba** (o el botón **`+`**) para operar contra el servidor.

---

## 🧪 Pruebas Unitarias y Firma Digital

- **Cobertura de Pruebas:** Se implementaron pruebas unitarias sobre las capas de validación, modelos, repositorio y ViewModel (`app/src/test/`), alcanzando una cobertura superior al **80%** exigido.
- **APK Firmado (`release`):** Configurado en `app/build.gradle.kts` mediante `signingConfigs` utilizando el certificado **`equipo6.jks`** (alias: `equipo6`), respaldado junto con **`app-release.apk`** en la carpeta `entrega/`.