# Guía Completa para Publicar en Google Play Store

Esta guía te llevará paso a paso desde tener el código hasta publicar tu app en Google Play Store.

## 📋 Requisitos Previos

### 1. Cuenta de Desarrollador de Google Play
- Costo: $25 USD (pago único de por vida)
- Registro: https://play.google.com/console/signup
- Necesitas:
  - Cuenta de Google
  - Tarjeta de crédito/débito
  - Identificación válida
  - Tiempo de aprobación: 24-48 horas

### 2. Herramientas Necesarias
- ✅ Android Studio instalado
- ✅ JDK 8 o superior
- ✅ Este proyecto clonado

## 🔐 Paso 1: Generar Keystore (Firma de la App)

El keystore es tu "firma digital". **¡GUÁRDALO MUY BIEN!** Si lo pierdes, no podrás actualizar tu app.

### Generar el Keystore

```bash
# En la raíz del proyecto
keytool -genkey -v -keystore p2p-supervisor-release.keystore \
  -alias p2p-supervisor \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000

# Te pedirá:
# - Contraseña del keystore (mínimo 6 caracteres)
# - Tu nombre y organización
# - Contraseña de la llave (puede ser la misma)
```

**IMPORTANTE**:
- ⚠️ Guarda el archivo `.keystore` en un lugar SEGURO (Dropbox, Google Drive cifrado, etc.)
- ⚠️ Anota las contraseñas en un gestor de contraseñas (LastPass, 1Password, etc.)
- ⚠️ Nunca lo subas a GitHub o control de versiones

### Configurar Gradle para Firma Automática

Crea un archivo `keystore.properties` en la raíz del proyecto:

```properties
storePassword=TU_CONTRASEÑA_KEYSTORE
keyPassword=TU_CONTRASEÑA_KEY
keyAlias=p2p-supervisor
storeFile=/ruta/absoluta/a/p2p-supervisor-release.keystore
```

⚠️ Añade este archivo al `.gitignore`:
```bash
echo "keystore.properties" >> .gitignore
echo "*.keystore" >> .gitignore
```

## 📦 Paso 2: Generar el App Bundle (AAB)

Google Play Store ahora requiere Android App Bundle (AAB) en lugar de APK.

### Opción A: Usando Android Studio

1. **Build → Generate Signed Bundle / APK**
2. Selecciona **Android App Bundle**
3. Click **Next**
4. Selecciona tu keystore o crea uno nuevo
5. Ingresa las contraseñas
6. Selecciona **release** como build variant
7. Click **Finish**

El archivo AAB estará en: `app/release/app-release.aab`

### Opción B: Línea de Comandos

```bash
# Generar AAB firmado
./gradlew bundleRelease

# El archivo estará en:
# app/build/outputs/bundle/release/app-release.aab

# Firmar manualmente (si no configuraste keystore.properties)
jarsigner -verbose -sigalg SHA256withRSA -digestalg SHA-256 \
  -keystore p2p-supervisor-release.keystore \
  app/build/outputs/bundle/release/app-release.aab \
  p2p-supervisor
```

## 🖼️ Paso 3: Preparar Recursos Gráficos

### Capturas de Pantalla Requeridas

**Teléfono (Obligatorio):**
- Mínimo: 2 capturas
- Máximo: 8 capturas
- Formato: JPEG o PNG (sin transparencia)
- Resolución: 16:9 o 9:16
- Dimensiones mínimas: 320px
- Dimensiones máximas: 3840px
- Recomendado: 1080x1920px (vertical)

**Capturas recomendadas:**
1. Pantalla principal con precio actual
2. Configuración de filtros
3. Gráfico histórico de precios
4. Gráfico de volumen
5. Pantalla de configuración
6. Notificación de alerta

### Icono de Alta Resolución (Obligatorio)
- Tamaño: 512x512px
- Formato: PNG de 32 bits (con transparencia)
- Círculo, cuadrado o redondeado

