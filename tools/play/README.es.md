# Publicar en Google Play

[Italiano](README.md) · [English](README.en.md) · [Deutsch](README.de.md) · [Français](README.fr.md) · **Español**

En Play va la **edición play** (flavor `play`). Es igual a la estándar salvo en tres puntos (desde la 0.21 las funciones son las mismas):
- **no envía SMS por sí sola**: la política de Play reserva el permiso a las apps de SMS
  predeterminadas. Durante el SOS sale la llamada y después la pantalla muestra «ENVIAR
  UBICACIÓN», que abre Mensajes ya rellenado;
- **recordatorios con `SCHEDULE_EXACT_ALARM`** en lugar de `USE_EXACT_ALARM`, que Play reserva a
  despertadores y calendarios. Desde Android 14 hay que permitir «Alarmas y recordatorios», y el
  editor de recordatorios lo pide;
- **llamadas perdidas con el «Filtro de llamadas»**, como en la edición estándar desde la 0.21: el
  registro de llamadas del sistema (`READ_CALL_LOG`) solo está en la edición Avanzada de GitHub. El
  acceso a las notificaciones (puntos, lectura en voz alta, enlaces sospechosos) está como en las
  demás ediciones;
- **sin actualización desde la app**: actualiza Play.

Mismo nombre de paquete (`app.semplicephone`) y misma clave que las otras ediciones: quien tiene
el APK de la web puede pasar a Play y viceversa sin perder los ajustes.

Cada versión de GitHub contiene `SemplicePhone-play-X.Y.Z.aab`, ya firmado con nuestra clave: es
el archivo que hay que subir (página de la versión › *Assets*).

Todo se puede hacer también desde el móvil: Play Console funciona en el navegador y `pepk` se
ejecuta en [Termux](https://f-droid.org/packages/com.termux/) (`pkg install openjdk-21`,
`termux-setup-storage`).

## 1. Cuenta de desarrollador

1. <https://play.google.com/console/signup>: cuenta **personal**, 25 USD una sola vez, documento
   de identidad y verificación del teléfono. El nombre del desarrollador y el correo de contacto
   son públicos.
