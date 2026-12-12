# Política de privacidad – SemplicePhone

[Italiano](PRIVACY.md) · [English](PRIVACY.en.md) · [Deutsch](PRIVACY.de.md) · [Français](PRIVACY.fr.md) · **Español**

*Última actualización: 12 de diciembre de 2026 (0.27.0). El texto de referencia es la [versión italiana](PRIVACY.md).*

SemplicePhone es un launcher (pantalla de inicio) para Android, software libre distribuido gratis por
Francesco Sorzini. No tiene publicidad, estadísticas ni cuentas, y no envía datos al desarrollador.

## Datos usados en el teléfono

| Dato | Para qué sirve | ¿Sale del teléfono? |
|---|---|---|
| Contactos (nombre, número, foto) | recuadros de llamada, SMS y videollamada | no |
| Ubicación | solo al pulsar SOS, para indicarla a los números de emergencia | solo a los números SOS (SMS o app Mensajes) y, si está activa, al portal del familiar |
| Lista de apps instaladas | elegir la app que se pone en un recuadro; reconocer las apps de control remoto (aviso contra estafas) | solo si la gestión remota está activa, hacia el portal del familiar |
| Recordatorios y resultados (tomada, aplazado, no confirmado) | alarmas de las medicinas | solo si la gestión remota está activa |
| Nivel de batería, versión de la app | aviso de batería baja | solo si la gestión remota está activa |
| Números de las llamadas bloqueadas | bloqueo de números desconocidos (si está activado) | solo si la gestión remota está activa, hacia el portal del familiar |
| Fotos elegidas para recuadros o recordatorios | fotos de familia, foto de la medicina | no (las fotos subidas desde el portal las descarga el teléfono) |
| Llamadas recibidas y hechas (número, tipo, hora), anotadas por el filtro de llamadas; en la edición Avanzada el registro del sistema | recuadro «Llamadas perdidas» | no: se quedan en el teléfono (últimos 3 días) |
| Mensajes sin leer (remitente, app, texto, de las notificaciones) | recuadro «Mensajes sin leer» y puntos (todas las ediciones) | no: se quedan en la memoria del teléfono, no se guardan ni se envían al portal |
| Copias de seguridad de la configuración | volver a una versión anterior, pasar a un teléfono nuevo | no; el archivo exportado va donde lo guarda quien lo exporta |
| Carpetas del teléfono vinculadas al álbum | mostrar fotos y vídeos en un recuadro | no: el teléfono solo las lee en local, con permiso para cada carpeta |
| Videomensajes de la familia | mostrarlos a pantalla completa | los sube el familiar a su portal; el teléfono los descarga y los borra cuando se han visto y cerrado |
| Ficha para emergencias (medicinas, alergias, notas) | mostrarla después del SOS | sí, si se ha rellenado en el portal; se queda en el teléfono y en el portal |
| Respuestas de voz a los mensajes | que las escuche la familia | sí, al portal de la familia (las 30 últimas) |
| Remitente de un mensaje sospechoso (no el texto) | avisar a la familia | sí, si el aviso está activo |
| Ubicación para la zona segura (edición Avanzada) | aviso de salida/regreso | solo al salir y al regresar, al portal |
| Errores que cierran la app (tipo de error, punto del código, versión) | avisar a la familia de que la app se cerró sola | solo si la gestión remota está activa, al portal del familiar |
| Si el ahorro de batería se aplica o no a la app | avisar de que recordatorios y avisos pueden llegar tarde | solo si la gestión remota está activa |
| Movimiento (acelerómetro) para las caídas | reconocer una caída | no: se analiza en el teléfono, solo el aviso va al portal |
| Imagen de la cámara | recuadro «Lupa» (ampliar y congelar la imagen) | no: no se guarda |
| Ubicación para «¿Dónde estoy?» | decir en voz alta dónde se está | para encontrar la dirección el teléfono usa el servicio de Android y, si no responde, OpenStreetMap (nominatim.openstreetmap.org); solo las coordenadas |
| Direcciones de las fuentes de noticias elegidas | recuadro «Noticias» | sí, el teléfono descarga las noticias de esas direcciones |
| Voz para buscar apps | encontrar una app diciendo su nombre | la reconoce el servicio de voz del teléfono (normalmente Google), fuera de SemplicePhone; la app solo recibe el texto |
| Coordenadas del lugar del tiempo | recuadro del tiempo | sí, al servicio Open-Meteo (open-meteo.com) para obtener la previsión; ningún dato personal |
| Emisoras de radio elegidas | recuadro «Radio» | sí, el teléfono se conecta a la dirección de la emisora para escucharla |

