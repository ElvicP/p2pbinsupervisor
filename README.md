# P2P Binance Supervisor

Aplicación Android que monitorea los precios del mercado P2P de Binance para el par USDT/VES (Bolívares Venezolanos) y emite alertas cuando detecta movimientos bruscos o sostenidos en el precio.

## Características

- 📊 **Monitoreo Automático**: Consulta los precios cada cierto tiempo configurable (predeterminado: 3 minutos)
- 🔔 **Alertas Inteligentes**: Detecta movimientos bruscos y sostenidos del precio
- 🔊 **Notificaciones con Sonido**: Alertas audibles y visuales cuando se detectan cambios significativos
- ⚙️ **Completamente Configurable**: Ajusta el intervalo de consulta y el umbral de alerta
- 🌙 **Funciona en Segundo Plano**: Utiliza WorkManager para monitoreo continuo incluso cuando la app está cerrada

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

## Requisitos

- Android 7.0 (API 24) o superior
- Conexión a Internet
- Permiso de notificaciones (Android 13+)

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
- **SettingsActivity**: Configuración de la aplicación
- **PriceMonitorWorker**: Worker de WorkManager que ejecuta el monitoreo periódico
- **PriceRepository**: Maneja las llamadas a la API de Binance P2P
- **PriceAnalyzer**: Analiza los datos históricos y detecta movimientos
- **NotificationHelper**: Gestiona las notificaciones y alertas

### API de Binance P2P

La aplicación utiliza la API pública de Binance P2P para consultar los precios:
- Endpoint: `https://p2p.binance.com/bapi/c2c/v2/friendly/c2c/adv/search`
- Par: USDT/VES (Dólar Tether contra Bolívares Venezolanos)
- Promedia los mejores 5 precios de compra disponibles

## Tecnologías Utilizadas

- **Kotlin**: Lenguaje de programación
- **WorkManager**: Tareas en segundo plano
- **Retrofit**: Cliente HTTP para API REST
- **Material Design**: Componentes de UI
- **Coroutines**: Programación asíncrona
- **SharedPreferences**: Almacenamiento de configuración

## Permisos

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
<uses-permission android:name="android.permission.VIBRATE" />
<uses-permission android:name="android.permission.WAKE_LOCK" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
```

## Uso

1. Abre la aplicación
2. Concede los permisos necesarios
3. Presiona "Iniciar Monitoreo"
4. Ajusta la configuración según tus preferencias
5. Recibirás alertas cuando se detecten movimientos significativos

## Licencia

Este proyecto es de código abierto y está disponible bajo la licencia MIT.
