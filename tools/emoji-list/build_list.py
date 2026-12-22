# Builds app/src/main/assets/emoji.txt, the emoji offered as reactions and the words that find them:
#   npm pack emojibase-data@18.0.0 && tar xf emojibase-data-18.0.0.tgz
#   python3 tools/emoji-list/build_list.py package app/src/main/assets/emoji.txt
# emojibase-data is MIT (Miles Johnson); its names come from Unicode's CLDR.
# Format: "# <group>" opens a group, then "<emoji> <tab> <French name> <tab> <other words>", French
# and English, without accents or capitals. Skin tones are left out: the phone's keyboard still types them.
import json, re, sys, unicodedata

GROUPS = {0: 'smileys', 1: 'people', 3: 'nature', 4: 'food', 5: 'travel', 6: 'activities', 7: 'objects',
          8: 'symbols', 9: 'flags'}

def plain(text):
    text = text.lower().replace('œ', 'oe').replace('æ', 'ae')
    text = ''.join(c for c in unicodedata.normalize('NFD', text) if not unicodedata.combining(c))
    return re.findall(r'[a-z0-9]+', text)

package, out = sys.argv[1:]
french, translated = (json.load(open(f'{package}/{lang}/data.json')) for lang in ('fr', 'en'))
names = {e['hexcode']: e for e in translated}
lines = ['! Names: emojibase-data 18.0.0, MIT, (c) 2017 Miles Johnson, from Unicode CLDR']
for group, name in GROUPS.items():
    lines.append(f'# {name}')
    for e in sorted((e for e in french if e.get('group') == group), key=lambda e: e['order']):
        name, english = plain(e['label']), names[e['hexcode']]
        others = plain(' '.join([*e.get('tags', []), english['label'], *english.get('tags', [])]))
        others = [w for w in dict.fromkeys(others) if w not in name and len(w) > 1]
        lines.append('\t'.join([e['emoji'], ' '.join(name), ' '.join(others)]))
open(out, 'w').write('\n'.join(lines) + '\n')
