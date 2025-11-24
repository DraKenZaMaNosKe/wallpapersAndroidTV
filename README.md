# Black Hole Glow TV

Wallpaper animado para Android TV basado en el proyecto original blackholeglow.

## Estado del Proyecto

**BUILD:** SUCCESSFUL
**Fecha:** 2025-11-24
**APK:** `app/build/outputs/apk/debug/app-debug.apk`

## Caracteristicas Actuales

### Escena Principal (TVSceneRenderer)
- **Fondo Estrellado** - Textura de universo (universo03.png)
- **Sol Procedural** - Esfera con shader de lava/plasma animado
- **Tierra** - Planeta texturizado en el centro de la escena
- **Escudo de la Tierra** - Efectos visuales de impacto (grietas volcanicas)
- **Estrellas Bailarinas** - 3 estrellas brillantes con movimiento tipo mariposa
- **OVNI (Spaceship3D)** - Nave espacial 3D con IA de exploracion
- **Lluvia de Meteoritos** - Meteoritos que caen hacia la Tierra

### Camara
- Modo orbital automatico (sin interaccion del usuario)
- Velocidad lenta optimizada para TV

### Optimizaciones para TV
- Sin interaccion tactil
- Sin musica/visualizador
- Sin mecanicas de juego (HP, combos, etc.)
- Geometria simplificada (esferas procedurales optimizadas)
- Resolicion predeterminada 1920x1080

## Estructura de Archivos

```
app/src/main/
├── java/com/blackhole/glowtv/
│   ├── MainActivity.java          # Activity principal
│   ├── TVGLSurfaceView.java        # Vista OpenGL
│   ├── TVSceneRenderer.java        # Renderer principal para TV
│   ├── GlowDreamService.java       # DreamService para screensaver
│   │
│   ├── # Objetos de Escena
│   ├── StarryBackground.java       # Fondo estrellado
│   ├── SolProcedural.java          # Sol con shader de lava
│   ├── Planeta.java                # Planeta (Tierra)
│   ├── EarthShield.java            # Escudo con efectos de impacto
│   ├── EstrellaBailarina.java      # Estrellas brillantes animadas
│   ├── Spaceship3D.java            # OVNI 3D
│   ├── MeteorShower.java           # Sistema de meteoritos
│   ├── UfoLaser.java               # Laseres del OVNI
│   │
│   ├── # Utilidades
│   ├── CameraController.java       # Control de camara orbital
│   ├── CameraAware.java            # Interface para objetos con camara
│   ├── SceneObject.java            # Interface base de objetos
│   ├── BaseShaderProgram.java      # Clase base para shaders
│   ├── ShaderUtils.java            # Utilidades de shaders
│   ├── TextureManager.java         # Gestor de texturas
│   ├── TextureLoader.java          # Cargador de texturas
│   │
│   ├── # Stubs (sin funcionalidad real en TV)
│   ├── MusicReactive.java          # Interface stub
│   ├── PlayerStats.java            # Stub sin estadisticas
│   │
│   └── util/
│       ├── ObjLoader.java          # Cargador de modelos .obj
│       ├── ProceduralSphere.java   # Generador de esferas
│       └── TextureConfig.java      # Configuracion de texturas
│
├── assets/
│   ├── Spaceships.obj              # Modelo 3D del OVNI
│   └── shaders/
│       ├── starry_vertex.glsl
│       ├── starry_fragment.glsl
│       ├── sol_vertex.glsl
│       ├── sol_lava_fragment.glsl
│       ├── tierra_vertex.glsl
│       ├── tierra_fragment.glsl
│       ├── planeta_vertex.glsl
│       ├── planeta_fragment.glsl
│       ├── earth_shield_vertex.glsl
│       └── earth_shield_fragment.glsl
│
└── res/
    ├── drawable/
    │   ├── universo03.png              # Fondo del universo
    │   ├── texturaplanetatierra.png    # Textura de la Tierra
    │   ├── materialdelsol.png          # Textura del Sol
    │   ├── forerunnercentralplates.png # Textura del OVNI
    │   └── fondo_transparente.xml      # Drawable transparente
    │
    └── values/
        └── strings.xml
```

## Pendiente / TODO

### Mejoras Visuales
- [ ] Agregar mas estrellas de fondo
- [ ] Mejorar shader del sol (corona solar)
- [ ] Agregar anillos a planetas
- [ ] Efectos de particulas para meteoritos

### Funcionalidad
- [ ] Configuracion de usuario (velocidad, colores)
- [ ] Multiples escenas/temas
- [ ] Soporte para diferentes resoluciones de TV

### Optimizacion
- [ ] Reducir uso de memoria
- [ ] Probar en TVs reales
- [ ] Ajustar FPS target

## Como Compilar

```bash
cd D:\Orbix\blackholeglow4TV
.\gradlew.bat assembleDebug
```

## Como Probar

1. Abrir Android Studio
2. Crear emulador Android TV (API 21+)
3. Ejecutar la app

## Notas Tecnicas

- **Min SDK:** 21 (Android 5.0)
- **Target SDK:** 34
- **OpenGL ES:** 2.0
- **Categoria:** Leanback Launcher (TV)

## Origen

Adaptado del proyecto original: `D:\Orbix\blackholeglow`
Repositorio: https://github.com/DraKenZaMaNosKe/wallpapersAndroidTV
