#!/bin/zsh
# Holloway Engine
# Copyright (C) 2026 Ilúvatar
#
# This program is free software: you can redistribute it and/or modify
# it under the terms of the GNU General Public License as published by
# the Free Software Foundation, either version 3 of the License, or
# (at your option) any later version.
#
# This program is distributed in the hope that it will be useful,
# but WITHOUT ANY WARRANTY; without even the implied warranty of
# MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
# GNU General Public License for more details.
#
# You should have received a copy of the GNU General Public License
# along with this program.  If not, see <https://www.gnu.org/licenses/>.

set -e; I="${1:+${1:A}}"; cd "${0:A:h}"; [ -f build/game_path ] || { echo "Run ./setup.sh first."; exit 1; }; G="$(cat build/game_path)"; J=$(/usr/libexec/java_home -v 25+); I="${I:-$G/logo.png}"
rm -rf build/input build/out build/icon.iconset; mkdir -p build/input build/icon.iconset
$J/bin/jar cf build/input/a-engine.jar -C build/classes . ; $J/bin/jar cf build/input/b-patch.jar -C build/patch . ; $J/bin/jar cf build/input/c-shim.jar -C build/engine/shim . ; cp build/game-classes.jar build/input/d-game.jar; cp build/lib/*.jar build/input/; [ -f build/rust/release/libholloway_engine.dylib ] && cp build/rust/release/libholloway_engine.dylib build/input/
cp -Rc "$G" build/input/game; rm -rf build/input/game/USGW-072.jar build/input/game/saves/*(N) build/input/game/holloway/*.bin(N) build/input/game/holloway/globe_places.txt; (cd build/input/game && find . -type f ! -name .DS_Store -exec stat -f '%N %z %m' {} + | LC_ALL=C sort | shasum | cut -c1-16) > build/input/version.txt
for z in 16 32 128 256 512; do sips -z $z $z "$I" --out build/icon.iconset/icon_${z}x${z}.png >/dev/null; sips -z $((z*2)) $((z*2)) "$I" --out build/icon.iconset/icon_${z}x${z}@2x.png >/dev/null; done; iconutil -c icns build/icon.iconset -o build/icon.icns
$J/bin/jpackage --type app-image --name "The Holloway" --app-version 1.0 --input build/input --main-jar a-engine.jar --main-class age.of.civilizations2.jakowski.lukasz.Boot --dest build/out --icon build/icon.icns --mac-package-identifier com.iluvatar.holloway --mac-app-category strategy-games \
  --java-options -XstartOnFirstThread --java-options --enable-native-access=ALL-UNNAMED --java-options --add-opens=java.base/java.lang=ALL-UNNAMED --java-options -Xmx1500m --java-options -XX:+UseSerialGC --java-options -XX:+UseCompactObjectHeaders --java-options -XX:MinHeapFreeRatio=10 --java-options -XX:MaxHeapFreeRatio=25 --java-options '-Dholloway.app=$APPDIR' --java-options '-Dholloway.lib=$APPDIR/libholloway_engine.dylib'
rm -rf build/input; codesign --verify --deep "build/out/The Holloway.app" 2>&1 | head -2; du -sh "build/out/The Holloway.app"
