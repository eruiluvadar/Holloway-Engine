#!/bin/zsh
# The Holloway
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

set -e; cd "${0:A:h}"; [ -f build/game-classes.jar ] || { echo "Run ./setup.sh first."; exit 1; }; J=$(/usr/libexec/java_home -v 25+)/bin; L=$(ls build/lib/gdx-1.14.2.jar build/lib/gdx-freetype-1.14.2.jar | paste -sd: -)
rm -rf build/phone; mkdir -p build/phone/{all,own,shim}; $J/javac --release 17 -nowarn -cp "$L" -d build/phone/shim shims/com/badlogic/gdx/Input.java
$J/javac --release 17 -nowarn -XDstringConcat=inline -cp "build/patch:build/phone/shim:build/game-classes.jar:$L" -d build/phone/own $(find mobile -name '*.java') $(find src -name '*.java' ! -name Native.java ! -name Boot.java ! -name Bridge.java ! -name Globe.java ! -name GlobeView.java)
cp -Rc build/tmp/cls/. build/phone/all/; rm -rf build/phone/all/age/of/civilizations2/jakowski/lukasz/desktop; cp -R build/patch/. build/phone/own/. build/phone/all/
$J/jar cf build/phone/raw.jar -C build/phone/all . ; $J/java -cp "$(echo build/asm/*.jar):build/tools" SuidFix build/phone/raw.jar build/phone/game.jar "$(cat build/game_path)/USGW-072.jar"
cp build/lib/gdx-1.14.2.jar build/phone/gdx.jar; $J/jar uf build/phone/gdx.jar -C build/phone/shim . ; cp build/lib/{gdx-freetype-1.14.2,gdx-jnigen-loader-2.5.2}.jar build/phone/; rm -rf build/phone/{all,own,shim,raw.jar}; ls -lh build/phone | awk 'NR>1{print $5,$9}'
