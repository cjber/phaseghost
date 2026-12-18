#!/usr/bin/env bash
# Rebuild docs/screenshots from a fresh flat world with the mod loaded.
# Needs Java 25 or newer and Xvfb. Removes the local run world phaseghost-demo first.
set -euo pipefail
cd "$(dirname "$0")/.."
rm -rf run/saves/phaseghost-demo
export PHASEGHOST_SCREENSHOT=1
export LIBGL_ALWAYS_SOFTWARE=1
export ALSOFT_DRIVERS=null
xvfb-run -a -n "$((400 + RANDOM % 400))" -s "-screen 0 1280x720x24" ./gradlew --no-daemon runClient --console=plain
mkdir -p docs/screenshots
for shot in ghost-phases-blocks ghost-playful-lever ghost-grumpy-lights ghost-shy-hides \
  ghost-curious-follows ghost-advancement; do
  mv "run/screenshots/${shot}.png" "docs/screenshots/${shot}.png"
done
