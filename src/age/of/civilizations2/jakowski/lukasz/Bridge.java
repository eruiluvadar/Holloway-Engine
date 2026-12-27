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

package age.of.civilizations2.jakowski.lukasz;
import com.badlogic.gdx.Gdx; import com.sun.net.httpserver.HttpServer; import java.lang.reflect.*; import java.net.*; import java.nio.charset.StandardCharsets; import java.util.*; import java.util.concurrent.*;

public final class Bridge {
  static final String P = "age.of.civilizations2.jakowski.lukasz.";
  public static void start() throws Exception { HttpServer s = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 47114), 0); s.createContext("/", x -> { Native.asked = System.currentTimeMillis(); StringBuilder out = new StringBuilder(); if (x.getRequestMethod().equals("POST") && x.getRequestHeaders().getFirst("Origin") == null) for (String l : new String(x.getRequestBody().readAllBytes(), StandardCharsets.UTF_8).split("\n")) if (!l.isBlank()) out.append(run(l.trim())).append('\n'); byte[] b = out.toString().getBytes(StandardCharsets.UTF_8); x.sendResponseHeaders(200, b.length); x.getResponseBody().write(b); x.close(); }); s.start(); }
  static String run(String l) { CompletableFuture<String> f = new CompletableFuture<>(); if (Gdx.app == null) return "ERROR not started"; Gdx.app.postRunnable(() -> { try { f.complete(l.equals("SHOT") ? shot() : String.valueOf(eval(l))); } catch (Throwable t) { while (t instanceof InvocationTargetException && t.getCause() != null) t = t.getCause(); f.complete("ERROR " + t + (t.getStackTrace().length > 0 ? " at " + t.getStackTrace()[0] : "")); } }); try { return f.get(25, TimeUnit.SECONDS); } catch (Exception e) { return "ERROR no answer: " + e; } }

  static String shot() { int w = Gdx.graphics.getBackBufferWidth(), h = Gdx.graphics.getBackBufferHeight(); com.badlogic.gdx.graphics.Pixmap p = com.badlogic.gdx.graphics.Pixmap.createFromFrameBuffer(0, 0, w, h); com.badlogic.gdx.graphics.PixmapIO.writePNG(Gdx.files.absolute(new java.io.File(System.getProperty("holloway.shot", "shot.png")).getAbsolutePath()), p, 6, true); p.dispose(); return w + "x" + h + " window " + Gdx.graphics.getWidth() + "x" + Gdx.graphics.getHeight() + " fps " + Gdx.graphics.getFramesPerSecond(); }
  static Object eval(String l) throws Exception { Object o = null; Class<?> c = null; int set = l.indexOf(" = "); String val = null; if (set > 0) { val = l.substring(set + 3); l = l.substring(0, set); } List<String> p = new ArrayList<>(); int d = 0, b = 0; for (int i = 0; i <= l.length(); i++) { if (i == l.length() || l.charAt(i) == '.' && d == 0) { p.add(l.substring(b, i)); b = i + 1; } else if (l.charAt(i) == '(') d++; else if (l.charAt(i) == ')') d--; }
    c = Class.forName(P + p.get(0)); for (int i = 1; i < p.size(); i++) { String q = p.get(i); if (q.endsWith(")")) { int k = q.indexOf('('); String[] a = k + 2 == q.length() ? new String[0] : q.substring(k + 1, q.length() - 1).split(","); Method m = null; for (Class<?> z = c; z != null && m == null; z = z.getSuperclass()) for (Method y : z.getDeclaredMethods()) if (y.getName().equals(q.substring(0, k)) && y.getParameterCount() == a.length) { m = y; break; } if (m == null) for (Class<?> z : c.getInterfaces()) for (Method y : z.getMethods()) if (y.getName().equals(q.substring(0, k)) && y.getParameterCount() == a.length) m = y; if (m == null) throw new NoSuchMethodException(c.getSimpleName() + "." + q); try { m.setAccessible(true); } catch (RuntimeException e) { } Object[] v = new Object[a.length]; for (int j = 0; j < v.length; j++) v[j] = as(a[j].trim(), m.getParameterTypes()[j]); o = m.invoke(o, v); }
      else { Field f = null; for (Class<?> z = c; z != null && f == null; z = z.getSuperclass()) try { f = z.getDeclaredField(q); } catch (NoSuchFieldException e) { } if (f == null) throw new NoSuchFieldException(c.getSimpleName() + "." + q); f.setAccessible(true); if (val != null && i == p.size() - 1) { f.set(o, as(val, f.getType())); return "ok"; } o = f.get(o); } if (o == null) return null; c = o.getClass(); } return o; }
  @SuppressWarnings({"unchecked", "rawtypes"}) static Object as(String s, Class<?> t) { return t == int.class ? (Object) Integer.parseInt(s) : t == float.class ? (Object) Float.parseFloat(s) : t == boolean.class ? (Object) Boolean.parseBoolean(s) : t == long.class ? (Object) Long.parseLong(s) : t.isEnum() && !s.contains(".") ? Enum.valueOf((Class) t, s) : s.equals("null") ? null : t != String.class && t != Object.class && s.contains(".") ? value(s) : s; }
  private static Object value(String s) { try { return eval(s); } catch (Exception e) { throw new IllegalArgumentException(s, e); } }
}
