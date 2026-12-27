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
import java.io.*; import java.lang.foreign.*; import java.lang.invoke.MethodHandle; import java.nio.file.*;

public final class Boot { private static Path home;

  public static String dir() { return home != null ? home.toString() : new File("").getAbsolutePath(); }

  static void enter() throws Exception { if (home == null) return; try (Arena t = Arena.ofConfined()) { Linker l = Linker.nativeLinker(); MethodHandle cd = l.downcallHandle(l.defaultLookup().find("chdir").orElseThrow(), FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS)); if ((int) cd.invokeExact(t.allocateFrom(home.toString())) != 0) throw new IOException("could not open " + home); } catch (Throwable e) { throw new Exception(e); } }
  public static void main(String[] a) throws Exception { Path app = Path.of(System.getProperty("holloway.app")), src = app.resolve("game"), h = Path.of(System.getProperty("user.home"), "Library", "Application Support", "The Holloway"); Files.createDirectories(h.getParent()); String v = Files.readString(app.resolve("version.txt")).trim(); Path mark = h.resolve("version.txt");
    if (!Files.exists(mark) || !Files.readString(mark).trim().equals(v)) { Files.createDirectories(h); for (File f : src.toFile().listFiles()) { String n = f.getName(); if (Files.exists(h.resolve(n)) && (n.equals("saves") || n.equals("settings") || n.equals("settings_map") || n.equals("config.ini"))) continue; if (f.isDirectory()) Files.createDirectories(h.resolve(n)); int c = (f.isDirectory() ? new ProcessBuilder("/bin/cp", "-Rc", f.getPath() + "/.", h.resolve(n) + "/") : new ProcessBuilder("/bin/cp", "-c", f.getPath(), h.resolve(n).toString())).inheritIO().start().waitFor(); if (c != 0) throw new IOException("could not copy " + n); } Files.writeString(mark, v); }
    home = h; org.lwjgl.glfw.GLFW.glfwInitHint(org.lwjgl.glfw.GLFW.GLFW_COCOA_CHDIR_RESOURCES, org.lwjgl.glfw.GLFW.GLFW_FALSE); enter();
    PrintStream log = new PrintStream(new FileOutputStream(h.resolve("last_run.log").toFile()), true, "UTF-8"); System.setOut(log); System.setErr(log); Native.main(a); } }
