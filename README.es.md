# SemplicePhone

**El teléfono sencillo para los abuelos.** Un launcher de Android con pocos recuadros grandes, SOS,
recordatorios y una página web desde la que la familia lo configura todo a distancia. Gratis, sin
publicidad, software libre.

[![Última versión](https://img.shields.io/github/v/release/francescosorzini-dev/SemplicePhone?label=versi%C3%B3n)](../../releases/latest)
[![Build](https://github.com/francescosorzini-dev/SemplicePhone/actions/workflows/build.yml/badge.svg)](../../actions/workflows/build.yml)
[![Licencia GPL-3.0](https://img.shields.io/badge/licencia-GPL--3.0-blue)](LICENSE)
![Android 10+](https://img.shields.io/badge/Android-10%2B-3DDC84?logo=android&logoColor=white)
![Idiomas](https://img.shields.io/badge/idiomas-es%20%C2%B7%20en%20%C2%B7%20it%20%C2%B7%20de%20%C2%B7%20fr-orange)

[Italiano](README.md) · [English](README.en.md) · [Deutsch](README.de.md) · [Français](README.fr.md) · **Español**

<p align="center">
  <img src="fastlane/metadata/android/es-ES/images/phoneScreenshots/1_home.png" width="260" alt="Inicio con recuadros grandes, tiempo y llamadas perdidas">
  <img src="fastlane/metadata/android/es-ES/images/phoneScreenshots/3_reminder.png" width="260" alt="Recordatorio a pantalla completa">
  <img src="fastlane/metadata/android/es-ES/images/phoneScreenshots/6_home_button.png" width="260" alt="Botón INICIO sobre otras apps">
</p>

**[⬇ Descargar el APK](../../releases/latest/download/SemplicePhone.apk)** · [Instalación](#descargar-e-instalar) · [Portal para la familia](#para-la-familia-el-portal) · [Privacidad](PRIVACY.es.md)

## Para quien lo usa

- **Pocos recuadros grandes y claros.** Cada recuadro hace una sola cosa: llamar a María, abrir
  WhatsApp, enviar un SMS, abrir una web. Letra grande, colores intensos y un tipo de letra muy legible.
- **SOS.** Basta con mantenerlo pulsado: empieza una cuenta atrás que se puede cancelar, luego una
  llamada al primer familiar (si no contesta, al siguiente) y un SMS con la ubicación a todos.
- **Recordatorios de medicinas y actividades** (medicina, ducha, compra, cita médica, partida de
  cartas…): alarma a pantalla completa incluso con el teléfono bloqueado, con la foto de la pastilla.
  Suena hasta que alguien pulsa «Tomada» o «Hecho».
- **Citas.** Un recuadro muestra los recordatorios solo para leer, divididos en Todos los días,
  Recurrentes, Hoy, Mañana, Pasado mañana y Próximamente (las secciones las elige la familia); una
  pulsación larga lee una línea en voz alta. Los buenos días hablados dicen las citas del día con las
  horas en palabras y el tiempo del recuadro de Tiempo elegido («Tiempo de»).
- **Llamadas perdidas.** El recuadro muestra quién llamó y aún no se le ha devuelto la llamada: un
  toque en el nombre y se le llama.
- **No hay forma de perderse.** Un botón «Inicio» sigue visible dentro de las demás apps: un toque y se
  vuelve aquí. Cada app se abre en su primera pantalla, no en la última página que se dejó a medias.
- **Buscar apps.** Un recuadro abre la búsqueda dentro del launcher: se escribe o se dice parte del
  nombre (incluso las iniciales, «gm» para Google Maps) y un toque abre la app.
- **Voz.** Una pulsación larga lee el recuadro en voz alta, o la hora en el reloj. Antes de llamar, el
  teléfono dice «Llamando a María». También funciona con TalkBack: cada recuadro tiene un nombre que
  leer, incluso los que no tienen texto.
- **Tiempo, fotos de familia y reloj de mesilla** mientras se carga.
- **Llamadas más seguras y sencillas.** Los números desconocidos se pueden bloquear: solo pasan los
  contactos y la familia. Altavoz automático, el teléfono dice quién llama y, si llama un familiar y
  nadie contesta, contesta solo en altavoz (para quien se ha caído o no encuentra el teléfono).
- **Mensajes de la familia** a pantalla completa y leídos en voz alta, hasta que se toca «Leído».
- **Mensajes sin leer.** Un recuadro muestra los SMS y mensajes de WhatsApp sin leer: un toque abre la
  conversación, una pulsación larga la lee en voz alta.
- **Videollamadas de WhatsApp y Telegram** con un toque en la foto del familiar.
- **Herramientas**: linterna, lupa (cámara con zoom e imagen congelada), «¿Dónde estoy?» dicho en voz
  alta, «¿Me llamas?» a un familiar, música de las carpetas del teléfono, noticias leídas en voz alta.
- **Contra las estafas**: aviso si se instala una app de control remoto (AnyDesk, TeamViewer…; la familia
  puede permitir las que usa y añadir otras por nombre), enlaces
  de desconocidos señalados y que no se pueden abrir, bloqueo de las llamadas de pago y al extranjero,
  aviso a la familia por llamadas largas con desconocidos.
- **Seguridad**: detección de caídas con «¿Estás bien?» y sensibilidad ajustable, avisos por SIM
  retirada y teléfono sin usar, calor extremo, zona segura (edición Avanzada), ficha para los servicios
  de emergencia en la pantalla SOS.
- **Comodidad**: respuestas de voz a los mensajes de la familia, existencias de pastillas, buenos días
  hablado, volumen de llamada alto, texto grande en todas las apps, aviso en el inicio si internet está
  apagado o el modo avión activado (se puede desactivar); un recuadro cuando falta un permiso (p. ej. el SOS solo abriría el teclado), con aviso a la familia.
- **Avisos en el inicio sin mover los recuadros**: los avisos fijos (mensaje, permiso, batería, internet,
  inicio) comparten una fila arriba con el más importante y «+N», que al tocarla abre la lista; los avisos
  breves aparecen encima de la cuadrícula; con «mantener pulsado para abrir» el propio recuadro muestra un
  anillo que se llena y, tras un toque demasiado corto, un borde amarillo con «Mantén pulsado».
- **Álbum.** Las fotos subidas y las de las carpetas del teléfono (Cámara, WhatsApp) pasan solas; un
  toque abre la foto a pantalla completa solo con símbolos grandes (‹ ›, presentación, girar, X arriba);
  también gira con el teléfono; presentación sin botones hasta que se toca; vídeos con ▶/❚❚ en el centro,
  ⏮, barra de progreso y volumen; zoom con dos dedos si se activa en el recuadro.
- **Radio.** Un recuadro con las emisoras favoritas: ▶/■ enorme, emisora anterior y siguiente,
  volumen (solo símbolos).
- **Noche tranquila.** De noche el teléfono no suena, salvo para los números SOS. Por la tarde, si la
  batería está baja, recuerda en voz alta que hay que cargarlo.
- **Contra los toques involuntarios**: los recuadros se pueden abrir solo manteniéndolos pulsados.
  Tema de alto contraste u oscuro por la noche.
- **Una sola forma de usarlo todo.** Cada pantalla grande tiene arriba el título con su símbolo y
  la X para cerrar a la derecha; los colores tienen un significado (rojo solo para el SOS, verde para «sí», naranja para
  «atención»); símbolos dibujados a propósito en lugar de emojis, iguales en el teléfono y en el portal.
  Si se quiere, iconos de las apps de un solo color, el del recuadro, y texto todo en mayúsculas.
- **Copia de seguridad** de los ajustes en el teléfono, para exportarla a un archivo e importarla en un
  teléfono nuevo, incluso sin portal.
- **SOS de Android**: en muchos teléfonos, pulsar 5 veces el botón de encendido llama a emergencias
  (Ajustes › Seguridad y emergencias › SOS de emergencia). Vale la pena activarlo.

<p align="center">
  <img src="fastlane/metadata/android/es-ES/images/phoneScreenshots/2_sos.png" width="200" alt="SOS con cuenta atrás">
  <img src="fastlane/metadata/android/es-ES/images/phoneScreenshots/4_editor.png" width="200" alt="Editor de la pantalla">
  <img src="fastlane/metadata/android/es-ES/images/phoneScreenshots/5_tile.png" width="200" alt="Edición de un recuadro">
  <img src="fastlane/metadata/android/es-ES/images/phoneScreenshots/7_tools.png" width="200" alt="Página de herramientas: linterna, lupa, ¿Dónde estoy?, ¿Me llamas?, música, noticias">
</p>

## Para la familia: el portal

Un solo archivo PHP para poner en el propio espacio web ([`tools/remote-server`](tools/remote-server/README.es.md)).
Desde ahí se configuran los recuadros, el SOS y los recordatorios con un editor visual y se publica en
el teléfono. Los cambios van firmados: el teléfono solo acepta los de su propio portal.

<p align="center"><img src="docs/images/portal-es.png" width="720" alt="Editor del portal"></p>

- **Avisos** por Telegram o correo: SOS con ubicación, recordatorio no confirmado, batería baja,
  teléfono que no da señales, llamadas bloqueadas.
- **Fotos de los familiares** en los recuadros de llamada, subidas desde el portal.
- **Videomensajes**: un vídeo corto desde el portal aparece a pantalla completa y empieza solo; se
  cierra con la X de arriba. Si el archivo es demasiado pesado para el alojamiento, el navegador lo
  reduce antes de enviarlo.
- **Configuración guiada al primer inicio** (en el teléfono): preguntas sencillas (en el idioma de quien configura) para
  un familiar, la propia persona (con pruebas de lectura, toque y oído, preguntas en voz alta), un
  cuidador, o recuperación desde portal, copia o plantilla. Las respuestas se combinan, el resumen indica
  los conflictos con los consejos y luego permisos de uno en uno, PIN y SOS de prueba. Se repite desde los
  ajustes, también solo una parte.
- **Plantillas según la situación** (autónomo, solo llamadas, memoria frágil, poca vista, poco oído,
  manos que tiemblan), desde los ajustes y en la configuración guiada del portal.
- **Calendario familiar**: las citas de un calendario de Google, Outlook o iCloud (dirección iCal) se
  convierten en recordatorios en el teléfono, también la tarde anterior.
- **Configuración guiada en el portal**: unas pocas preguntas (a quién llama, qué necesita, qué medicinas) y la
  pantalla está lista.
- **Mensaje al teléfono** (a pantalla completa y leído en voz alta, con confirmación de lectura) y
  **«Hacer sonar»** a todo volumen incluso en silencio, para encontrarlo en casa.
- **«¿Dónde está?»**: ubicación del teléfono a petición, solo si se ha permitido en el teléfono.
- **Resumen semanal** cada lunes y una ficha «Últimos 7 días» para cada teléfono.
- **Los cambios hechos en el teléfono** (fotos incluidas) pasan a ser también la versión actual en el
  portal, con la lista de lo que ha cambiado; avisa de los permisos que faltan.
- **Historial de versiones**, copia de la configuración de un teléfono a otro.
- **Conexión con código QR**: se escanea el código del portal con la cámara del teléfono, luego PIN y
  confirmación.
- **Acceso protegido**: verificación en dos pasos opcional (código de una app de autenticación, códigos
  de recuperación) y bloqueo tras 5 intentos fallidos.

Los ajustes también se pueden cambiar en el teléfono: 5 toques rápidos (en 3 segundos) en el reloj o en
un espacio vacío del inicio, y luego el PIN.

### Conectar el teléfono con el código QR

En la página «Teléfonos» del portal hay un código QR. Se escanea con la cámara del teléfono que se
quiere conectar (o con Google Lens), se abre el enlace y se pulsa «Conectar a SemplicePhone». El
teléfono pide el PIN de los ajustes y muestra el nombre del sitio: solo se conecta después de
«Conectar».

<p align="center">
  <img src="docs/images/portal-qr-es.png" width="430" alt="Código QR de conexión en el portal">
  <img src="docs/images/portal-pair-es.png" width="180" alt="Página abierta desde el código QR en el teléfono">
  <img src="fastlane/metadata/android/es-ES/images/phoneScreenshots/8_pair.png" width="180" alt="Confirmación de la conexión en el teléfono">
</p>

### Acceso protegido al portal

En la página «Acceso» se puede activar la verificación en dos pasos: después de la contraseña, el
portal pide un código de 6 cifras de una app de autenticación (Aegis, 2FAS, Google o Microsoft
Authenticator…). Al activarla muestra 8 códigos de recuperación que hay que guardar. Tras 5 intentos
fallidos, el portal espera 15 minutos. Detalles en la [guía del portal](tools/remote-server/README.es.md).

<p align="center"><img src="docs/images/portal-access-es.png" width="520" alt="Activación de la verificación en dos pasos"></p>

## Descargar e instalar

### Qué edición

| | **SemplicePhone** | **SemplicePhone Avanzada** |
|---|---|---|
| Dónde | aquí (GitHub), F-Droid ³, Google Play ⁴ | solo aquí (GitHub) |
| Descarga | [SemplicePhone.apk](../../releases/latest/download/SemplicePhone.apk) | [SemplicePhone-completo.apk](../../releases/latest/download/SemplicePhone-completo.apk) |
| Se instala | desde el navegador del teléfono ² o desde una tienda | con ADB desde un ordenador |
| Inicio, SOS, recordatorios, timbre, batería, gestión remota | ✅ | ✅ |
| Llamadas perdidas, puntos de no leídos, mosaico «Mensajes sin leer» | ✅ ¹ | ✅ |
| Llamadas perdidas también de antes de la instalación (registro del sistema) | — ⁵ | ✅ |
| Comando SMS «#ACTUALIZAR», zona segura (ubicación en segundo plano) | — | ✅ |
| Actualización automática (silenciosa con Device Owner) | desde el navegador o la tienda | ✅ |

¹ Desde Android 13, el acceso a las notificaciones de una app descargada desde el navegador hay que
desbloquearlo una vez: Ajustes › Aplicaciones › SemplicePhone › menú ⋮ › «Permitir ajustes
restringidos». Instalada desde una tienda no hace falta.

² Donde Google ha activado la protección reforzada contra el fraude, Play Protect puede bloquear la
instalación: ver [«Aplicación bloqueada para proteger tu dispositivo»](#aplicación-bloqueada-para-proteger-tu-dispositivo).

³ Próximamente: ver [Tiendas](#tiendas).

⁴ En Google Play, mientras Google no apruebe la excepción para los SMS de emergencia, el SOS llama y
después abre Mensajes ya rellenado (basta con pulsar Enviar); las alarmas de los recordatorios hay
que permitirlas una vez.

⁵ La lista se construye con el «Filtro de llamadas» (SemplicePhone elegida como app de filtro de
llamadas): contiene las llamadas recibidas desde ese momento.

Desde la 0.21 las ediciones comparten casi todas las funciones (las diferencias están en la tabla). La Avanzada usa además la
recepción de SMS, la instalación de APK, la ubicación en segundo plano y el registro de llamadas, que
Google Play Protect bloquea en las apps descargadas de internet: por eso se instala con ADB. Todas
las ediciones están firmadas con la misma clave: se pasa de una a otra instalando encima, sin perder
los ajustes.

### Edición estándar, paso a paso

1. Desde el teléfono, abre el enlace **SemplicePhone.apk** y confirma la descarga.
2. **«¿Instalar apps desconocidas?»**: permite que el navegador instale apps. Se hace una sola vez.
3. **«Se recomienda analizar la aplicación»** (Play Protect): pulsa **Analizar aplicación**. Aparece
   con cada versión nueva, hasta que Google conoce ese archivo.
4. Si aparece **«Aplicación dañina bloqueada»**, es un falso positivo debido a los permisos del SOS
   (SMS, ubicación, llamadas). Pulsa **Instalar de todos modos**. El código fuente está aquí y se puede
   comprobar. Si en cambio aparece **«Aplicación bloqueada para proteger tu dispositivo»** solo con el
   botón «Aceptar», lee [la sección de abajo](#aplicación-bloqueada-para-proteger-tu-dispositivo).
5. Abre SemplicePhone: empieza la **configuración guiada** (se puede saltar). Hace algunas
   preguntas, pide los permisos uno a uno y el PIN, y propone un SOS de prueba.
6. Toca el aviso «Toca aquí para usar SemplicePhone como pantalla de inicio».
7. Para cambiar algo más adelante: toca **5 veces seguidas, rápido,** el reloj o un espacio vacío del
   inicio (también entre los recuadros), escribe el PIN, haz los cambios y pulsa **Guardar**.

### «Aplicación bloqueada para proteger tu dispositivo»

Es la *protección mejorada contra el fraude* de Google Play Protect, activa en cada vez más países.
Bloquea, **sin opción de «Instalar de todos modos»**, las apps descargadas desde un navegador, una app
de mensajería o un gestor de archivos que declaran ciertos permisos sensibles: recibir o leer SMS,
**acceso a las notificaciones**, accesibilidad. Son los permisos que usan los troyanos bancarios.

SemplicePhone declara el acceso a las notificaciones también en la edición estándar (puntos de no
leídos y recuadro «Mensajes sin leer»), y la edición Avanzada además recibe SMS: por eso puede aparecer
el bloqueo. No significa que se haya encontrado nada dañino: la comprobación mira los permisos y la
procedencia del archivo, no lo que hace la app.

Cómo instalar:
1. **Desactiva el análisis solo durante la instalación**: Play Store › icono del perfil › **Play
   Protect** › rueda dentada arriba › desactiva **«Analizar aplicaciones con Play Protect»**.
2. Instala el APK.
3. **Vuelve a activar el análisis enseguida**, en el mismo menú.

Si no, desde un ordenador con la depuración USB: `adb install -r SemplicePhone.apk` (ver
[Edición Avanzada](#edición-avanzada-adb)). Las actualizaciones siguientes firmadas con la misma clave
no suelen bloquearse.

Cuando la app esté en F-Droid y Google Play, instalándola desde allí el bloqueo no aparecerá.

### «Por tu seguridad, este ajuste no está disponible actualmente»

Son los *ajustes restringidos* de Android. Se aplican a las apps instaladas desde un archivo
descargado:
- desde Android 13 bloquean el acceso a las notificaciones;
- desde Android 15 también los permisos de **SMS**, es decir, el SMS del SOS y el aviso de batería.

Cómo desbloquearlos:
1. intenta una vez conceder el permiso, para que aparezca la opción;
2. ve a **Información de la app** de SemplicePhone (en el editor está el botón «Abrir información de la
   app»), toca **⋮** arriba a la derecha y elige **Permitir ajustes restringidos**;
3. vuelve al editor y pulsa «Conceder permisos».

En algunos teléfonos (OnePlus, Oppo, Realme con OxygenOS/ColorOS recientes) el menú ⋮ no está.
Entonces, desde un ordenador:

```
adb shell appops set app.semplicephone ACCESS_RESTRICTED_SETTINGS allow
```

Mientras el permiso de SMS siga bloqueado, el SOS funciona igual: empieza la llamada y la pantalla
muestra **«Enviar ubicación»**, que abre Mensajes con destinatarios, texto y ubicación ya preparados.
El aviso al portal (Telegram/correo) sale de todos modos por internet.

### Edición Avanzada (ADB)

1. En el teléfono, activa **Opciones para desarrolladores → Depuración USB**.
2. Conecta el teléfono al ordenador y acepta la huella. Después:

```
adb install -r SemplicePhone-completo.apk
adb shell appops set app.semplicephone ACCESS_RESTRICTED_SETTINGS allow
```

Las actualizaciones siguientes las instala la propia app (Gestión remota → Buscar actualizaciones), en
silencio si es Device Owner.

### Tiendas

| | Edición | Estado | Guía |
|---|---|---|---|
| **F-Droid** | SemplicePhone, el mismo APK firmado por nosotros (build reproducible verificado) | en espera: F-Droid acepta apps con al menos 3 meses de vida, se vuelve a solicitar desde febrero de 2027 | [`tools/fdroid`](tools/fdroid) |
| **Google Play** | SemplicePhone (edición play): las mismas funciones; mientras Google no apruebe la excepción para los SMS de emergencia, el SOS abre Mensajes ya preparado | en pruebas internas; después prueba cerrada obligatoria de 14 días | [`tools/play`](tools/play) |

Todas las ediciones tienen el mismo paquete y la misma clave: se pasa de una a otra instalando encima.
Si la app llega de una tienda, la actualización dentro de la app se desactiva y actualiza la tienda.

### A partir de 2027

Desde enero de 2027 Google extiende a todos los países, poco a poco durante varios meses, la
obligación de instalar en los teléfonos certificados solo apps de desarrolladores verificados,
vengan de donde vengan (también GitHub y F-Droid). SemplicePhone se registrará a través de la Play
Console: el registro vale para el nombre del paquete y la clave de firma, así que también para los APK
de esta página. Sin registro, solo quedarían el procedimiento avanzado de Android o ADB.

### Protección avanzada (opcional, Device Owner)

En un teléfono recién restablecido y sin cuentas añadidas:

```
adb shell dpm set-device-owner app.semplicephone/.admin.AdminReceiver
```

Así se desbloquean:
- **Bloqueos**: inicio fijo, panel de notificaciones bloqueado, sin instalaciones ni desinstalaciones,
  sin restablecimiento de fábrica.
- **Permisos** concedidos automáticamente (no el acceso a las notificaciones).
- **Actualizaciones** silenciosas de la app, solo en la edición Avanzada.
- **Sin bloqueo de pantalla**: se enciende y ya se está en el inicio.

Cada opción se quita desde Ajustes › Protección, incluido el rol de Device Owner.

## Idiomas y privacidad

- App y portal en español, italiano, inglés, alemán y francés. La app sigue el idioma del teléfono;
  desde Android 13 se puede elegir uno solo para SemplicePhone. Los avisos a la familia llegan en el
  idioma del teléfono, o en el elegido en el portal para ese teléfono. Para traducir:
  [TRANSLATING.md](TRANSLATING.md).
- Sin cuenta, sin estadísticas, ningún dato al desarrollador. Con la gestión remota, los datos solo van
  al portal de la familia: [PRIVACY.es.md](PRIVACY.es.md).

## Para desarrolladores

La parte técnica, la compilación, el modelo de los recuadros y los límites conocidos están en el
[README en inglés](README.en.md#for-developers) y en el [README en italiano](README.md#per-sviluppatori).

```
./gradlew assembleStandardDebug testStandardDebugUnitTest
```

## Licencia

Software libre y gratuito, Copyright (C) 2026 Francesco Sorzini:
- **App de Android**: [GPL-3.0-or-later](LICENSE).
- **Portal** (`tools/remote-server`): [AGPL-3.0-or-later](tools/remote-server/LICENSE).

Quien lo modifique y lo redistribuya, u ofrezca el portal a otros a través de una red, debe publicar el
código fuente con la misma licencia. Componentes de terceros y avisos en [`NOTICE.md`](NOTICE.md). El
botón SOS contacta con los números configurados y no sustituye al 112.
