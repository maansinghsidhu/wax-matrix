# Política de Privacidad — WaxMatrix

**Fecha de Vigencia:** 27 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (`Maani Singh`)  
**Dirección Registrada:** 89 Queens Head Road, Birmingham, Reino Unido  
**Correo Electrónico de Contacto:** maanindersinghsidhu@gmail.com  
**URL de la Política en Línea:** [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix)

---

## 1. Almacenamiento Local Prioritario Sin Conexión

WaxMatrix está diseñado para funcionar completamente sin conexión sin requerir una cuenta o conexión a Internet:

- El análisis de matriz deadwax, la coincidencia de anillos de prensado, la calificación de defectos Goldmine y la valoración de crate se ejecutan localmente en su dispositivo.
- Los discos de vinilo guardados y las preferencias del usuario (como el color dinámico Material You) se almacenan localmente en su dispositivo mediante Android Room y Jetpack DataStore.
- WaxMatrix no contiene **ningún SDK de publicidad de terceros** y **ningún rastreador de análisis comportamental**.

## 2. Acceso a Cámara y Fotos (Opcional)

- **Permiso de Cámara (`android.permission.CAMERA`)**: Solicitado únicamente cuando toca **Capturar Foto** en el Laboratorio de Calificación Goldmine para fotografiar ranuras de runout de vinilo o etiquetas centrales.
- **Selector de Fotos**: Utiliza el Selector de Fotos de Android que preserva la privacidad para que WaxMatrix reciba acceso únicamente a la imagen específica que seleccione.
- Las imágenes seleccionadas permanecen en su dispositivo a menos que inicie explícitamente un **Escaneo de IA Pro Gemini 2.5 Flash**.

## 3. Lector Macro de Deadwax IA Opcional (Función Pro)

- Cuando está suscrito a **WaxMatrix Pro** y toca manualmente **Analizar Foto Deadwax**, su foto seleccionada y la pista opcional del bloc de notas se envían a través de TLS mediante Firebase AI Logic al modelo `gemini-2.5-flash` de Google exclusivamente para extraer cadenas de matriz deadwax, detalles de la planta de prensado y pistas del calibre de anillos.
- Si está desconectado o no ha preparado una foto, WaxMatrix recurre a un decodificador de vista previa en el dispositivo sin transmitir datos.

## 4. Sincronización Opcional en la Nube y Autenticación

- Puede optar por iniciar sesión opcionalmente con su cuenta de Google a través de Android Credential Manager (inquilino de Identity Platform `wax-matrix-cxeg5`) y realizar una copia de seguridad de su Crate Vault en nuestra base de datos dedicada Cloud Firestore (`wax-matrix`).
- Los datos de sincronización en la nube se limitan exclusivamente a su ID de usuario autenticado (`uid`) dentro del inquilino y la base de datos `wax-matrix`.
- Puede cerrar sesión en cualquier momento desde Configuración o solicitar la eliminación de sus registros sincronizados en la nube comunicándose con `maanindersinghsidhu@gmail.com`.

## 5. Facturación de Google Play

- Las suscripciones dentro de la aplicación (`waxmatrix_pro_monthly`, `waxmatrix_pro_yearly`) y los pases de por vida (`waxmatrix_pro_lifetime`) son procesados de forma segura por **Facturación de Google Play**. WaxMatrix no recopila ni almacena números de tarjetas de pago ni direcciones de facturación.

## 6. Privacidad de los Niños y Contacto

- WaxMatrix está destinado al público general y coleccionistas, y no recopila deliberadamente información personal de niños menores de 13 años (o la edad aplicable en su jurisdicción).

Para preguntas sobre privacidad, solicitudes de eliminación de datos o soporte, comuníquese con:  
**Northfield Software LTD**  
89 Queens Head Road, Birmingham, Reino Unido  
Correo electrónico: `maanindersinghsidhu@gmail.com`
