#!/bin/sh
# Usage : sh docs/generer-rapport.sh "Nom 1, Nom 2"
cd "$(dirname "$0")"
[ -f captures/3-depot-telegram.png ] && T='<figure><img src="captures/3-depot-telegram.png"><figcaption>Dépôt depuis Telegram</figcaption></figure>'
sed -e "s|<!--MEMBRES-->\.*|${1:-................................................}|" -e "s|<!--TELEGRAM-->|$T|" rapport.html > .rapport.html
"/Applications/Google Chrome.app/Contents/MacOS/Google Chrome" --headless=new --no-pdf-header-footer --print-to-pdf="$PWD/Rapport_EBank.pdf" "file://$PWD/.rapport.html" 2>/dev/null
rm .rapport.html
ls -lh Rapport_EBank.pdf
