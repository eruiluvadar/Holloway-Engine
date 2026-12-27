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

D="${0:A:h}"; [ -f "$D/build/game_path" ] || { echo "Run ./setup.sh first."; exit 1; }; cd "$(cat "$D/build/game_path")"; [ "$1" = test ] && { export HOLLOWAY_TEST=1; MEM=1000m; }
exec nice -n ${NICE:-0} "$(/usr/libexec/java_home -v 25+)/bin/java" -XstartOnFirstThread --enable-native-access=ALL-UNNAMED --add-opens java.base/java.lang=ALL-UNNAMED -Xmx${MEM:-1500m} -XX:+UseSerialGC -XX:+UseCompactObjectHeaders -XX:MinHeapFreeRatio=10 -XX:MaxHeapFreeRatio=25 -Dholloway.lib="$D/build/rust/release/libholloway_engine.dylib" ${=HOLLOWAY_JVM} -Dholloway.shot="$D/build/shot.png" -Xdock:name="The Holloway" -cp "$D/build/classes:$D/build/patch:$D/build/engine/shim:$D/build/game-classes.jar:$(ls $D/build/lib/*.jar | paste -sd: -)" age.of.civilizations2.jakowski.lukasz.Native
