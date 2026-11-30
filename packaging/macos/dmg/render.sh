#!/usr/bin/env bash
# Renders the DMG's look from its HTML (headless Chrome, macOS tools only) into this folder:
#   background.tiff  the window background, 660×400 with its 2x inside (tiffutil -cathidpicheck)
#   volume.icns      the installer disk's icon (not the app's)
# Run after changing background.html or volume-icon.html; the outputs are committed, so builds don't need Chrome.
set -euo pipefail
cd "$(dirname "$0")"
CHROME="${CHROME:-/Applications/Google Chrome.app/Contents/MacOS/Google Chrome}"
tmp=$(mktemp -d); trap 'rm -rf "$tmp"' EXIT
shot() { # shot <html> <w> <h> <scale> <out.png>
  "$CHROME" --headless=new --disable-gpu --hide-scrollbars --default-background-color=00000000 \
    --user-data-dir="$tmp/profile" --window-size="$2,$3" --force-device-scale-factor="$4" \
    --screenshot="$5" "file://$PWD/$1" >/dev/null 2>&1
}
shot background.html 660 400 1 "$tmp/bg.png"
shot background.html 660 400 2 "$tmp/bg@2x.png"
tiffutil -cathidpicheck "$tmp/bg.png" "$tmp/bg@2x.png" -out background.tiff >/dev/null
shot volume-icon.html 1024 1024 1 "$tmp/vol.png"
set_dir="$tmp/volume.iconset"; mkdir "$set_dir"
for s in 16 32 128 256 512; do
  sips -z $s $s "$tmp/vol.png" --out "$set_dir/icon_${s}x${s}.png" >/dev/null
  sips -z $((s * 2)) $((s * 2)) "$tmp/vol.png" --out "$set_dir/icon_${s}x${s}@2x.png" >/dev/null
done
iconutil -c icns "$set_dir" -o volume.icns
cp "$tmp/bg@2x.png" preview-background@2x.png
cp "$tmp/vol.png" preview-volume.png
ls -la background.tiff volume.icns
