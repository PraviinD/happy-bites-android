"""Check activity view bindings without a device or a Firebase project."""
from pathlib import Path
import re
import xml.etree.ElementTree as ET
root=Path(__file__).resolve().parents[1]/'app/src/main'
layouts={}
for path in (root/'res/layout').glob('*.xml'):
    ids=[view.attrib['{http://schemas.android.com/apk/res/android}id'].split('/')[-1] for view in ET.parse(path).iter() if '{http://schemas.android.com/apk/res/android}id' in view.attrib]
    assert len(ids)==len(set(ids)),path
    layouts[path.stem]=set(ids)
for source in (root/'java/com/example/project/Activity').glob('*.java'):
    code=source.read_text()
    layout=re.search(r'setContentView\(R.layout.(\w+)\)',code)
    if layout:
        ids=set(re.findall(r'findViewById\(R.id.(\w+)\)',code))
        if 'Session.navigation(this)' in code:
            ids.update(('card_btn','ordersBtn','homeBtn','profileBtn','settingsBtn'))
        missing=ids-layouts[layout[1]]
        assert not missing,(source,missing)
print(f'{len(layouts)} XML layouts checked')
