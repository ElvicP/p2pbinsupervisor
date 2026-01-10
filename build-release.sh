#!/bin/bash

# Script para generar el Android App Bundle (AAB) para Play Store
# Uso: ./build-release.sh

echo "🚀 P2P Binance Supervisor - Build Script"
echo "========================================"
echo ""

# Verificar que gradle wrapper existe
if [ ! -f "./gradlew" ]; then
    echo "❌ Error: gradlew no encontrado"
    echo "   Asegúrate de estar en la raíz del proyecto"
    exit 1
fi

# Limpiar builds anteriores
echo "🧹 Limpiando builds anteriores..."
./gradlew clean

# Generar AAB
echo ""
echo "📦 Generando Android App Bundle (AAB)..."
./gradlew bundleRelease

# Verificar si se generó correctamente
AAB_PATH="app/build/outputs/bundle/release/app-release.aab"
if [ -f "$AAB_PATH" ]; then
    echo ""
    echo "✅ ¡AAB generado exitosamente!"
    echo "📍 Ubicación: $AAB_PATH"
    echo ""

    # Obtener tamaño del archivo
    SIZE=$(du -h "$AAB_PATH" | cut -f1)
    echo "📊 Tamaño: $SIZE"
    echo ""

    # Mostrar información de versión
    VERSION_NAME=$(grep 'versionName' app/build.gradle.kts | cut -d'"' -f2)
    VERSION_CODE=$(grep 'versionCode' app/build.gradle.kts | awk '{print $3}')
    echo "🏷️  Versión: $VERSION_NAME (código: $VERSION_CODE)"
    echo ""

    echo "📋 Próximos pasos:"
    echo "   1. Verifica el AAB: $AAB_PATH"
    echo "   2. Ve a Play Console: https://play.google.com/console"
    echo "   3. Sube el AAB en 'Producción' → 'Crear nueva versión'"
    echo ""
    echo "⚠️  IMPORTANTE: Asegúrate de haber firmado el AAB con tu keystore de release"
    echo ""
else
    echo ""
    echo "❌ Error: No se pudo generar el AAB"
    echo "   Revisa los logs arriba para más detalles"
    exit 1
fi

echo "✨ ¡Listo para publicar en Play Store!"