## Gestión remota (opcional, desactivada al instalar)

Si un familiar la activa, el teléfono se conecta a una dirección elegida por él: un portal que instala y
gestiona en su propio espacio web. El desarrollador de SemplicePhone no lo gestiona ni recibe sus datos.

El teléfono envía al portal:
- un identificador aleatorio del teléfono;
- los datos de la tabla marcados «gestión remota»;
- la configuración del teléfono (recuadros, recordatorios, SOS) y las fotos elegidas en el teléfono,
  para que el familiar vea también los cambios hechos en el teléfono;
- qué accesos faltan a las funciones activas (p. ej. «Mostrar sobre otras apps»), para avisar al
  familiar;
- los avisos de SOS (con la ubicación), de recordatorios no confirmados y de llamadas bloqueadas;
- la ubicación a petición del familiar («¿Dónde está?»), solo si se ha permitido en el teléfono;
- la confirmación de lectura de los mensajes de la familia y el resultado de «Hacer sonar».

Desde el portal el teléfono recibe, firmados, los mensajes escritos por el familiar: se quedan en el
teléfono hasta que se leen.

Si el familiar introduce en el portal la dirección de un calendario (iCal), es el portal quien lo lee y
convierte las citas de los 14 días siguientes en recordatorios; el teléfono solo recibe los
recordatorios.

El teléfono también se puede conectar al portal escaneando un código QR: la página que se abre solo
contiene la dirección del portal y su clave pública (datos no secretos), y el teléfono pide de todos
modos el PIN y una confirmación. Para bloquear los intentos repetidos, el portal guarda durante 15
minutos una huella (hash) de la dirección IP de quien se equivoca de contraseña o de código de acceso.

La conexión usa HTTPS. Las configuraciones recibidas deben estar firmadas con la clave del portal. Para
dejar de enviar basta con apagar «Gestión remota» o desinstalar la app; los datos ya enviados se borran
del portal.

## Permisos

- Teléfono: para llamar.
- Envío de SMS (no en la edición de Google Play, hasta que Google apruebe la excepción para
  emergencias): para el SMS del SOS con la ubicación, el aviso de batería baja y «¿Me llamas?».
- Recepción de SMS (solo edición Avanzada): para el comando «#ACTUALIZAR» desde los números SOS.
- Contactos: para los recuadros y para reconocer los contactos en el filtro de llamadas.
- Filtro de llamadas (rol elegido por el usuario): para bloquear números desconocidos y para la lista de llamadas perdidas.
- Registro de llamadas (solo edición Avanzada): para la lista de llamadas perdidas, también de antes de la instalación.
- Mostrar sobre otras apps: para el botón «Inicio», si está activado.
- Servicio de reproducción en primer plano: para la radio, que sigue sonando con la pantalla apagada.
- Conexiones sin cifrar (HTTP): solo para las emisoras de radio que emiten sin HTTPS; la gestión remota
  usa siempre HTTPS.
- Responder llamadas y estado del teléfono: para la respuesta automática a los números SOS, si está
  activada (para contestar y mostrar luego la pantalla de la llamada), y para el SOS en cascada (saber
  si la llamada terminó enseguida, para llamar al número siguiente).
- Ubicación: para el SOS, «¿Dónde estoy?» y la zona segura.
- Cámara: para el recuadro «Lupa».
- Micrófono: para las respuestas de voz a los mensajes de la familia.
- Sensores de movimiento de alta frecuencia y servicio de «salud» en primer plano: para la detección
  de caídas, si está activada.
- Modificar ajustes del sistema: para el texto grande, el tiempo de pantalla y el brillo, si están
  activados.
- Ubicación en segundo plano (solo edición Avanzada): para la zona segura, si está activada.
- Instalar apps (solo edición Avanzada): para instalar las actualizaciones de SemplicePhone.
- Notificaciones y alarmas: para los recordatorios.
- «No molestar»: para quitar el modo silencio.
- Administrador del dispositivo: solo si un familiar lo activa, para bloquear los cambios accidentales.

Todas las ediciones leen las notificaciones (puntos y «Mensajes sin leer»), siempre y solo en el teléfono.
El envío automático del SMS del SOS está en las ediciones fuera de Google Play; en Google Play solo si
Google aprueba la excepción para emergencias.

## Menores

La app no está dirigida a menores.

## Contacto

Preguntas: abre una incidencia en
<https://github.com/francescosorzini-dev/SemplicePhone/issues>.
