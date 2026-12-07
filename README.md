# trAIng

Aplicación Android para registrar alimentación y entrenamientos, seguir el progreso y
usar asistentes de IA locales o con claves de proveedor propias (BYOK).

## Estado

Este repositorio publica por ahora el cliente Android. La app conserva el `applicationId`
original (`com.apoorvdarshan.calorietracker`) para permitir actualizaciones compatibles
con las instalaciones existentes; el nombre visible es trAIng.

## Compilar y probar

Requisitos: Android Studio/SDK configurado y JDK 17.

Desde PowerShell:

```powershell
cd android
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleDebug
```

El APK de depuración se genera en `android/app/build/outputs/apk/`. Los APK/AAB, claves
de firma y archivos de configuración local no se versionan.

## Licencias y atribuciones

El código base conserva la licencia MIT y su aviso de copyright. Los datos e imágenes de
ejercicios se atribuyen en [ASSET_CREDITS.md](./ASSET_CREDITS.md); otros componentes de
terceros se detallan en [THIRD_PARTY_NOTICES.md](./THIRD_PARTY_NOTICES.md).

El catálogo de Free Exercise DB está bajo Unlicense. Los datos de Open Food Facts se
consultan en su API pública y están sujetos a ODbL.
