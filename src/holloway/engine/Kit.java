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
import java.util.Map;

public final class Kit {
  public interface Make<V> { V make(); }
  public interface Which { boolean test(int i); }
  public static <K, V> V in(Map<K, V> m, K k, Make<V> f) { V v = m.get(k); if (v == null) { v = f.make(); m.put(k, v); } return v; }
  public static <K, V> V or(Map<K, V> m, Object k, V other) { V v = m.get(k); return v != null ? v : other; }
  public static <K> void add(Map<K, Integer> m, K k, int n) { Integer v = m.get(k); m.put(k, v == null ? n : v + n); }
  public static <K, V> void first(Map<K, V> m, K k, V v) { if (m.get(k) == null) m.put(k, v); }
  public static int[] numbers(String[] s) { int[] n = new int[s.length]; for (int i = 0; i < n.length; i++) n[i] = Integer.parseInt(s[i]); return n; }
  public static int colour(float hue, float strength, float light) { float h = (hue - (float) Math.floor(hue)) * 6, f = h - (float) Math.floor(h), p = light * (1 - strength), q = light * (1 - strength * f), t = light * (1 - strength * (1 - f)); float[] c; switch ((int) h) { case 0: c = new float[]{light, t, p}; break; case 1: c = new float[]{q, light, p}; break; case 2: c = new float[]{p, light, t}; break; case 3: c = new float[]{p, q, light}; break; case 4: c = new float[]{t, p, light}; break; default: c = new float[]{light, p, q}; } return 255 << 24 | (int) (c[0] * 255 + .5f) << 16 | (int) (c[1] * 255 + .5f) << 8 | (int) (c[2] * 255 + .5f); }
}
