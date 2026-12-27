/*
 * Holloway Engine
 * Copyright (C) 2026 Ilúvatar
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package holloway.engine;
import java.lang.foreign.*; import java.lang.invoke.MethodHandle; import java.nio.ByteBuffer; import java.nio.file.*; import static java.lang.foreign.ValueLayout.*;

public final class Globe implements AutoCloseable { private final Arena arena = Arena.ofShared(); private final MethodHandle draw, pick, free; private final MemorySegment g; private MemorySegment out, col; private int size;
  public Globe(Path lib, Path ids, Path look, int w, int h, int lw, int lh) throws Throwable { Linker l = Linker.nativeLinker(); SymbolLookup s = SymbolLookup.libraryLookup(lib, arena); MethodHandle make = l.downcallHandle(s.find("hw_globe_new").orElseThrow(), FunctionDescriptor.of(ADDRESS, JAVA_INT, JAVA_INT, ADDRESS, JAVA_INT, JAVA_INT, ADDRESS));
    draw = l.downcallHandle(s.find("hw_globe_draw").orElseThrow(), FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_FLOAT, JAVA_FLOAT, JAVA_FLOAT, ADDRESS, JAVA_INT, JAVA_INT, JAVA_INT, ADDRESS)); pick = l.downcallHandle(s.find("hw_globe_pick").orElseThrow(), FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_FLOAT, JAVA_FLOAT, JAVA_FLOAT, JAVA_FLOAT, JAVA_FLOAT)); free = l.downcallHandle(s.find("hw_globe_free").orElseThrow(), FunctionDescriptor.ofVoid(ADDRESS));
    byte[] a = Files.readAllBytes(ids), b = Files.readAllBytes(look); if (a.length != w * h * 2 || b.length != lw * lh * 3) throw new java.io.IOException("globe data has the wrong size"); try (Arena t = Arena.ofConfined()) { MemorySegment x = t.allocate(a.length, 2), y = t.allocate(b.length, 1); x.copyFrom(MemorySegment.ofArray(a)); y.copyFrom(MemorySegment.ofArray(b)); g = (MemorySegment) make.invokeExact(w, h, x, lw, lh, y); } if (g.address() == 0) throw new java.io.IOException("the engine refused the globe data"); }
  public ByteBuffer draw(float lon, float lat, float zoom, int[] colours, int w, int h) throws Throwable { if (out == null || size != w * h) { out = arena.allocate((long) w * h * 4, 16); size = w * h; } if (col == null || col.byteSize() != colours.length * 4L) col = arena.allocate(colours.length * 4L, 4); col.copyFrom(MemorySegment.ofArray(colours)); int ok = (int) draw.invokeExact(g, lon, lat, zoom, col, colours.length, w, h, out); return ok == 1 ? out.asByteBuffer() : null; }
  public int pick(float lon, float lat, float zoom, float x, float y) throws Throwable { return (int) pick.invokeExact(g, lon, lat, zoom, x, y); }
  public void close() { try { free.invokeExact(g); } catch (Throwable t) { } arena.close(); } }
