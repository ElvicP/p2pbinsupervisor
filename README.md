# P2P Binance Supervisor

Aplicación Android que monitorea los precios del mercado P2P de Binance para el par USDT/VES (Bolívares Venezolanos) y emite alertas cuando detecta movimientos bruscos o sostenidos en el precio.

## Características Principales

- 📊 **Monitoreo Automático**: Consulta los precios cada cierto tiempo configurable (predeterminado: 3 minutos)
- 🔔 **Alertas Inteligentes**: Detecta movimientos bruscos y sostenidos del precio
- 🔊 **Notificaciones con Sonido**: Alertas audibles y visuales cuando se detectan cambios significativos
- ⚙️ **Completamente Configurable**: Ajusta el intervalo de consulta y el umbral de alerta
- 🌙 **Funciona en Segundo Plano**: Utiliza WorkManager para monitoreo continuo incluso cuando la app está cerrada

## Nuevas Características v2.0

### 📈 Gráficos Históricos
- **Gráfico de Precio vs Tiempo**: Visualiza el historial de precios (mínimo, máximo y promedio)
- **Gráfico de Volumen**: Muestra la distribución de volumen por precio en tiempo real
- Datos guardados localmente con Room Database
- Actualización en tiempo real con un toque

### 🔍 Filtros Avanzados
- **Tipo de Operación**: Filtra por compra o venta
- **Métodos de Pago**: Selecciona métodos específicos (Banesco, Mercantil, Pago Móvil, Zelle, etc.)
- **Rango de Monto**: Define montos mínimos y máximos en VES
- **Guardado de Filtros**: Crea y guarda múltiples filtros personalizados
- **Aplicación Rápida**: Aplica filtros guardados con un toque
- Los gráficos se actualizan según el filtro activo

### 💾 Persistencia de Datos
- Historial de precios guardado localmente
- Filtros personalizados almacenados
- Consulta de datos históricos sin conexión
- Limpieza automática de datos antiguos (30 días)

## Tipos de Alertas

### Movimientos Bruscos
- **Alza Repentina**: Cuando el precio aumenta significativamente en poco tiempo
- **Baja Repentina**: Cuando el precio disminuye significativamente en poco tiempo

### Movimientos Sostenidos
- **Tendencia Alcista**: Cuando el precio mantiene una tendencia de subida durante varios períodos
- **Tendencia Bajista**: Cuando el precio mantiene una tendencia de bajada durante varios períodos

## Configuración

### Intervalo de Consulta
- **Predeterminado**: 3 minutos
- **Configurable**: Desde 1 minuto en adelante
- Ajusta según tus necesidades y consumo de datos

### Umbral de Alerta
- **Predeterminado**: 2.0%
- Determina qué porcentaje de cambio se considera significativo
- Valores más bajos = más alertas sensibles

### Opciones de Notificación
- **Sonido**: Activa/desactiva el sonido de las alertas
- **Vibración**: Activa/desactiva la vibración en las alertas

## Uso de Filtros

### Crear un Filtro
1. Abre la pantalla de "Gráficos y Filtros"
2. Toca "Nuevo" en la sección de filtros
3. Configura:
   - Nombre del filtro (ej: "Banesco >1000")
   - Tipo de operación (Compra/Venta)
   - Rango de monto (opcional)
   - Métodos de pago (opcional, múltiple selección)
4. Guarda el filtro

### Aplicar un Filtro
1. En la lista de filtros guardados, toca "Aplicar"
2. Los gráficos se actualizarán automáticamente
3. El monitoreo usará este filtro para consultas futuras

### Ejemplos de Filtros Útiles
- **"Banesco 100-500"**: Solo ofertas de Banesco entre 100 y 500 VES
- **"Pago Móvil"**: Solo ofertas que acepten Pago Móvil
- **"Venta Zelle"**: Solo ofertas de venta que acepten Zelle
- **"Grandes Cantidades"**: Ofertas con montos mayores a 10,000 VES

## Requisitos

- Android 7.0 (API 24) o superior
- Conexión a Internet
- Permiso de notificaciones (Android 13+)
- ~20 MB de espacio de almacenamiento

## Construcción

```bash
./gradlew assembleDebug
```

## Instalación

```bash
./gradlew installDebug
```

## Arquitectura

### Componentes Principales

- **MainActivity**: Interfaz principal con estado del monitoreo y precio actual
- **ChartsActivity**: Pantalla de gráficos y gestión de filtros
- **SettingsActivity**: Configuración de la aplicación
- **FilterDialog**: Diálogo para crear/editar filtros
- **PriceMonitorWorker**: Worker de WorkManager que ejecuta el monitoreo periódico
- **PriceRepository**: Maneja las llamadas a la API de Binance P2P y persistencia de datos
- **PriceAnalyzer**: Analiza los datos históricos y detecta movimientos
- **NotificationHelper**: Gestiona las notificaciones y alertas
- **FilterManager**: Gestiona el guardado y carga de filtros
- **AppDatabase**: Base de datos Room para historial de precios

