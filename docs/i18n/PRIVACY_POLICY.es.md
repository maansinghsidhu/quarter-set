# Política de Privacidad — QuarterSet

**Fecha de vigencia:** 27 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, Reino Unido  
**Contacto:** maanindersinghsidhu@gmail.com  
**URL web:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quarter-set

## 1. Propiedad de datos con prioridad local
QuarterSet almacena tus entradas de ingresos 1099, deducciones del Anexo C, ajustes de superficie de oficina en casa y registros de millaje por odómetro localmente en tu dispositivo mediante Android Room y DataStore. Los cálculos fiscales principales y las exportaciones CSV funcionan 100% sin conexión, sin creación de cuentas ni rastreadores publicitarios.

## 2. Cero permisos sensibles
QuarterSet **no solicita permisos de ubicación en segundo plano, cámara, contactos o almacenamiento**. Cuando seleccionas opcionalmente una foto de recibo para la clasificación de IA Pro, QuarterSet utiliza el selector de fotos del sistema Android (`PickVisualMedia`) para que solo se lea la foto que elijas.

## 3. Respaldo en la nube opcional y clasificación por IA (QuarterSet Pro)
- **Sincronización opcional con Google Sign-In y Cloud Firestore**: Si decides activarla en los ajustes, tus registros del libro mayor se almacenan bajo tu ruta de usuario aislada (`/users/{uid}/...`) en nuestro proyecto de Firebase protegido (`fleet-03-maani`). Puedes cerrar sesión o exportar/eliminar tus datos en cualquier momento.
- **Clasificador de recibos Gemini 2.5 Flash**: Solo el texto o las imágenes de los recibos que envíes explícitamente para su clasificación se transmiten a Firebase AI Logic.
- **Google Play Billing**: Las suscripciones y compras vitalicias se procesan de forma segura mediante Google Play.

## 4. Retención y eliminación de datos
Los registros locales se eliminan cuando borras entradas o desinstalas la aplicación. Para solicitar la eliminación de registros opcionales en la nube, envía un correo a `maanindersinghsidhu@gmail.com` o visita nuestra página de eliminación de cuentas.
