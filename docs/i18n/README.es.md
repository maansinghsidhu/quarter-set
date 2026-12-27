# QuarterSet — Libro mayor de impuestos trimestrales y deducciones 1099

QuarterSet (`com.northfield.quarterset`) es una mesa de trabajo Android orientada a funcionar sin conexión para contratistas 1099, freelancers y propietarios únicos. Desarrollado con Kotlin, Jetpack Compose, Material 3, Room y Jetpack Glance, calcula el beneficio neto del Anexo C del IRS, el impuesto de autoempleo del 15.3%, la deducción QBI del 20%, los pagos trimestrales de puerto seguro (safe-harbor) del 1040-ES al 100%/110%, las proporciones de metros cuadrados de la oficina en casa y los registros de millaje por odómetro — todo sin muros de inicio de sesión obligatorios ni consumo de batería por GPS en segundo plano.

## Capacidades principales

- **Mesa de trabajo gratuita sin conexión**:
  - Visualizador gráfico de cubetas de impuestos trimestrales Safe-Harbor (`Canvas`) y cuenta regresiva para fechas límites del Formulario 1040-ES.
  - Beneficio neto del Anexo C, impuesto SE del 15.3% (base 92.35% + ajuste de mitad de SE), deducción QBI del 20% y proyecciones federales/estatales.
  - Deslizador interactivo de relación de plano de oficina en casa que compara el método simplificado del IRS ($5/sq ft hasta $1,500) frente al % de gastos reales.
  - Registro ilimitado de millaje por delta de odómetro y exportaciones saneadas en CSV y JSON del Anexo C y millaje.
  - Widget de pantalla de inicio Glance y accesos directos de aplicaciones para registrar viajes con 1 toque.
- **QuarterSet Pro (Google Play Billing v8)**:
  - Clasificador de fotos de recibos y formularios 1099-NEC mediante Gemini 2.5 Flash para el Anexo C.
  - Exportación de paquete fiscal en PDF con la marca del CPA.
  - Sincronización en la nube opcional con Google Sign-In aislado por inquilino y Google Cloud Firestore.
  - Analítica interanual YoY de tasas impositivas efectivas y variaciones trimestrales.

## Privacidad y soporte

- Política de privacidad: [PRIVACY_POLICY.es.md](PRIVACY_POLICY.es.md)
- Desarrollador: Northfield Software LTD (`maanindersinghsidhu@gmail.com`)