### Tecnologías Adicionales v2.0

- **Room Database**: Persistencia local de historial de precios
- **MPAndroidChart**: Visualización de gráficos interactivos
- **RecyclerView**: Lista de filtros guardados

### API de Binance P2P

La aplicación utiliza la API pública de Binance P2P para consultar los precios:
- Endpoint: `https://p2p.binance.com/bapi/c2c/v2/friendly/c2c/adv/search`
- Par: USDT/VES (Dólar Tether contra Bolívares Venezolanos)
- Soporta filtros de métodos de pago y tipo de operación
- Promedia los mejores precios disponibles

## Tecnologías Utilizadas

- **Kotlin**: Lenguaje de programación
- **WorkManager**: Tareas en segundo plano
- **Retrofit**: Cliente HTTP para API REST
- **Room**: Base de datos local
- **MPAndroidChart**: Gráficos interactivos
- **Material Design**: Componentes de UI
- **Coroutines**: Programación asíncrona
- **SharedPreferences**: Almacenamiento de configuración
- **ViewBinding**: Binding de vistas type-safe

## Permisos

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
<uses-permission android:name="android.permission.VIBRATE" />
<uses-permission android:name="android.permission.WAKE_LOCK" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
```

## Métodos de Pago Soportados

- Banesco
- Banco de Venezuela (BDV)
- Mercantil
- Provincial
- Venezolano de Crédito
- Bancaribe
- BNC
- BOD
- Pago Móvil
- Zelle
- PayPal
- Binance Pay
- Reserve

## Uso

1. Abre la aplicación
2. Concede los permisos necesarios
3. Presiona "Iniciar Monitoreo"
4. (Opcional) Crea filtros personalizados en "Ver Gráficos y Filtros"
5. (Opcional) Aplica un filtro para monitoreo específico
6. Ajusta la configuración según tus preferencias
7. Visualiza gráficos históricos y de volumen
8. Recibirás alertas cuando se detecten movimientos significativos

## Estructura del Proyecto

```
app/src/main/java/com/p2pbinance/supervisor/
├── data/
│   ├── api/
│   │   ├── BinanceP2PApi.kt          # Interface Retrofit
│   │   └── RetrofitClient.kt         # Cliente HTTP configurado
│   ├── database/
│   │   ├── AppDatabase.kt            # Room database
│   │   ├── Entities.kt               # Entidades de base de datos
│   │   └── PriceHistoryDao.kt        # DAO para historial
│   ├── models/
│   │   ├── BinanceModels.kt          # Modelos de API
│   │   └── FilterModels.kt           # Modelos de filtros
│   └── repository/
│       └── PriceRepository.kt        # Lógica de datos
├── ui/
│   ├── MainActivity.kt               # Pantalla principal
│   ├── ChartsActivity.kt             # Pantalla de gráficos
│   ├── SettingsActivity.kt           # Configuración
│   ├── FilterDialog.kt               # Diálogo de filtros
│   └── FilterAdapter.kt              # Adaptador RecyclerView
├── utils/
│   ├── NotificationManager.kt        # Gestión de notificaciones
│   ├── PriceAnalyzer.kt             # Análisis de movimientos
│   ├── SettingsManager.kt           # Gestión de preferencias
│   └── FilterManager.kt             # Gestión de filtros
└── worker/
    ├── PriceMonitorWorker.kt        # Worker de monitoreo
    └── WorkManagerHelper.kt         # Ayudante para WorkManager
```

## Capturas de Pantalla

### Pantalla Principal
- Estado del monitoreo
- Precio actual y cambio porcentual
- Botones de control

### Pantalla de Gráficos
- Lista de filtros guardados
- Gráfico histórico de precios (línea)
- Gráfico de distribución de volumen (barras)

### Configuración de Filtros
- Selector de tipo de operación
- Rango de montos
- Selección múltiple de métodos de pago

## Changelog

### Versión 2.0
- ✨ Agregada pantalla de gráficos con MPAndroidChart
- ✨ Sistema de filtros avanzados (métodos de pago, montos, tipo de operación)
- ✨ Guardado y gestión de filtros personalizados
- ✨ Gráfico histórico de precios (24 horas)
- ✨ Gráfico de distribución de volumen
- ✨ Base de datos Room para historial local
- 🔧 Mejorado el PriceRepository con soporte para filtros
- 🔧 Actualizada UI con botón de acceso a gráficos

### Versión 1.0
- 🎉 Lanzamiento inicial
- ⏰ Monitoreo automático cada 3 minutos (configurable)
- 🔔 Alertas de movimientos bruscos y sostenidos
- 🔊 Notificaciones con sonido y vibración
- ⚙️ Configuración de intervalo y umbral

## Contribuciones

Las contribuciones son bienvenidas. Por favor, abre un issue primero para discutir los cambios que te gustaría realizar.

## Licencia

Este proyecto es de código abierto y está disponible bajo la licencia MIT.
