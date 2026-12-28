# Política de Privacidad — BaitLog (`com.northfield.baitlog`)

**Fecha de vigencia:** 28 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (Maani Singh)  
**Dirección registrada:** 89 Queens Head Road, Birmingham, Reino Unido  
**Correo electrónico de contacto:** maanindersinghsidhu@gmail.com  
**Política en línea:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#bait-log

## 1. Almacenamiento local y offline-first
BaitLog almacena sus sitios de servicio, coordenadas de pines de estaciones de cebo, marcadores de exclusión, registros de aspersión EPA, inventario químico y perfil de licencia de aplicador **localmente en su dispositivo** mediante Android Room y DataStore. Los cálculos de tanques, el mapeo perimetral, las exportaciones CSV/JSON y los reportes PDF operan 100% offline sin necesidad de cuenta.

## 2. Inicio de sesión con Google y Sincronización Cloud opcional (Pro)
Si elige iniciar sesión con Google en Ajustes para sincronizar registros entre dispositivos, BaitLog se autentica mediante Google Credential Manager y un inquilino aislado de Firebase Authentication (`bait-log-k8j5g`). Sus propiedades y registros se almacenan estrictamente bajo su ID de usuario (`/users/{uid}/...`) en Cloud Firestore (`bait-log`). Puede cerrar sesión en cualquier momento y continuar usando BaitLog localmente.

## 3. Cámara y Escáner de etiquetas con IA (Pro)
BaitLog solicita `android.permission.CAMERA` únicamente cuando toca **Tomar foto** en el escáner de etiquetas y evidencias EPA. Las fotos capturadas o seleccionadas de la galería se envían exclusivamente a Google Firebase AI Logic (`gemini-2.5-flash`) para extraer números de registro EPA, ingredientes activos, tasas de dilución y notas de tratamiento, y no se utilizan con fines publicitarios.

## 4. Pagos (Google Play Billing)
Las suscripciones opcionales de BaitLog Pro (`$5.99/mes`, `$39.99/año`) y el desbloqueo vitalicio (`$69.99`) se procesan exclusivamente a través de Google Play Billing. Northfield Software LTD nunca recibe ni almacena los datos de su tarjeta de pago.

## 5. Eliminación de datos y contacto
Para solicitar la eliminación de registros sincronizados en la nube o realizar preguntas de privacidad, envíe un correo a **maanindersinghsidhu@gmail.com**.
