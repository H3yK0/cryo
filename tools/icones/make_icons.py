#!/usr/bin/env python3
# SPDX-License-Identifier: AGPL-3.0-or-later
# Copyright (C) 2026 Hanry Franco
"""
RF-ICO-01 (1.8, LA10): gera os 12 ícones do Cryo (as 10 cores prontas, o de Natal e o de Réveillon).

Para cada um: o fundo do ícone adaptativo (res/drawable/ic_launcher_background_<cor>.xml), o ícone adaptativo
(res/mipmap-anydpi-v26/ic_launcher_<cor>.xml) e o selo usado dentro do app (res/drawable/ic_cryo_badge_<cor>.xml).
O Gelo é o ícone de sempre (ic_launcher.xml, ic_launcher_background.xml e ic_cryo_badge.xml): este script não mexe nele.

As cores saem da mesma conta do app (ui/theme/Seed.kt): o tom e a intensidade no OKLCH e a claridade na L* da CIE. O
degradê vai da claridade 31 (com 60% da intensidade) à 68, como o do Gelo (#0A4F66 → #29B6D6).

Uso: python3 tools/icones/make_icons.py   (na pasta do projeto; reescreve os arquivos gerados)
"""
import math, os

RES = os.path.join(os.path.dirname(__file__), '..', '..', 'app', 'src', 'main', 'res')

# As cores prontas (as mesmas de ThemeColor em ui/theme/Seed.kt).
PRESETS = [
    ('oceano', 258.0, 0.14), ('menta', 178.0, 0.11), ('floresta', 150.0, 0.10), ('lavanda', 295.0, 0.12),
    ('ameixa', 335.0, 0.12), ('rosa', 0.0, 0.15), ('coral', 40.0, 0.15), ('ambar', 72.0, 0.13), ('grafite', 250.0, 0.02),
]

# As cores quentes, perto do dourado do C: claridades do degradê mais baixas (o normal é 31 → 68, como o Gelo).
WARM = {'ambar': (24, 50), 'coral': (27, 56)}

# ---------- a conta das cores (igual à de Seed.kt) ----------
def lin(c):
    v = c / 255
    return v / 12.92 if v <= 0.04045 else ((v + 0.055) / 1.055) ** 2.4

def enc(x):
    x = min(max(x, 0.0), 1.0)
    v = 12.92 * x if x <= 0.0031308 else 1.055 * x ** (1 / 2.4) - 0.055
    return min(255, max(0, round(v * 255)))

def oklab_to_lin(L, a, b):
    l = (L + 0.3963377774 * a + 0.2158037573 * b) ** 3
    m = (L - 0.1055613458 * a - 0.0638541728 * b) ** 3
    s = (L - 0.0894841775 * a - 1.2914855480 * b) ** 3
    return (4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s,
            -1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s,
            -0.0041960863 * l - 0.7034186147 * m + 1.7076147010 * s)

def lstar_to_y(t):
    f = (t + 16) / 116
    return f ** 3 if f ** 3 > 216 / 24389 else (116 * f - 16) / (24389 / 27)

def in_gamut(rgb, e=1e-7):
    return all(-e <= v <= 1 + e for v in rgb)

def max_chroma(L, ca, sa):
    if not in_gamut(oklab_to_lin(L, 0, 0)):
        return 0.0
    lo, hi = 0.0, 0.4
    for _ in range(22):
        m = (lo + hi) / 2
        if in_gamut(oklab_to_lin(L, m * ca, m * sa)): lo = m
        else: hi = m
    return lo

def tone(h, c, t):
    if t <= 0: return '#FF000000'
    if t >= 100: return '#FFFFFFFF'
    yt = lstar_to_y(t)
    ca, sa = math.cos(math.radians(h)), math.sin(math.radians(h))
    lo, hi = 0.0, 1.0
    for _ in range(26):
        L = (lo + hi) / 2
        cc = min(c, max_chroma(L, ca, sa))
        r, g, b = oklab_to_lin(L, cc * ca, cc * sa)
        if 0.2126 * r + 0.7152 * g + 0.0722 * b < yt: lo = L
        else: hi = L
    L = (lo + hi) / 2
    cc = min(c, max_chroma(L, ca, sa))
    r, g, b = oklab_to_lin(L, cc * ca, cc * sa)
    return '#FF%02X%02X%02X' % (enc(r), enc(g), enc(b))

