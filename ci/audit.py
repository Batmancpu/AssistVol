"""Audit the packaged manifest, including permissions added by libraries."""
import re
import subprocess
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

apk = sys.argv[1]
manifest = ET.fromstring(subprocess.check_output(['apkanalyzer', 'manifest', 'print', apk]))
a = '{http://schemas.android.com/apk/res/android}'
package = 'com.mangoloads.assistvol'
assert manifest.get('package') == package
app = manifest.find('application')
assert app.get(a+'allowBackup') == 'false'
assert app.get(a+'debuggable', 'false') == 'false'
allowed = {'android.permission.'+x for x in (
    'SYSTEM_ALERT_WINDOW', 'VIBRATE', 'FOREGROUND_SERVICE', 'FOREGROUND_SERVICE_SPECIAL_USE',
    'RECEIVE_BOOT_COMPLETED'
)} | {package+'.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION'}
actual = {e.get(a+'name') for e in manifest if e.tag.startswith('uses-permission')}
print('APK permissions', sorted(actual))
assert actual <= allowed, actual - allowed
assert 'android.permission.SYSTEM_ALERT_WINDOW' in actual
tiles = {package+'.features.quicktile.'+x for x in ('RestoreTileService','VolumePanelTileService')}
exported = tiles | {package+'.home.HomeActivity', package+'.features.assist.AssistEntryActivity',
                    'androidx.profileinstaller.ProfileInstallReceiver'}
seen = set()
for e in app:
    if e.get(a+'exported') != 'true':
        continue
    name = e.get(a+'name')
    assert name in exported, name
    if name in tiles:
        assert e.get(a+'permission') == 'android.permission.BIND_QUICK_SETTINGS_TILE'
        seen.add(name)
    if name == 'androidx.profileinstaller.ProfileInstallReceiver':
        assert e.get(a+'permission') == 'android.permission.DUMP'
assert seen == tiles
for p in Path('app/src/main/kotlin').rglob('*.kt'):
    assert not re.search(r'https?://(?!schemas.android.com/)|ACTION_VIEW|ACTION_SEND|java.net.|android.webkit.',p.read_text()), p
if len(sys.argv)>2:
    assert not re.search(r'firebase|crashlytics|appsflyer|sentry|play-services-ads|mixpanel|amplitude|okhttp|retrofit',Path(sys.argv[2]).read_text(), re.I)
