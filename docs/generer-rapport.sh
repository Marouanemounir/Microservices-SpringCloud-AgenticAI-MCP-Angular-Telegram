#!/bin/sh
# Compile le rapport LaTeX vers docs/Rapport_EBank.pdf
cd "$(dirname "$0")/rapport" || exit 1
mkdir -p build && tectonic --outdir build Rapport_EBank.tex && cp build/Rapport_EBank.pdf ../Rapport_EBank.pdf && ls -lh ../Rapport_EBank.pdf