# ---------- as peças do desenho ----------
HEAD = ('<?xml version="1.0" encoding="utf-8"?>\n'
        '<!-- Gerado por tools/icones/make_icons.py (RF-ICO-01): não edite à mão. -->\n'
        '<vector xmlns:android="http://schemas.android.com/apk/res/android"\n'
        '    xmlns:aapt="http://schemas.android.com/aapt"\n')
C_PATH = 'M73.05,43 L54,32 L34.95,43 L34.95,65 L54,76 L73.05,65'
WAVE_BG = 'M0,70 C30,58 70,90 108,72 L108,108 L0,108 Z'
WAVE_BADGE = 'M18,65 C38,58 66,84 90,68 L90,74 Q90,90 74,90 L34,90 Q18,90 18,74 Z'
BADGE_SHAPE = 'M34,18 L74,18 Q90,18 90,34 L90,74 Q90,90 74,90 L34,90 Q18,90 18,74 L18,34 Q18,18 34,18 Z'

def gradient(start, end, x0=0, y0=0, x1=108, y1=108):
    return ('        <aapt:attr name="android:fillColor">\n'
            f'            <gradient android:type="linear" android:startX="{x0}" android:startY="{y0}" android:endX="{x1}" android:endY="{y1}">\n'
            f'                <item android:offset="0" android:color="{start}" />\n'
            f'                <item android:offset="1" android:color="{end}" />\n'
            '            </gradient>\n'
            '        </aapt:attr>\n')

def the_c(steps=(2.2, 1.6, 1.0)):
    """O C dourado com espessura (as camadas de baixo mais escuras) e o fio de luz, como no ícone G4."""
    out = ''
    for dy in steps:
        out += (f'    <group android:translateY="{dy}">\n'
                f'        <path android:pathData="{C_PATH}" android:strokeColor="#FFB9780A" android:strokeWidth="8"\n'
                '            android:strokeLineCap="round" android:strokeLineJoin="round" />\n'
                '    </group>\n')
    out += (f'    <path android:pathData="{C_PATH}" android:strokeWidth="8"\n'
            '        android:strokeLineCap="round" android:strokeLineJoin="round">\n'
            '        <aapt:attr name="android:strokeColor">\n'
            '            <gradient android:type="linear" android:startX="0" android:startY="32" android:endX="0" android:endY="76">\n'
            '                <item android:offset="0" android:color="#FFFFD866" />\n'
            '                <item android:offset="1" android:color="#FFF0A81E" />\n'
            '            </gradient>\n'
            '        </aapt:attr>\n'
            '    </path>\n'
            '    <path android:pathData="M69.6,40.4 L54,31.4 L38.4,40.4" android:strokeColor="#E6FFF1B8" android:strokeWidth="1.8"\n'
            '        android:strokeLineCap="round" android:strokeLineJoin="round" />\n')
    return out

def hat():
    """O gorro do Papai Noel no canto de cima do C (dentro da área segura do ícone adaptativo)."""
    return ('    <path android:pathData="M41.5,33.5 C43,23 53,17.5 64.5,22.5 C60.5,24.5 59.5,28 61.5,31.5 Z">\n'
            '        <aapt:attr name="android:fillColor">\n'
            '            <gradient android:type="linear" android:startX="44" android:startY="20" android:endX="58" android:endY="34">\n'
            '                <item android:offset="0" android:color="#FFE53A44" />\n'
            '                <item android:offset="1" android:color="#FFA61B29" />\n'
            '            </gradient>\n'
            '        </aapt:attr>\n'
            '    </path>\n'
            '    <path android:pathData="M39.6,36.4 C46,31.6 55.5,29.4 63.2,30.2 C64.3,30.3 64.6,33.8 63.5,34 C56,33.6 47,35.6 41.2,39.6 C40.2,40.3 38.6,37.2 39.6,36.4 Z"\n'
            '        android:fillColor="#FFF7F3EE" />\n'
            '    <path android:pathData="M65,19.4 m-3.6,0 a3.6,3.6 0 1,1 7.2,0 a3.6,3.6 0 1,1 -7.2,0" android:fillColor="#FFF7F3EE" />\n')

def snow(dx=0, dy=0):
    """Flocos de neve pequenos, só nos cantos (não brigam com o C)."""
    dots = [(28, 30, 1.6), (80, 33, 1.3), (25, 78, 1.2), (84, 80, 1.6), (33, 52, 1.0), (77, 54, 1.1), (60, 86, 1.0), (45, 85, 1.3)]
    return ''.join(f'    <path android:pathData="M{x + dx},{y + dy} m-{r},0 a{r},{r} 0 1,1 {2 * r},0 a{r},{r} 0 1,1 -{2 * r},0" android:fillColor="#CCFFFFFF" />\n'
                   for x, y, r in dots)