2. En las cuentas personales creadas después del 13 de noviembre de 2023, antes de producción
   hace falta una **prueba cerrada con al menos 12 testers inscritos durante 14 días seguidos**
   ([requisitos](https://support.google.com/googleplay/android-developer/answer/14151465)). Quien
   se da de baja antes pone a cero su propia cuenta de días. Familiares y amigos con cuenta de
   Google valen perfectamente: aceptan la invitación, instalan la app desde Play y la mantienen.

El registro de la app en Play vale también para la **verificación de desarrolladores de Android**
que Google extiende a todos los países desde enero de 2027: con la misma clave de firma cubre
también los APK de GitHub. Comprueba en la Console que el paquete aparece como registrado.

## 2. Crear la app y la clave de firma (una vez)

1. Console › **Crear aplicación**: nombre «SemplicePhone», idioma predeterminado **italiano**,
   tipo «Aplicación», «Gratis», acepta las declaraciones. Si se pide el **nombre del paquete**,
   escribe exactamente `app.semplicephone`.

   > El nombre del paquete de una app en Play no se puede cambiar nunca: si es incorrecto (por
   > ejemplo un `com.algo.myapp` de prueba), Play rechaza el AAB con «El paquete … debe llamarse
   > …». Se elimina la app nunca publicada (Configuración › Configuración avanzada › Eliminar
   > aplicación) y se crea una nueva.

2. **Firma de aplicaciones de Play**
   ([guía](https://support.google.com/googleplay/android-developer/answer/9842756)), **antes de
   subir el primer AAB**: Pruebas › Pruebas internas › Crear versión › firma de la aplicación ›
   *Usar otra clave* › **Exportar y subir una clave desde un almacén de claves Java**.
   - Descarga `pepk.jar` y la clave de cifrado (`encryption_public_key.pem`) desde la Console.
   - En la misma carpeta que el almacén de claves de SemplicePhone ejecuta:

     ```
     java -jar pepk.jar --keystore=SemplicePhone-release.jks --alias=semplicephone \
       --output=semplicephone-key.zip --include-cert --rsa-aes-encryption \
       --encryption-key-path=encryption_public_key.pem
     ```

     `pepk` pide las dos contraseñas (almacén y clave) **desde el terminal**: hay que lanzarlo a
     mano, no desde un script que se las pase.
   - Sube `semplicephone-key.zip`.

   Así Play firma con la misma clave que los APK de la web. Antes, por seguridad, comprueba que el
   almacén de claves es el correcto:
   `keytool -list -v -keystore SemplicePhone-release.jks -alias semplicephone`.

> Si se salta este paso, Play genera una clave propia. Los usuarios tendrían que desinstalar el
> APK de la web para pasar a Play, y viceversa, y el registro para la verificación de
> desarrolladores no cubriría los APK de GitHub.

## 3. Ficha de Play Store (Crecimiento › Presencia en Play Store › Fichas de Play Store › Ficha principal)

Los textos para Play están en [`listing/<idioma>/`](listing): son los de F-Droid adaptados a la
edición play (SOS con «Enviar ubicación», «Llamadas perdidas» y «Mensajes» que abren las apps del
teléfono, sin aviso de enlaces sospechosos). Idioma predeterminado `it-IT`; después `en-US`,
`de-DE`, `fr-FR`, `es-ES` con «Gestionar traducciones».

| Campo | Archivo |
|---|---|
| Nombre de la app (máx. 30) | `listing/<idioma>/title.txt` |
| Descripción breve (máx. 80) | `listing/<idioma>/short_description.txt` |
| Descripción completa (máx. 4000) | `listing/<idioma>/full_description.txt` |
| Icono 512×512 | `fastlane/metadata/android/<idioma>/images/icon.png` |
| Gráfico de funciones 1024×500 | `fastlane/metadata/android/<idioma>/images/featureGraphic.png` |
| Capturas de teléfono (8) | `listing/<idioma>/images/phoneScreenshots/1_home.png` … `8_pair.png` |

Desde el móvil se descargan de las direcciones `raw.githubusercontent.com`, por ejemplo
<https://raw.githubusercontent.com/francescosorzini-dev/SemplicePhone/main/tools/play/listing/es-ES/full_description.txt>.
Las descripciones usan `<b>`, `<ul>`, `<li>`, que Play acepta.

Las capturas para Play se hacen con la edición play (workflow **screenshots** con la edición
«play», ver [tools/screenshots](../screenshots/README.md)). Las de `fastlane/` son de la edición
estándar: muestran la lista de llamadas perdidas y el SMS automático del SOS, que en Play no
existen.

- **Configuración de Play Store**: categoría **Personalización**, etiquetas launcher y
  accesibilidad, correo de contacto (obligatorio y público).
- **Política de privacidad** (una sola dirección; la inglesa enlaza a los demás idiomas):
  <https://github.com/francescosorzini-dev/SemplicePhone/blob/main/PRIVACY.en.md>

## 4. Contenido de la aplicación (Política › Contenido de la aplicación)

- **Clasificación de contenido**: cuestionario IARC, categoría «Utilidad»; sin contenido
  sensible.
- **Público objetivo**: 18+. No dirigida a niños.
- **Anuncios**: no.
- **Acceso a la aplicación**: todo es accesible sin iniciar sesión. Indica que los ajustes se
  abren con 5 toques rápidos en el reloj (o en un espacio vacío de la pantalla de inicio) y que
  el PIN se elige en el primer acceso.
- **Apps de salud**
  ([declaración](https://support.google.com/googleplay/android-developer/answer/14738291),
  [política](https://support.google.com/googleplay/android-developer/answer/13996823)): declarar
  las funciones sin presentarlas como dispositivo médico: recordatorios de medicamentos escritos
  por la familia, detección de caídas con llamada a la familia, ficha de emergencias. Sin acceso a
  Health Connect.
- **Apps gubernamentales / financieras / de noticias**: no (el mosaico «Noticias» lee fuentes
  elegidas por la familia, no es una app de noticias).

### Seguridad de los datos ([guía](https://support.google.com/googleplay/android-developer/answer/10787469))

Los datos salen del teléfono **solo si** un familiar activa la gestión remota, hacia su propio
servidor (no el del desarrollador). Por prudencia, declararlos como recogidos, opcionales:

| Tipo | Recogido | Compartido | Finalidad | Opcional |
|---|---|---|---|---|
| Ubicación › Ubicación precisa (SOS y «¿Dónde está?» a petición del familiar, nunca en segundo plano en la edición Play) | sí | no | Funciones de la aplicación | sí |
| Salud y actividad física › Información de salud (resultados de los recordatorios de medicamentos, posible caída) | sí | no | Funciones de la aplicación | sí |
| Audio › Grabaciones de voz (respuestas de voz a los mensajes de la familia) | sí | no | Funciones de la aplicación | sí |
| Fotos y vídeos › Fotos (fotos elegidas en el teléfono para mosaicos y recordatorios, enviadas al portal) | sí | no | Funciones de la aplicación | sí |
| Información y rendimiento de la aplicación › Otros (batería, versión, permisos que faltan, ahorro de batería) | sí | no | Funciones de la aplicación | sí |
| Información y rendimiento de la aplicación › Registros de fallos (error que cerró la app, desde la 0.21) | sí | no | Funciones de la aplicación | sí |
| Actividad en la aplicación › Aplicaciones instaladas | sí | no | Funciones de la aplicación | sí |
| Actividad en la aplicación › Otras acciones (resultados de recordatorios, posible caída, SIM cambiada, teléfono sin usar, confirmación de lectura) | sí | no | Funciones de la aplicación | sí |
| ID de dispositivo u otros ID (ID aleatorio) | sí | no | Funciones de la aplicación | sí |
| Teléfono › Registro de llamadas (números desconocidos bloqueados, solo si el bloqueo está activo) | sí | no | Funciones de la aplicación | sí |

- Datos cifrados en tránsito: **sí** (solo HTTPS).
- Solicitud de eliminación: **sí**; se apaga la gestión remota o se desinstala la app; los datos
  se borran del portal.
- Contactos: usados solo en el teléfono, **no** recogidos.
- Movimiento (acelerómetro): analizado solo en el teléfono; sale solo el aviso de caída, ya
  incluido en «Otras acciones».
- Búsqueda por voz: la reconoce el servicio de voz del teléfono, no SemplicePhone.
- Tiempo: el mosaico del tiempo pide a Open-Meteo solo las coordenadas del lugar elegido por el
  familiar, sin ID; no hace falta declararlo (ningún dato del usuario).
- Fotos de familia/de pastillas subidas desde el portal, ficha de emergencias, calendario: van del
  portal del familiar al teléfono, no del teléfono.
- Copias de seguridad: se quedan en el teléfono; la exportación la inicia el usuario (selector de
  archivos del sistema).

### Declaraciones de permisos

Los vídeos de los servicios en primer plano están en [`videos/`](videos) (`fgs-radio.mp4`,
`fgs-fall.mp4`, edición play en inglés): se suben a YouTube como «No listado» y se pega el enlace.
Se rehacen con el workflow **fgs-videos** (`tools/screenshots/fgs-videos.sh`).

Guía oficial para servicios en primer plano y notificaciones a pantalla completa:
<https://support.google.com/googleplay/android-developer/answer/13392821>

| Permiso | Qué escribir |
|---|---|
| Notificaciones a pantalla completa (`USE_FULL_SCREEN_INTENT`) | «Función de alarma: los recordatorios (medicamentos y actividades) suenan a pantalla completa incluso con el teléfono bloqueado, como un despertador, y siguen hasta que la persona confirma. También el «¿Estás bien?» de la detección de caídas aparece a pantalla completa, para que la persona pueda responder antes de que salga el SOS.» |
| Alarmas exactas (`SCHEDULE_EXACT_ALARM`) | Normalmente no hace falta declaración. Si se pide: «Recordatorios fijados por el usuario a una hora precisa». |
| Administrador del dispositivo / Device Owner | «Opcional, activado por ADB por un familiar para impedir desinstalaciones y cambios accidentales en el teléfono de una persona mayor. Nunca se activa automáticamente.» |
| Rol «Filtro de llamadas» (`CallScreeningService`) | Sin permiso sensible: el rol se concede desde el diálogo del sistema. En la ficha: «bloquea las llamadas de números que no están en la agenda, para proteger a las personas mayores de las estafas telefónicas». |
| Mostrar sobre otras apps (`SYSTEM_ALERT_WINDOW`) | Sin declaración: es un acceso especial que el usuario concede en Ajustes. En la ficha: «botón Inicio sobre las otras apps, para que una persona mayor pueda volver siempre a la pantalla sencilla; opcional, activado por el familiar». |
| Responder llamadas (`ANSWER_PHONE_CALLS`) y estado del teléfono (`READ_PHONE_STATE`) | «Opcional: contesta solo, en altavoz, las llamadas de los números de emergencia fijados por la familia, para una persona mayor que se ha caído o no encuentra el teléfono. Durante el SOS el estado del teléfono indica si la llamada terminó enseguida, para llamar al siguiente familiar.» |
| Registro de llamadas (`READ_CALL_LOG`) | **No está** (reservado a las apps de teléfono predeterminadas; solo en la edición Avanzada de GitHub): la lista de llamadas perdidas la construye SemplicePhone con el rol «Filtro de llamadas» y se queda en el teléfono. El control al publicar bloquea el AAB si aparece el permiso. |
| Servicio en primer plano «reproducción multimedia» (`FOREGROUND_SERVICE_MEDIA_PLAYBACK`) | Declaración de servicios en primer plano: tipo «Reproducción multimedia». «Mosaico Radio: la persona mayor escucha una emisora de radio en streaming, que sigue con la pantalla apagada; se detiene con el botón de parar, desde la notificación o cuando entra una llamada.» Hace falta un vídeo corto de la radio sonando con su notificación. |
| Servicio en primer plano «salud» (`FOREGROUND_SERVICE_HEALTH`, `HIGH_SAMPLING_RATE_SENSORS`) | Declaración de servicios en primer plano: «Detección de caídas: el acelerómetro reconoce una caída y pregunta a la persona si está bien; sin respuesta inicia el SOS. Activo solo si lo elige la familia.» Vídeo del «¿Estás bien?». |
| Cámara, micrófono (`CAMERA`, `RECORD_AUDIO`) | Sin declaración especial: lupa y respuestas de voz, pedidos en el primer uso. |
| Rol de redirección de llamadas (`CallRedirectionService`) | Sin permiso: bloqueo de llamadas de pago/al extranjero elegido por la familia. |
| `WRITE_SETTINGS` | Acceso especial concedido por el usuario: texto grande, tiempo de pantalla y brillo. |
| Tráfico en claro (`usesCleartextTraffic` mediante `network_security_config`) | Sin declaración. Solo sirve para las emisoras de radio que emiten por HTTP; la configuración y el portal siguen siendo solo HTTPS. |
| Acceso a «No molestar» | «Vuelve a activar el timbre si la persona mayor silencia el teléfono por error; solo se puede activar desde los ajustes protegidos por PIN.» |

## 5. Publicación

1. **Pruebas › Pruebas internas** (hasta 100 testers, sin revisión larga): crea la versión, sube
   el AAB, nombre de la versión = número (p. ej. `0.20.1`), notas de la versión, **Guardar y
   publicar**. En la pestaña **Testers** añade una lista de correos y copia el **enlace para
   participar**: quien lo abre acepta e instala desde Play. Si el teléfono ya tiene el APK de
   GitHub, Play lo actualiza sin desinstalar (misma clave).
2. **Pruebas › Pruebas cerradas**: crea el canal, añade los testers (lista de correos o un Grupo
   de Google) y envía a revisión. No vuelvas a subir el AAB: en la versión pulsa **Añadir desde
   la biblioteca** y elige el ya subido, o **promociona** la versión de las pruebas internas.
3. Cuando la revisión ha pasado, manda a los testers el **enlace de inscripción** del canal: cada
   uno acepta e instala la app desde Play. Los 14 días empiezan el día en que hay al menos 12
   inscritos.
4. Tras 14 días seguidos, **Panel › Solicitar acceso a producción**: preguntas sobre la prueba
   (cómo encontraste a los testers, qué han señalado), sobre la app y sobre lo que has cambiado.
   Revisión normalmente en 7 días.
5. **Producción**: promociona la versión de la prueba, elige los países y envía. Primera
   revisión: de unos días a un par de semanas.

Mensajes que pueden aparecer:
- **«El código de versión N ya se ha usado»**: cada `versionCode` se sube una sola vez por app,
  en cualquier canal. Para usarlo en otro canal: *Añadir desde la biblioteca* o promoción.
- **«Este app bundle contiene código nativo y no has subido símbolos de depuración»**: solo un
  aviso (el código nativo es de las bibliotecas). Se publica igual; los informes de fallos dentro
  de las bibliotecas son menos legibles.

Actualizaciones: en cada versión sube el nuevo `.aab` una vez (el `versionCode` ya es +10) y
promociónalo de un canal a otro. Texto «Novedades»: `changelogs/<versionCode>.txt`, en todos los
idiomas.

## 6. Publicar por la API (ficha y AAB automáticamente)

El workflow **play** (Actions › play › Run workflow) actualiza solo la ficha en los 5 idiomas
(textos y capturas de `listing/`, icono y gráfico de funciones de `fastlane/`) y, si se indica una
versión, sube el AAB de esa versión al canal elegido con las notas «Novedades». Usa la API oficial
de Google Play mediante *fastlane supply*.

Configuración, una vez (mejor desde un ordenador):
1. [Google Cloud Console](https://console.cloud.google.com/projectcreate): crea un proyecto (p. ej.
   «semplicephone-play») con la misma cuenta de Google que Play Console.
2. Activa la [Google Play Android Developer API](https://console.cloud.google.com/apis/library/androidpublisher.googleapis.com)
   en el proyecto.
3. [Cuentas de servicio](https://console.cloud.google.com/iam-admin/serviceaccounts) › **Crear
   cuenta de servicio**: nombre «github-play», sin rol. Apunta su dirección
   (`github-play@….iam.gserviceaccount.com`).
4. Abre la cuenta de servicio › **Claves** › **Agregar clave** › **Crear clave nueva** › JSON: se
   descarga un archivo `.json`. Es una credencial: no la envíes por correo ni por chat.
5. Play Console › **Usuarios y permisos** › **Invitar a nuevos usuarios**: la dirección del paso 3;
   en **Permisos de la aplicación** añade SemplicePhone con «Publicar en canales de prueba»,
   «Gestionar la presencia en Play Store», «Editar y eliminar aplicaciones en borrador» y «Publicar
   en producción…». **Invitar a usuario**. Sin el permiso sobre los borradores, mientras la app no
   está en producción, guardar la ficha falla con «The caller does not have permission».
6. GitHub › repositorio › **Settings** › **Secrets and variables** › **Actions** › **New repository
   secret**: nombre `PLAY_SERVICE_ACCOUNT_JSON`, valor = todo el contenido del archivo `.json`.
   Después borra el archivo del ordenador (o guárdalo en un lugar protegido).

Uso: **Actions › play › Run workflow**:
- *listing* activado → actualiza la ficha;
- *version* (p. ej. `0.20.1`) → sube el AAB; *track* `internal` (pruebas internas), `alpha`
  (pruebas cerradas) o `production`; *status* `draft` para dejarla como borrador.

Los permisos de la cuenta de servicio pueden tardar hasta un día en activarse: si la primera
ejecución responde «The caller does not have permission», vuelve a intentarlo más tarde.

Fuera de la API: el contenido de la aplicación (seguridad de los datos, declaraciones, vídeos) y la
solicitud de acceso a producción siguen en la Console.

## Requisitos que cambian

- **API de destino**: desde agosto de 2026 las apps nuevas y las actualizaciones deben tener
  `targetSdk` 36 (configurado).
- **Política de permisos**: si una revisión rechaza un permiso, la Console indica cuál. Hay que
  quitarlo en `app/src/play/AndroidManifest.xml`; el workflow de publicación comprueba que no
  vuelva.
