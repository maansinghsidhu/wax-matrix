# WaxMatrix — Clasificador de Matriz de Vinilo y Decodificador de Deadwax

**WaxMatrix** es una aplicación de Android con un enfoque sin conexión, diseñada para audiófilos, coleccionistas de discos y buscadores de tesoros para decodificar grabaciones de surcos de runout (deadwax), inspeccionar dimensiones de anillos de prensado de vinilo, calcular calificaciones profesionales de condición Goldmine y administrar colecciones de vinilo localmente o mediante sincronización opcional en la nube.

## Características Principales

1. **Decodificador de Matriz Deadwax Sin Conexión**: Coincide instantáneamente con sellos de runout grabados, plantas de prensado (Columbia Terre Haute, Monarch, Specialty, RCA, Capitol, RTI, QRP, GZ Media), ingenieros de corte de laca (RL, Porky, RVG, Wally, BG, KPG, TML) y eras de prensado vintage.
2. **Dial Radial y Calibre de Anillo del Plato de Tocadiscos**: Dial háptico/óptico interactivo de anillos de prensado de vinilo de 1.00" a 2.875" (`RCA Deep Groove`, `Columbia Eye`, `Capitol Press Ring`, `Monarch / Specialty`, `Flat / DMM`).
3. **Laboratorio de Calificación Goldmine**: Motor de calificación determinista de Near-Mint (NM) a Poor (P) con deducciones independientes de defectos de medios y portada y valoración de reemplazo.
4. **Crate Vault & Widget de Pantalla de Inicio**: Base de datos Room local que almacena sus discos de vinilo calificados con valoración de reemplazo asegurada, importación/exportación CSV segura por fórmulas, exportación de libro mayor en texto plano y widget de pantalla de inicio Jetpack Glance "Now Spinning & Crate Value".
5. **Lector Pro Gemini 2.5 Flash Macro**: Lectura macro opcional de runout deadwax impulsada por IA (`gemini-2.5-flash` a través de Firebase AI Logic) para fotos con flash en ángulo de ranuras de runout y etiquetas centrales.
6. **Tasación en PDF y Sincronización Opcional en la Nube Multi-Tenant**: Informes de tasación de Crate en PDF con marca para seguros y archivos de herencias, además de inicio de sesión opcional de Google Credential Manager sincronizado con una base de datos Cloud Firestore dedicada.

## Política de Privacidad

WaxMatrix está comprometido con la privacidad del usuario y el almacenamiento local sin conexión.
Lea nuestra política completa en [PRIVACY_POLICY.md](PRIVACY_POLICY.md) o en línea en [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix).

## Instrucciones de Compilación

- **SDK**: `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17.
- **Compilar APK de Depuración**:
  ```bash
  ./gradlew assembleDebug
  ```
- **Compilar AAB de Versión Play**:
  ```bash
  ./gradlew bundleRelease
  ```

## Licencia

Licenciado bajo la Licencia Apache, Versión 2.0. Consulte [LICENSE](LICENSE). Copyright 2026 Northfield Software LTD.
