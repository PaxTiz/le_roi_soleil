#!/usr/bin/env python3
"""Vérifie la fidélité d'un port Python -> Kotlin : compare les chaînes de chemins SVG
et les couleurs hex entre le fichier Python source et le fichier Kotlin port.

Usage : python3 artEditor/outils/verifier_port.py art/visages.py artEditor/src/Visages.kt

Les interpolations sont normalisées ({...} en Python, $x et ${...} en Kotlin devient {}),
seul le squelette littéral est comparé ; les expressions interpolées se relisent à la main.
Les nombres formatés (f0/f1 en Kotlin, :.0f/:.1f en Python) sortent des chaînes et ne
gênent pas la comparaison.
"""
import re
import sys
from collections import Counter

PATH_RE = re.compile(r'^[Mm].*[A-Za-z]')  # commence par M/m et contient des commandes


def strings(src, kotlin):
    out = []
    for m in re.finditer(r'"((?:[^"\\]|\\.)*)"', src):
        s = m.group(1)
        if kotlin:
            s = re.sub(r'\$\{[^}]*\}', '{}', s)
            s = re.sub(r'\$[A-Za-z_][A-Za-z0-9_]*', '{}', s)
        else:
            s = re.sub(r'\{[^}]*\}', '{}', s)
        out.append(s)
    return out


def chemins(strings):
    return Counter(s for s in strings if PATH_RE.match(s.strip()))


def couleurs(strings):
    return Counter(s for s in strings if re.fullmatch(r'#[0-9a-fA-F]{3,8}', s.strip()))


def main():
    py_file, kt_file = sys.argv[1], sys.argv[2]
    py = open(py_file).read()
    kt = open(kt_file).read()
    # En Kotlin, les constantes de couleur sont des appels color("#...") : on les remet en chaîne.
    kt_norm = re.sub(r'color\("(#[0-9a-fA-F]{3,8})"\)', r'"\1"', kt)
    py_strings = strings(py, kotlin=False)
    # En Kotlin, les chaînes adjacentes concaténées par + sont fusionnées (le Python
    # les écrit souvent en un seul f-string).
    kt_joined = kt_norm
    while True:
        nouveau = re.sub(r'"((?:[^"\\]|\\.)*)"\s*\+\s*"((?:[^"\\]|\\.)*)"', r'"\1\2"', kt_joined)
        if nouveau == kt_joined:
            break
        kt_joined = nouveau
    kt_strings = strings(kt_joined, kotlin=True)
    ok = True
    for nom, extract in (("chemins", chemins), ("couleurs", couleurs)):
        a, b = extract(py_strings), extract(kt_strings)
        manquants = a - b
        en_trop = b - a
        if manquants or en_trop:
            ok = False
            print(f"--- {nom} : différences {py_file} -> {kt_file}")
            for s, n in sorted(manquants.items()):
                print(f"  manquant dans Kotlin ({n}x): {s[:120]}")
            for s, n in sorted(en_trop.items()):
                print(f"  en trop dans Kotlin ({n}x): {s[:120]}")
    if ok:
        print(f"OK : {py_file} et {kt_file} ont les mêmes chemins et couleurs")
    return 0 if ok else 1


if __name__ == "__main__":
    sys.exit(main())
