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

set -e; cd "${0:A:h}"; G="${1:A}"; [ -f "$G/USGW-072.jar" ] || { echo "USGW-072.jar was not found in: $G"; exit 1; }
export JAVA_HOME=$(/usr/libexec/java_home -v 25+ 2>/dev/null) || { echo "Java 25 or newer is needed (for example Temurin)."; exit 1; }; J=$JAVA_HOME/bin
mkdir -p build/lib build/asm; rm -rf build/{patch,tmp,engine,classes,tools}; mkdir -p build/{classes,tools} build/patch/age/of/civilizations2/jakowski/lukasz build/tmp/cls build/engine/shim
place() { [[ $1 == asm-* ]] && echo build/asm/$1 || echo build/lib/$1; }
while read -r sum url; do f=$(place ${url##*/}); [ -f $f ] || curl -fsSL --retry 3 -o $f "$url" & done < libraries.txt; wait
while read -r sum url; do f=$(place ${url##*/}); [ -f $f ] && [ "$(shasum -a 256 $f | cut -d' ' -f1)" = "$sum" ] || { rm -f $f; echo "${url##*/} could not be downloaded correctly, run this again"; exit 1; }; done < libraries.txt
echo "libraries ready"; unzip -qo "$G/USGW-072.jar" 'age/*' 'com/codedisaster/*' -d build/tmp/cls; $J/jar cf build/game-classes.jar -C build/tmp/cls .
A=$(echo $PWD/build/asm/*.jar); L=$(echo $PWD/build/lib/*.jar | tr ' ' ':'); unzip -qo build/lib/gdx-backend-lwjgl3-1.14.2.jar 'com/badlogic/gdx/backends/lwjgl3/Lwjgl3Files.class' -d build/tmp/gdx
$J/javac -nowarn -cp "$A" -d build/tools tools/*.java
$J/javac -nowarn -cp "$L" -d build/engine/shim $(find shims -name '*.java')
(cd build; $J/java -cp "tools:$A" PatchFiles tmp/gdx; for p in Input Leaders Aggr Values Tax Intro Presents Peace Engine; do $J/java -cp "tools:$A" Patch$p; done)
$J/javac -nowarn -cp "build/patch:build/engine/shim:build/game-classes.jar:$L" -d build/classes $(find src -name '*.java')
if command -v cargo >/dev/null; then cargo build --release --quiet --manifest-path rust/Cargo.toml --target-dir build/rust; else echo "Rust is not installed: the 3D globe is left out, the game itself does not need it."; fi
echo "$G" > build/game_path; echo "ready: ./run.sh plays, ./build_app.sh makes a Mac app"
