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
import com.badlogic.gdx.*; import com.badlogic.gdx.graphics.*; import com.badlogic.gdx.graphics.glutils.*; import java.nio.*; import java.nio.file.*;

public final class GlobeView { private final ShaderProgram s; private final Mesh quad; private final Texture ids, look, pal; private final Pixmap colours; private final int pw = 128, ph;
  private static final String V = "attribute vec4 a_position; varying vec2 v; void main() { v = a_position.xy; gl_Position = a_position; }";
  private static final String F = """
#version 120
varying vec2 v; uniform sampler2D ids, look, pal; uniform vec2 half_, size, psize; uniform vec3 view; uniform float unit_;
const float PI = 3.14159265;
float cell(vec2 c) { vec4 t = texture2D(ids, (c + 0.5) / size); return floor(t.r * 255.0 + 0.5) + floor(t.a * 255.0 + 0.5) * 256.0; }
float soft(vec2 p) { vec2 c = floor(p), f = p - c - 0.5; vec3 a = vec3(0.5 * (0.5 - f.x) * (0.5 - f.x), 0.75 - f.x * f.x, 0.5 * (0.5 + f.x) * (0.5 + f.x)), b = vec3(0.5 * (0.5 - f.y) * (0.5 - f.y), 0.75 - f.y * f.y, 0.5 * (0.5 + f.y) * (0.5 + f.y));
  float m = cell(c), best = m, top = 0.0; float d[9]; float w[9]; for (int j = 0; j < 3; j++) for (int i = 0; i < 3; i++) { d[j * 3 + i] = cell(c + vec2(float(i - 1), float(j - 1))); w[j * 3 + i] = a[i] * b[j]; }
  for (int i = 0; i < 9; i++) { float t = 0.0; for (int j = 0; j < 9; j++) if (d[j] == d[i]) t += w[j]; if (t > top) { top = t; best = d[i]; } } return best; }
vec4 colour(float id) { float k = id - 1.0; return texture2D(pal, (vec2(mod(k, psize.x), floor(k / psize.x)) + 0.5) / psize); }
void main() { vec2 p = v * half_ / view.z; float r = dot(p, p); float px = unit_ / view.z;
  if (r >= 1.0) { float g = exp(-(sqrt(r) - 1.0) * view.z * 9.0); gl_FragColor = vec4(vec3(0.024, 0.031, 0.063) + vec3(0.12, 0.18, 0.30) * g, 1.0); return; }
  float z = sqrt(1.0 - r), sn = sin(view.y), cs = cos(view.y), yy = p.y * cs + z * sn, zz = z * cs - p.y * sn; float lon = view.x + atan(p.x, zz), lat = asin(clamp(yy, -1.0, 1.0)); vec2 uv = vec2(lon / (2.0 * PI) + 0.5, 0.5 - lat / PI);
  vec2 g = vec2(fract(uv.x), uv.y) * size; float cells = px * size.x / 6.28318; bool close = cells < 0.7; float id = close ? soft(g) : cell(floor(g)); vec3 o = texture2D(look, uv, 0.0).rgb; vec4 c = colour(id); bool sea = id < 0.5 || c.a < 0.5; float s = max(cells, 0.12) * 0.75;
  if (!sea) { o = mix(o, c.rgb, 0.62); bool nation = false, province = false; for (int i = 0; i < 4; i++) { vec2 e = i == 0 ? vec2(s, 0.0) : i == 1 ? vec2(-s, 0.0) : i == 2 ? vec2(0.0, s) : vec2(0.0, -s); float q = close ? soft(g + e) : cell(floor(g + e)); if (q != id) { vec4 k = colour(q); if (q < 0.5 || k.a < 0.5 || distance(k.rgb, c.rgb) > 0.002) nation = true; else province = true; } }
    if (nation) o = mix(o, vec3(0.02, 0.02, 0.03), 0.85); else if (province && view.z > 1.3 && mod((gl_FragCoord.x + gl_FragCoord.y * 0.6) / 9.0, 2.0) < 1.15) o = mix(o, vec3(0.02, 0.02, 0.03), 0.55); }
  else if (view.z > 2.5 && id > 0.5) { for (int i = 0; i < 2; i++) { float q = cell(floor(g + (i == 0 ? vec2(s * 0.8, 0.0) : vec2(0.0, s * 0.8)))); if (q != id && q > 0.5 && colour(q).a < 0.5) { o = mix(o, vec3(0.45, 0.50, 0.60), 0.16); break; } } }
  float shade = 0.55 + 0.45 * pow(z, 0.55), rim = pow(1.0 - z, 4.0) * 0.5; gl_FragColor = vec4(mix(o * shade, vec3(0.22, 0.32, 0.50), rim), 1.0); }
""";
  public GlobeView(Path idFile, Path lookFile, int w, int h, int lw, int lh, int provinces) throws java.io.IOException { ShaderProgram.pedantic = false; String a = ShaderProgram.prependVertexCode, b = ShaderProgram.prependFragmentCode; ShaderProgram.prependVertexCode = "#version 120\\n".translateEscapes(); ShaderProgram.prependFragmentCode = ""; try { s = new ShaderProgram(V, F); } finally { ShaderProgram.prependVertexCode = a; ShaderProgram.prependFragmentCode = b; } if (!s.isCompiled()) throw new java.io.IOException("globe shader: " + s.getLog());
    ids = load(idFile, w, h, Pixmap.Format.LuminanceAlpha, Texture.TextureFilter.Nearest); look = load(lookFile, lw, lh, Pixmap.Format.RGB888, Texture.TextureFilter.Linear); ph = provinces / pw + 1; colours = new Pixmap(pw, ph, Pixmap.Format.RGBA8888); pal = new Texture(colours); pal.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
    quad = new Mesh(true, 4, 0, new VertexAttribute(VertexAttributes.Usage.Position, 3, "a_position")); quad.setVertices(new float[]{-1, -1, 0, 1, -1, 0, -1, 1, 0, 1, 1, 0}); }
  private static Texture load(Path f, int w, int h, Pixmap.Format k, Texture.TextureFilter t) throws java.io.IOException { Pixmap p = new Pixmap(w, h, k); try (var c = java.nio.channels.FileChannel.open(f)) { ByteBuffer b = p.getPixels(); b.clear(); if (c.size() != b.capacity()) throw new java.io.IOException(f + " has the wrong size"); while (b.hasRemaining() && c.read(b) >= 0) { } b.flip(); } Texture x = new Texture(p); p.dispose(); x.setFilter(t, t); x.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.ClampToEdge); return x; }

  public void colours(int[] c) { ByteBuffer b = colours.getPixels(); b.clear(); for (int v : c) { b.put((byte) (v >> 16)).put((byte) (v >> 8)).put((byte) v).put((byte) (v >> 24 == 1 ? 0 : 255)); } b.clear(); pal.draw(colours, 0, 0); }
  public void draw(float lon, float lat, float zoom, int w, int h, float pixels) { Gdx.gl.glDisable(GL20.GL_BLEND); Gdx.gl.glDisable(GL20.GL_DEPTH_TEST); look.bind(1); pal.bind(2); ids.bind(0); s.bind(); s.setUniformi("ids", 0); s.setUniformi("look", 1); s.setUniformi("pal", 2); float m = Math.min(w, h); s.setUniformf("half_", w / m, h / m); s.setUniformf("size", ids.getWidth(), ids.getHeight()); s.setUniformf("psize", pw, ph); s.setUniformf("view", lon, lat, zoom); s.setUniformf("unit_", 2f / (m * pixels)); quad.render(s, GL20.GL_TRIANGLE_STRIP); Gdx.gl.glActiveTexture(GL20.GL_TEXTURE0); Gdx.gl.glEnable(GL20.GL_BLEND); } }
