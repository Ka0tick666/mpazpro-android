# MpazPro Android

Aplicacion educativa para estudiantes de primero basico de la
Escuela Escritora Marcela Paz.

Proyecto academico - Duoc UC.
Asignatura: Desarrollo de Aplicaciones Moviles (DSY1105).
Evaluacion 3.

## Tecnologias

- Kotlin
- Jetpack Compose
- Material Design 3
- Arquitectura MVVM
- Room / SQLite
- Retrofit
- OkHttp
- Coroutines y StateFlow
- Navigation Compose
- Coil
- Autenticacion JWT

## Funcionalidades

### Estudiante

- Acceso a contenidos educativos asignados.
- Visualizacion de textos, imagenes y audios.
- Actividades, desafios y evaluaciones.
- Seguimiento del progreso.
- Descarga de recursos para consulta sin conexion.

### Docente

- Carga y edicion de material educativo.
- Envio de materiales a revision.
- Asignacion de objetivos de aprendizaje.
- Seguimiento del progreso estudiantil.
- Generacion y validacion de informes pedagogicos.

### Jefe UTP

- Administracion de asignaturas, unidades y objetivos.
- Creacion de material educativo.
- Revision, autorizacion y publicacion de contenidos.
- Creacion de actividades, desafios y evaluaciones.
- Historial de revisiones.

## Arquitectura

```text
Jetpack Compose
      |
   ViewModel
      |
  Repository
    /     \
  Room   Retrofit
            |
      Spring Boot
            |
          MySQL
```

## Requisitos

- Android Studio.
- Android SDK 37.1.
- JDK 17 o compatible con la version de Gradle.
- Backend MpazPro ejecutandose en el puerto 8080.

## Instalacion

```bash
git clone https://github.com/Ka0tick666/mpazpro-android.git
cd mpazpro-android
```

Abrir el proyecto en Android Studio y sincronizar Gradle.

## Conexion con el backend

La URL de desarrollo se configura en:

app/src/main/java/com/duoc/mpazpro/data/remote/api/RetrofitClient.kt

Para el emulador oficial de Android:

http://10.0.2.2:8080/

Para un dispositivo fisico se debe configurar una direccion
accesible del servidor.

El trafico HTTP esta habilitado solamente para debug.
La configuracion release requiere una conexion HTTPS.

## Compilacion

```powershell
.\gradlew.bat assembleDebug
```

APK generado:

app/build/outputs/apk/debug/app-debug.apk

## Backend

https://github.com/Ka0tick666/mpazpro-backend

## Estado del proyecto

Compilacion debug exitosa.

Pendiente de validacion funcional integrada y generacion
del APK release firmado.

Las descargas locales permiten consultar recursos sin conexion
durante una sesion previamente iniciada.

Todos los usuarios y datos educativos son ficticios.
