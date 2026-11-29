"""Configurazione dimostrativa per gli screenshot, con etichette nella lingua richiesta."""
import json, sys

L = {
    'it': dict(phone='Telefono', sms='Messaggi', camera='Fotocamera', photos='Foto', sos_msg='Ho bisogno di aiuto.', missed='Chiamate perse',
               rem='Pastiglia della pressione', rem_detail='1 compressa dopo colazione',
               tools=['Torcia', 'Lente', 'Dove sono?', 'Mi chiami?', 'Musica', 'Notizie']),
    'en': dict(phone='Phone', sms='Messages', camera='Camera', photos='Photos', sos_msg='I need help.', missed='Missed calls',
               rem='Blood pressure pill', rem_detail='1 tablet after breakfast',
               tools=['Torch', 'Magnifier', 'Where am I?', 'Call me?', 'Music', 'News']),
    'de': dict(phone='Telefon', sms='Nachrichten', camera='Kamera', photos='Fotos', sos_msg='Ich brauche Hilfe.', missed='Verpasste Anrufe',
               rem='Blutdrucktablette', rem_detail='1 Tablette nach dem Frühstück',
               tools=['Taschenlampe', 'Lupe', 'Wo bin ich?', 'Ruf mich an?', 'Musik', 'Nachrichten']),
    'fr': dict(phone='Téléphone', sms='Messages', camera='Appareil photo', photos='Photos', sos_msg="J'ai besoin d'aide.", missed='Appels manqués',
               rem='Comprimé pour la tension', rem_detail='1 comprimé après le petit-déjeuner',
               tools=['Lampe', 'Loupe', 'Où suis-je ?', 'Tu m\'appelles ?', 'Musique', 'Actualités']),
    'es': dict(phone='Teléfono', sms='Mensajes', camera='Cámara', photos='Fotos', sos_msg='Necesito ayuda.', missed='Llamadas perdidas',
               rem='Pastilla de la tensión', rem_detail='1 comprimido después del desayuno',
               tools=['Linterna', 'Lupa', '¿Dónde estoy?', '¿Me llamas?', 'Música', 'Noticias']),
}[sys.argv[1]]

sym = lambda r: {'kind': 'symbol', 'ref': r}
cfg = {
    'version': 1,
    'pages': [{'cols': 2, 'rows': 5, 'tiles': [
        {'id': 'clock', 'col': 0, 'row': 0, 'w': 2, 'h': 1, 'type': 'clock', 'color': '#FFFFFF'},
        {'id': 'maria', 'col': 0, 'row': 1, 'type': 'call', 'target': '+393331234567', 'label': 'Maria', 'icon': sym('person'), 'color': '#0B6E4F'},
        {'id': 'luca', 'col': 1, 'row': 1, 'type': 'call', 'target': '+393477654321', 'label': 'Luca', 'icon': sym('person'), 'color': '#00695C'},
        {'id': 'meteo', 'col': 0, 'row': 2, 'type': 'weather', 'target': '41.8919,12.5113', 'label': 'Roma', 'color': '#0277BD'},
        {'id': 'sms', 'col': 1, 'row': 2, 'type': 'app', 'target': '@sms', 'label': L['sms'], 'icon': sym('message'), 'color': '#1F4FA8'},
        {'id': 'missed', 'col': 0, 'row': 3, 'w': 2, 'h': 1, 'type': 'missed_calls', 'label': L['missed'], 'color': '#FFE7A8'},
        {'id': 'sos', 'col': 0, 'row': 4, 'w': 2, 'h': 1, 'type': 'sos', 'label': 'SOS', 'color': '#B71C1C'},
    ]}, {'cols': 2, 'rows': 3, 'tiles': [
        # Seconda pagina: gli strumenti (screenshot 7_tools)
        {'id': 'torch', 'col': 0, 'row': 0, 'type': 'torch', 'label': L['tools'][0], 'color': '#F9A825'},
        {'id': 'lens', 'col': 1, 'row': 0, 'type': 'magnifier', 'label': L['tools'][1], 'color': '#1F4FA8'},
        {'id': 'where', 'col': 0, 'row': 1, 'type': 'where', 'label': L['tools'][2], 'color': '#0B6E4F'},
        {'id': 'callme', 'col': 1, 'row': 1, 'type': 'call_me', 'target': '+393331234567', 'label': L['tools'][3], 'color': '#00695C'},
        {'id': 'music', 'col': 0, 'row': 2, 'type': 'music', 'label': L['tools'][4], 'color': '#6A1B9A'},
        {'id': 'news', 'col': 1, 'row': 2, 'type': 'news', 'target': 'https://www.ansa.it/sito/ansait_rss.xml', 'label': L['tools'][5], 'color': '#37474F'},
    ]}],
    'sos': {'numbers': ['+393331234567', '+393477654321'], 'holdSeconds': 2, 'countdownSeconds': 15, 'message': L['sos_msg']},
    'reminders': [{'id': 'r1', 'time': '08:00', 'days': [], 'title': L['rem'], 'detail': L['rem_detail'],
                   'snoozeMinutes': 10, 'repeatMinutes': 5, 'maxRepeats': 6, 'enabled': True, 'icon': 'pill'}],
    'phone': {'ringerLock': False, 'ringVolumePercent': 100, 'batteryAlertPercent': 15, 'badges': False, 'smsUpdateCommand': False, 'homeButton': True},
}
print(json.dumps(cfg, ensure_ascii=False))