def burst(cx, cy, r, color, rays=8):
    """Um fogo de artifício: raios curtos em volta de um ponto."""
    out = ''
    for i in range(rays):
        a = 2 * math.pi * i / rays
        x0, y0 = cx + math.cos(a) * r * 0.45, cy + math.sin(a) * r * 0.45
        x1, y1 = cx + math.cos(a) * r, cy + math.sin(a) * r
        out += (f'    <path android:pathData="M{x0:.2f},{y0:.2f} L{x1:.2f},{y1:.2f}" android:strokeColor="{color}" android:strokeWidth="1.6"\n'
                '        android:strokeLineCap="round" />\n')
    return out

def fireworks():
    return (burst(31, 31, 7.5, '#FFFFD866') + burst(80, 29, 6.0, '#FFFFFFFF') + burst(82, 78, 5.0, '#FFFF9EC7', rays=7)
            + burst(27, 79, 5.5, '#FF9FE7FF', rays=7))

# ---------- os arquivos ----------
def background_xml(start, end, extra=''):
    return (HEAD + '    android:width="108dp" android:height="108dp"\n    android:viewportWidth="108" android:viewportHeight="108">\n'
            '    <path android:pathData="M0,0h108v108h-108z">\n' + gradient(start, end) + '    </path>\n'
            f'    <path android:fillColor="#14FFFFFF"\n        android:pathData="{WAVE_BG}" />\n' + extra + '</vector>\n')

def foreground_xml(extra):
    return (HEAD + '    android:width="108dp" android:height="108dp"\n    android:viewportWidth="108" android:viewportHeight="108">\n'
            + the_c() + extra + '</vector>\n')

def badge_xml(start, end, bg_extra='', fg_extra=''):
    inner = ('    <path android:pathData="' + BADGE_SHAPE + '">\n' + gradient(start, end) + '    </path>\n'
             f'    <path android:fillColor="#14FFFFFF" android:pathData="{WAVE_BADGE}" />\n' + bg_extra + the_c((2.2, 1.1)) + fg_extra)
    inner = ''.join('    ' + line + '\n' if line else '\n' for line in inner.rstrip('\n').split('\n'))
    return (HEAD + '    android:width="72dp" android:height="72dp"\n    android:viewportWidth="72" android:viewportHeight="72">\n'
            '    <group android:translateX="-18" android:translateY="-18">\n' + inner + '    </group>\n</vector>\n')

def adaptive_xml(key, foreground='ic_launcher_foreground'):
    return ('<?xml version="1.0" encoding="utf-8"?>\n'
            '<!-- Gerado por tools/icones/make_icons.py (RF-ICO-01): não edite à mão. -->\n'
            '<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">\n'
            f'    <background android:drawable="@drawable/ic_launcher_background_{key}" />\n'
            f'    <foreground android:drawable="@drawable/{foreground}" />\n'
            '    <monochrome android:drawable="@drawable/ic_launcher_monochrome" />\n'
            '</adaptive-icon>\n')

def write(rel, text):
    path = os.path.join(RES, rel)
    with open(path, 'w', encoding='utf-8') as f:
        f.write(text)

def main():
    icons = []
    for key, h, c in PRESETS:
        # Nas cores quentes o C dourado se mistura com o fundo: o degradê fica mais fundo para ele continuar à vista.
        t0, t1 = WARM.get(key, (31, 68))
        icons.append((key, tone(h, c * 0.6, t0), tone(h, c, t1), '', '', 'ic_launcher_foreground'))
    # Natal: o verde do pinheiro, a neve e o gorro. Réveillon: a noite com fogos.
    icons.append(('natal', tone(150, 0.08, 24), tone(146, 0.12, 46), snow(), hat(), 'ic_launcher_foreground_natal'))
    icons.append(('reveillon', tone(278, 0.07, 13), tone(268, 0.13, 36), fireworks(), '', 'ic_launcher_foreground'))
    for key, start, end, bg_extra, fg_extra, fg in icons:
        write(f'drawable/ic_launcher_background_{key}.xml', background_xml(start, end, bg_extra))
        write(f'mipmap-anydpi-v26/ic_launcher_{key}.xml', adaptive_xml(key, fg))
        write(f'drawable/ic_cryo_badge_{key}.xml', badge_xml(start, end, bg_extra, fg_extra))
        print(key, start, end)
    write('drawable/ic_launcher_foreground_natal.xml', foreground_xml(hat()))

if __name__ == '__main__':
    main()
