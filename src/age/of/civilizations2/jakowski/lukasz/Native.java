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
import com.badlogic.gdx.*; import com.badlogic.gdx.backends.lwjgl3.*; import com.badlogic.gdx.graphics.glutils.HdpiMode; import java.io.*; import java.nio.file.*;

public final class Native {
  public static void main(String[] a) throws Exception {
    if ("1".equals(System.getenv("HOLLOWAY_TEST"))) { Bridge.start(); watch(); }
    Lwjgl3ApplicationConfiguration c = new Lwjgl3ApplicationConfiguration(); c.setTitle("1".equals(System.getenv("HOLLOWAY_TEST")) ? "TEST, moves by itself" : "The Holloway"); Graphics.DisplayMode m = Lwjgl3ApplicationConfiguration.getDisplayMode();
    String at = System.getProperty("holloway.window"); if (at != null) c.setWindowedMode(Integer.parseInt(at.split("x")[0]), Integer.parseInt(at.split("x")[1])); else { Start.wide = Math.min(1440, m.width * 9 / 10); Start.high = Math.min(900, m.height * 8 / 10); c.setWindowedMode(Start.wide, Start.high); } if (at == null) c.setWindowSizeLimits(1024, 640, -1, -1); c.setResizable(true); c.setDecorated(true); c.useVsync(true); c.setForegroundFPS(60); c.setIdleFPS(20); c.setHdpiMode(HdpiMode.Logical); c.setBackBufferConfig(8, 8, 8, 8, 16, 0, 4);
    if (Boolean.getBoolean("holloway.full")) c.setFullscreenMode(m); c.setWindowListener(new Lwjgl3WindowAdapter() { public boolean closeRequested() { return true; } });
    try { new Lwjgl3Application(new Start(new LinkHandler() { public void openPage(String u, String f) { Gdx.net.openURI(u); } }), c); } catch (Throwable t) { t.printStackTrace(); System.err.println("The Holloway stopped because of the error above."); System.err.flush(); Runtime.getRuntime().halt(1); } System.exit(0); }

  static volatile long asked = System.currentTimeMillis(); static void watch() { Thread t = new Thread(() -> { while (true) { try { Thread.sleep(2000); } catch (InterruptedException e) { } if (System.currentTimeMillis() - asked > 70000) { System.err.println("test copy closed itself"); Runtime.getRuntime().halt(2); } } }); t.setDaemon(true); t.start(); } }
