# Portal para la familia

[Italiano](README.md) · [English](README.en.md) · [Deutsch](README.de.md) · [Français](README.fr.md) · **Español**

El portal es la página web desde la que la familia configura los teléfonos con SemplicePhone:
recuadros, SOS, recordatorios, mensajes, avisos. Lo instalas tú, en tu propio espacio web: el
desarrollador no lo ve ni recibe sus datos.

<p align="center"><img src="../../docs/images/portal-es.png" width="720" alt="Editor del portal"></p>

## Instalación

`index.php` es un solo archivo (PHP 8.1+, extensión `sodium`). Descárgalo de la última versión
([index.php](https://github.com/francescosorzini-dev/SemplicePhone/releases/latest/download/index.php)),
que ya lleva el número de versión correcto. Cópialo en una carpeta de tu sitio, por ejemplo
`https://example.com/semplicephone/`. En el primer acceso crea `data/`, protegida con `.htaccess`, y
genera dentro:
- el par de claves Ed25519 (`signing.key`, permisos 0600);
- la contraseña del portal, elegida por ti.

Para actualizar el portal basta con sustituir `index.php` por el de la nueva versión: la carpeta
`data/` se queda como está.

## Idiomas

El portal está en español, italiano, inglés, alemán y francés. Sigue el idioma del navegador y se cambia
con los enlaces al final de la página. Los avisos de Telegram/correo llegan en el idioma del teléfono, o
en el elegido para ese teléfono (pestaña **Ajustes** › «Idioma de los avisos»).

El `index.php` de la versión ya contiene todos los textos. En el repositorio los textos están en
`lang/*.json`, que `embed-langs.php` incorpora al publicar. Para probar el portal desde el código fuente,
copia también la carpeta `lang/` junto a `index.php`. Para traducir, mira
[TRANSLATING.md](../../TRANSLATING.md).

## Conectar un teléfono

### Con el código QR (desde la 0.20)

En la página **Teléfonos** del portal hay un código QR. Escanéalo con la cámara del teléfono que quieres
conectar (o con Google Lens), abre el enlace y pulsa **«Conectar a SemplicePhone»**. La app se abre con
la dirección y la clave ya puestas, pide el PIN de los ajustes y muestra el nombre del sitio: solo se
conecta después de **«Conectar»**.

<p align="center">
  <img src="../../docs/images/portal-qr-es.png" width="430" alt="Código QR de conexión">
  <img src="../../docs/images/portal-pair-es.png" width="180" alt="Página abierta desde el código QR">
  <img src="../../fastlane/metadata/android/es-ES/images/phoneScreenshots/8_pair.png" width="180" alt="Confirmación en el teléfono">
</p>

La página del enlace (`?pair`) es pública, pero solo contiene datos no secretos (dirección y clave
pública): sin el PIN el teléfono no se conecta. Hace falta una dirección `https://`: con `http://` el portal
muestra un aviso en lugar del código QR, porque el teléfono solo se sincroniza por https. Si la cámara no lee códigos QR, se usa una app lectora de
QR o la conexión a mano.

### A mano

1. En el teléfono: ajustes (5 toques rápidos en el reloj o en un espacio vacío del inicio, y luego el
   PIN) › **Gestión remota**. Ahí está el **ID del teléfono**.
2. También en el teléfono, introduce la dirección `https://…/semplicephone/?device={device}` y la
   **clave pública** que muestra el portal. Luego activa y pulsa **«Actualizar ahora»**.

### Después de conectar

El teléfono aparece en el portal. Ábrelo y configúralo todo sin tocar código:
- **Configurar**:
  - **Pantalla**: vista previa de la cuadrícula; toca un recuadro para modificarlo o un «+» para añadir
    uno.
  - **SOS**: números, segundos que hay que mantener pulsado, cuenta atrás, texto del SMS, ficha para emergencias.
  - **Recordatorios**: hora, días, título y detalle, repeticiones, existencias de pastillas. Divididos en Todos los días, Recurrentes, Hoy,
    Mañana, Pasado mañana, Próximamente y Pasados; un toque en una línea la abre. Formato de hora y fecha a elegir (24/12 horas).
  - **Teléfono**: llamadas, ayudas para el uso, seguridad y estafas (también qué apps de control remoto
    permitir y cuáles otras vigilar por nombre), comodidad (buenos días hablados con «Tiempo de»: el
    recuadro de Tiempo del que sale el tiempo).
  - **Avanzado**: la misma configuración en JSON, para quien prefiera escribirla a mano.
- **Comunicar**: mensajes y videomensajes, «Hacer sonar el teléfono», «¿Dónde está?», respuestas de
  voz.
- **Qué pasa**: últimos 7 días, avisos llegados del teléfono, resultados de los recordatorios.
- **Ajustes**: versiones anteriores, apps instaladas, calendario familiar, idioma de los avisos,
  teléfono reinstalado, copia a otro teléfono o eliminación.

Mientras el primer teléfono no está listo, arriba de la página aparece un recorrido en 5 pasos
(conectado, publicado, aplicado, permisos, avisos) con lo que hay que hacer en cada uno. El portal
señala también los permisos que faltan en el teléfono, incluido el ahorro de batería que puede
retrasar recordatorios y avisos. **Hoja para imprimir** prepara una página para quien ayuda a la
persona: cómo se usa, números para llamar, ficha para emergencias y un espacio para escribir el PIN
a mano.

El portal indica lo que falta antes de poder pulsar **«Publicar en el teléfono»**. Opcional: poner un
PIN nuevo.

El teléfono comprueba cada 15 minutos, si tiene red. Cuando no hay novedades el servidor responde `304`
y la petición pesa pocos bytes. Para aplicar al momento están «Actualizar ahora» en el teléfono y, si se
ha activado en la pestaña **Teléfono** (solo edición Avanzada de la app), el SMS «#ACTUALIZAR» enviado
desde uno de los números SOS.

## Avisos inmediatos

Desde la página **Avisos** del portal puedes recibir un mensaje por Telegram (recomendado) o por correo,
por ejemplo cuando:
- se pulsa SOS (con la ubicación) o el teléfono detecta una posible caída;
- un recordatorio no se confirma o una medicina se está acabando;
- la batería baja del umbral;
- un teléfono no da señales desde hace N horas, y después cuando vuelve a estar disponible;
- se bloquea una llamada, llega un mensaje sospechoso o se instala una app de control remoto;
- se quita o se cambia la SIM, el teléfono lleva horas sin usarse, se sale de la zona segura;
- la persona pide que la llamen («¿Me llamas?») o responde con la voz a un mensaje;
- al teléfono le falta un permiso necesario (p. ej. el SOS solo abriría el teclado), y cuando vuelve a estar;
- la app se cerró por un error (desde la 0.21: se reinicia sola, el aviso dice dónde ocurrió).

Está el botón «Enviar un mensaje de prueba». La comprobación de los teléfonos silenciosos arranca sola
con cada petición, como mucho cada 10 minutos. Si el alojamiento lo permite, conviene añadir un cron:

```
*/10 * * * * php /ruta/semplicephone/index.php cron
```

## Otros

- **Apps reales**: el teléfono envía la lista de apps instaladas, así que el menú «Qué app» muestra
  esas.
- **Versiones anteriores**: las 30 últimas publicaciones de cada teléfono se pueden volver a cargar en el
  editor y publicar de nuevo.
- **Copia**: la configuración de un teléfono se puede copiar a otro.
- **Teléfonos apagados a propósito**: para cada uno se puede desactivar el aviso «no disponible». Un
  teléfono también se puede quitar del portal.

## Seguridad

- El teléfono solo aplica sobres firmados con la clave del servidor y con un `seq` más alto que el
  último aplicado. Un sobre viejo reenviado (replay) se ignora. Si el teléfono se conecta a un portal
  distinto, el contador vuelve a empezar desde cero.
- Cada teléfono se presenta con un secreto aleatorio, registrado en el primer contacto (TOFU). Sin ese
  secreto no se puede descargar la configuración, que contiene números de teléfono, ni enviar informes.
- Si un teléfono se reinstala o se sustituye, abre «¿Se ha reinstalado o sustituido el teléfono?» en su
  pestaña **Ajustes**: se acepta el próximo teléfono que se conecte con ese código.
- Teléfono nuevo o restablecido con un código nuevo: ábrelo en el panel, en «¿Teléfono nuevo o
  restablecido?» elige al que sustituye y pulsa **Sustituir**. Configuración (con el PIN), nombre, ajustes,
  historial, avisos y respuestas de voz pasan al nuevo; el antiguo desaparece de la lista.
- Si pierdes `data/signing.key` hay que volver a introducir la nueva clave pública en cada teléfono.
  Guarda una copia segura.
- Tras 5 intentos de acceso fallidos (contraseña o código) desde la misma dirección, el portal espera 15
  minutos antes de aceptar otros. El recuento usa la dirección IP que ve PHP: si el portal está detrás de
  un proxy o una CDN (por ejemplo Cloudflare), todos llegan con la misma dirección y alguien podría
  bloquear el acceso a todos durante 15 minutos. En ese caso es mejor un alojamiento directo.

### Verificación en dos pasos (opcional)

<p align="center"><img src="../../docs/images/portal-access-es.png" width="520" alt="Activación de la verificación en dos pasos"></p>

En la página **Acceso**: además de la contraseña, el portal pide un código TOTP de 6 cifras de una app de
autenticación (Aegis, 2FAS, Google o Microsoft Authenticator…).
1. Pulsa «Activar la verificación en dos pasos» (hace falta una dirección `https://`).
2. Escanea el código QR con la app, o escribe la clave a mano.
3. Escribe el código que muestra la app y pulsa «Confirmar y activar».
4. Guarda los **8 códigos de recuperación** que aparecen: cada uno vale una sola vez y sustituye al
   código de la app. No se volverán a mostrar; se pueden crear otros nuevos desde la misma página.

El reloj del servidor debe estar en hora (margen: 30 segundos). ¿Has perdido el teléfono y los códigos de
recuperación? Abre `data/admin.json` en el servidor y quita la entrada `"totp"`: queda solo la
contraseña.

## Informes

En cada comprobación el teléfono envía: nivel de batería, versión aplicada, resultado de la última
actualización y resultados de los recordatorios (tomada / aplazado / no confirmado). El portal los
muestra en la página del teléfono.