### Gráfico de Funciones (Feature Graphic) (Obligatorio)
- Tamaño: 1024x500px
- Formato: JPEG o PNG de 24 bits (sin transparencia)
- Diseño atractivo con el nombre de la app

### Video Promocional (Opcional)
- YouTube URL
- Muestra la app en acción

## 📝 Paso 4: Preparar Textos de la Ficha

### Título de la App (Obligatorio)
- Máximo: 50 caracteres
- Ejemplo: "P2P Binance Supervisor - USDT/VES"

### Descripción Breve (Obligatorio)
- Máximo: 80 caracteres
- Ejemplo: "Monitor de precios USDT/VES en Binance P2P con alertas inteligentes"

### Descripción Completa (Obligatorio)
- Máximo: 4000 caracteres
- Incluye:
  - Qué hace la app
  - Características principales
  - Beneficios para el usuario
  - Instrucciones básicas

**Ejemplo de descripción:**

```
Monitorea los precios de USDT contra Bolívares Venezolanos (VES) en el mercado P2P de Binance y recibe alertas cuando detecte movimientos importantes.

🔔 CARACTERÍSTICAS PRINCIPALES

• Monitoreo Automático: Consulta precios cada 3 minutos (configurable)
• Alertas Inteligentes: Detecta movimientos bruscos y tendencias sostenidas
• Gráficos Profesionales: Visualiza historial y distribución de volumen
• Filtros Avanzados: Personaliza por métodos de pago y montos
• 100% Privado: Todos los datos se guardan localmente

📈 GRÁFICOS Y ANÁLISIS

• Historial de precios de 24 horas (mín/máx/promedio)
• Distribución de volumen en tiempo real
• Zoom y navegación interactiva
• Actualización manual con un toque

🔍 FILTROS PERSONALIZABLES

• Tipo de operación (Compra/Venta)
• Métodos de pago (Banesco, Pago Móvil, Zelle, etc.)
• Rango de montos en VES
• Guarda múltiples filtros

⚙️ CONFIGURACIÓN FLEXIBLE

• Intervalo de consulta (1+ minutos)
• Umbral de alerta personalizable
• Notificaciones con sonido y vibración
• Funciona en segundo plano

🔒 PRIVACIDAD GARANTIZADA

• Sin registro ni cuentas
• Datos 100% locales
• Sin servidores externos
• Código abierto en GitHub

Ideal para traders, cambistas y cualquier persona que necesite monitorear el mercado P2P de Binance en Venezuela.
```

## 🚀 Paso 5: Crear la Ficha en Play Console

### 5.1 Iniciar Sesión
1. Ve a https://play.google.com/console
2. Inicia sesión con tu cuenta de desarrollador

### 5.2 Crear Nueva App
1. Click en **"Crear app"**
2. Completa el formulario:
   - **Nombre de la app**: P2P Binance Supervisor
   - **Idioma predeterminado**: Español (España)
   - **Tipo de aplicación**: Aplicación o Juego → Aplicación
   - **Categoría**: Finanzas o Herramientas
   - **Es gratuita**: Sí
   - **Declara si contiene anuncios**: No

### 5.3 Completar el Panel
Google Play te pedirá completar varias secciones:

#### A) Contenido de la App
1. **Política de privacidad** (Obligatorio)
   - Sube `PRIVACY_POLICY.md` a tu GitHub
   - URL: `https://github.com/TuUsuario/p2pbinsupervisor/blob/main/PRIVACY_POLICY.md`

2. **Categoría de la app y datos de contacto**
   - Categoría: Finanzas
   - Email de contacto: tu_email@gmail.com
   - Sitio web (opcional): GitHub repo

3. **Clasificación de contenido**
   - Completa el cuestionario
   - La app será clasificada como "Para todos" o "PEGI 3"

4. **Público objetivo**
   - Grupo de edad objetivo: 18+ (app financiera)

5. **Noticias**
   - No es una app de noticias: No

#### B) Ficha de Play Store
1. **Detalles de la app**
   - Título corto: P2P Binance Supervisor
   - Descripción corta: (80 caracteres)
   - Descripción completa: (4000 caracteres)

