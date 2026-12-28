# BaitLog (`com.northfield.baitlog`) — Español

**Calculadora offline de dilución de mezclas EPA, mapa interactivo de estaciones de cebo perimetral y bitácora de cumplimiento para técnicos de control de plagas.**

## Características
- **Motor de dilución EPA offline**: Compatible con pulverizadores B&G de 1 galón, mochilas de 4 galones, equipos de camioneta de 50/100 galones y zanjas termiticidas lineales (`4 gal / 10 pies lineales`), convirtiendo `fl oz / 1,000 pies cuadrados`, `fl oz / gal` y `% de ingrediente activo final` con límites automáticos de la etiqueta EPA.
- **Lienzo perimetral con zoom y desplazamiento**: Coloque pines numerados de estaciones de roedores (`S-01`, `S-02`…), cambie el estado (`Intacta`, `Consumo parcial`, `Vacía`, `Dañada`) con un toque, coloque marcadores de entrada (`E-01`) y dibuje muros perimetrales.
- **Bitácora de cumplimiento y exportaciones seguras**: Registre el N.º de registro EPA, N.º de lote, plaga objetivo y método de aplicación. Exporte registros CSV, mapas de actividad en texto plano y respaldos JSON cifrados localmente.
- **Accesos directos y widget de Glance**: Inicie directamente en zanjas termiticidas, bifentrina perimetral o geles interiores, y vea los recuentos de estaciones en vivo en su pantalla de inicio.
- **BaitLog Pro (Google Play Billing v8)**: Desbloquea OCR de etiquetas EPA y extracción de evidencias con Gemini 2.5 Flash IA, reportes PDF de cumplimiento estatal con número de licencia y firma, mapas de calor de consumo comercial, alertas de inventario y sincronización en la nube opcional con Firebase.

## Pila Tecnológica
- Kotlin, Jetpack Compose, Material 3 (`Archivo` + `Roboto Mono` `tnum`), Room (`exportSchema = true`), DataStore, Glance AppWidget, Google Play Billing v8 (`8.0.0`), Firebase AI Logic (`gemini-2.5-flash`), Identity Platform Tenant Auth + Cloud Firestore.

## Licencia y Privacidad
- [Licencia MIT](LICENSE)
- [Política de Privacidad](PRIVACY_POLICY.md)