2. **Recursos gráficos**
   - Sube capturas de pantalla
   - Icono de alta resolución (512x512)
   - Gráfico de funciones (1024x500)

3. **Categorización**
   - Categoría: Finanzas
   - Etiquetas: binance, p2p, usdt, ves, venezuela, precio

#### C) Configuración de la App
1. **Acceso a la app**
   - No requiere credenciales de acceso

2. **Anuncios**
   - No contiene anuncios: Sí

3. **Gestión de contenido**
   - Clasificación de contenido: Completar cuestionario

## 📤 Paso 6: Subir el AAB

1. En Play Console, ve a **"Producción"**
2. Click en **"Crear nueva versión"**
3. **Subir el AAB**:
   - Arrastra `app-release.aab`
   - O click en "Examinar archivos"
4. **Nombre de la versión**: 2.0 (debe coincidir con versionName)
5. **Notas de la versión**:

```
Versión 2.0 - Lanzamiento inicial

• Monitoreo automático de precios USDT/VES
• Alertas inteligentes de movimientos
• Gráficos históricos interactivos
• Sistema de filtros avanzado
• Funciona en segundo plano
```

6. Click en **"Guardar"** y luego **"Revisar versión"**

## ✅ Paso 7: Revisar y Enviar

1. **Revisa todas las secciones** marcadas como incompletas
2. Completa cualquier información faltante
3. Cuando todo esté ✅, click en **"Enviar para revisión"**

## ⏱️ Paso 8: Esperar Aprobación

- **Tiempo de revisión**: 1-7 días (generalmente 1-3 días)
- **Recibirás un email** cuando esté aprobada o si hay problemas
- **Estados posibles**:
  - ✅ Aprobada → Publicada automáticamente
  - ⚠️ Cambios necesarios → Revisa y vuelve a enviar
  - ❌ Rechazada → Lee la razón y corrige

## 🎯 Paso 9: Después de la Publicación

### Promoción
- Comparte el link de Play Store
- Crea capturas de pantalla para redes sociales
- Considera crear un video tutorial

### Actualizaciones Futuras
1. Incrementa `versionCode` y `versionName` en `build.gradle.kts`
2. Genera nuevo AAB
3. Sube en "Producción" → "Crear nueva versión"
4. Añade notas de la versión

### Monitoreo
- Revisa reseñas y responde
- Monitorea crashes en Play Console
- Actualiza según feedback

## 🚨 Problemas Comunes

### "App Bundle no firmado"
- Verifica que usaste el keystore correcto
- Asegúrate de firmar con la release key, no debug

### "Versión duplicada"
- Incrementa `versionCode` en cada actualización

### "Iconos no compatibles"
- Verifica dimensiones exactas
- PNG de 32 bits para iconos
- Sin transparencia en Feature Graphic

### "Política de privacidad inválida"
- URL debe ser accesible públicamente
- Debe mencionar específicamente tu app
- Formato HTML o Markdown en GitHub

## 📞 Recursos Útiles

- **Play Console**: https://play.google.com/console
- **Guías oficiales**: https://developer.android.com/distribute/google-play
- **Políticas**: https://play.google.com/about/developer-content-policy/
- **Soporte**: https://support.google.com/googleplay/android-developer

## ✨ Checklist Final

Antes de enviar, verifica:

- [ ] AAB firmado generado correctamente
- [ ] versionCode y versionName actualizados
- [ ] Mínimo 2 capturas de pantalla
- [ ] Icono 512x512 PNG
- [ ] Feature Graphic 1024x500
- [ ] Título (≤50 caracteres)
- [ ] Descripción corta (≤80 caracteres)
- [ ] Descripción completa completada
- [ ] Política de privacidad URL válida
- [ ] Email de contacto válido
- [ ] Clasificación de contenido completada
- [ ] Categoría seleccionada
- [ ] Todas las secciones obligatorias ✅

¡Buena suerte con tu publicación! 🚀
