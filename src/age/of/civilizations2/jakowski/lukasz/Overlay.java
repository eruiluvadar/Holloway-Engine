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
import com.badlogic.gdx.*; import com.badlogic.gdx.graphics.*; import com.badlogic.gdx.graphics.g2d.*; import java.nio.file.*;

final class Overlay {
  private SpriteBatch b; private Texture white, tex; private Pixmap pix; private holloway.engine.Globe globe; private boolean dirty, dragged; private float lon = .2f, lat = .75f, zoom = 1.5f; private int lx, ly, owners; private String say = ""; private long until; private int[] col; float ms;
  private static boolean playing() { return CFG.menuManager != null && CFG.menuManager.getInGameView() && CFG.game.getPlayersSize() > 0; }
  private static boolean myTurn() { return playing() && CFG.gameAction.getActiveTurnState() == Game_Action.TurnStates.INPUT_ORDERS; }
  private static int me() { return CFG.game.getPlayer(CFG.PLAYER_TURNID).getCivID(); }
 private void tell(String s) { say = s; until = System.currentTimeMillis() + 2600; }

  static final boolean GLOBE = false;
  private float[] pLon, pLat; private boolean broken, down, sharp; private int picked = -1, fx = Integer.MIN_VALUE, fy; private long moved; private float tLon, tLat; private boolean fly; private java.lang.reflect.Field high;

  boolean active() { return GLOBE && !broken && CFG.game != null && CFG.map != null && CFG.game.getProvincesSize() > 100 && ready(); }
  private boolean ready() { if (globe != null) return true; try { Path d = Path.of(Boot.dir(), "holloway"); String[] l = java.nio.file.Files.readString(d.resolve("globe_places.txt")).split("\n"); if (l.length != CFG.game.getProvincesSize()) { broken = true; return false; } pLon = new float[l.length]; pLat = new float[l.length]; for (int i = 0; i < l.length; i++) { String[] v = l[i].split(" "); pLon[i] = (float) Math.toRadians(Double.parseDouble(v[0])); pLat[i] = (float) Math.toRadians(Double.parseDouble(v[1])); } globe = new holloway.engine.Globe(Path.of(System.getProperty("holloway.lib")), d.resolve("globe_ids.bin"), d.resolve("globe_look.bin"), 8192, 4096, 4096, 2048); dirty = true; return true; } catch (Throwable t) { broken = true; System.out.println("Holloway globe off, flat map used: " + t); return false; } }

  private boolean check() { try { for (SliderMenu m : CFG.menuManager.getActiveMenu()) { if (m == null || !m.getVisible()) continue; if (m instanceof Menu_InGame_Slider || m.getClass().getSimpleName().startsWith("Menu_InGame_Slider")) { m.actionElement(1); return true; } }
      for (SliderMenu m : CFG.menuManager.getActiveMenu()) { if (m == null || !m.getVisible()) continue; for (int i = 0; i < m.getMenuElementsSize(); i++) { MenuElement e = m.getMenuElement(i); if ((e instanceof Button_Game_Accept || e instanceof Button_DialogAgree) && e.getVisible() && e.getClickable()) { m.actionElement(i); return true; } } } } catch (Throwable t) { System.out.println("Holloway check: " + t); } return false; }
  boolean key(int k) { if (CFG.menuManager != null && CFG.menuManager.getKeyboard() != null && CFG.menuManager.getKeyboard().getVisible()) return false; if (k == Input.Keys.F) { full(); return true; } if (!playing() || CFG.menuManager.getVisibleInGame_Event() || !myTurn()) return false; if (k == Input.Keys.ENTER || k == Input.Keys.NUMPAD_ENTER) { if (!check()) CFG.gameAction.tryToTakeNexTurn(); return true; } if (k == Input.Keys.N) { CFG.gameAction.tryToTakeNexTurn(); return true; } if (k == Input.Keys.C) { int p = CFG.game.getCiv(me()).getCapitalProvinceID(); if (p >= 0) CFG.map.getMapCoordinates().centerToProvinceID(p); return true; } return false; }
  static void full() { if (Gdx.graphics.isFullscreen()) Gdx.graphics.setWindowedMode(Start.wide, Start.high); else Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode()); }

  void look(int p) { if (pLon != null && p >= 0 && p < pLon.length) { tLon = pLon[p]; tLat = pLat[p]; fly = true; } }
  void mapDown(int x, int y) { lx = x; ly = y; dragged = false; down = true; fly = false; picked = at(x, y); }
  void mapDrag(int x, int y) { if (!down) return; if (!dragged && Math.abs(x - lx) + Math.abs(y - ly) < 5) return; dragged = true; float s = 2f / Math.min(Gdx.graphics.getWidth(), Gdx.graphics.getHeight()) / zoom; lon = (float) Math.IEEEremainder(lon - (x - lx) * s / Math.max(.25f, (float) Math.cos(lat)), 2 * Math.PI); lat = clamp(lat + (y - ly) * s, -1.45f, 1.45f); lx = x; ly = y; touch(); }

  boolean mapUp(int x, int y) { down = false; if (dragged) return true; picked = at(x, y); if (picked < 0) return true; offer(picked); return false; }
  private java.lang.reflect.Field land, seas, waste; private Object[] kept; private int[] counts;

  private void offer(int p) { try { if (land == null) { land = Game.class.getDeclaredField("lProvincesInView"); seas = Game.class.getDeclaredField("lSeaProvincesInView"); waste = Game.class.getDeclaredField("lWastelandProvincesInView"); land.setAccessible(true); seas.setAccessible(true); waste.setAccessible(true); } Game g = CFG.game; kept = new Object[]{land.get(g), seas.get(g), waste.get(g)}; counts = new int[]{CFG.NUM_OF_PROVINCES_IN_VIEW, CFG.NUM_OF_SEA_PROVINCES_IN_VIEW, CFG.NUM_OF_WASTELAND_PROVINCES_IN_VIEW}; Province v = g.getProvince(p); boolean s = v.getSeaProvince(), w = !s && v.getWasteland() >= 0; land.set(g, list(!s && !w, p)); seas.set(g, list(s, p)); waste.set(g, list(w, p)); CFG.NUM_OF_PROVINCES_IN_VIEW = !s && !w ? 1 : 0; CFG.NUM_OF_SEA_PROVINCES_IN_VIEW = s ? 1 : 0; CFG.NUM_OF_WASTELAND_PROVINCES_IN_VIEW = w ? 1 : 0; } catch (ReflectiveOperationException e) { kept = null; } }
  private static java.util.List<Integer> list(boolean yes, int p) { java.util.List<Integer> l = new java.util.ArrayList<>(); if (yes) l.add(p); return l; }
  private void takeBack() { if (kept == null) return; try { land.set(CFG.game, kept[0]); seas.set(CFG.game, kept[1]); waste.set(CFG.game, kept[2]); } catch (IllegalAccessException e) { } CFG.NUM_OF_PROVINCES_IN_VIEW = counts[0]; CFG.NUM_OF_SEA_PROVINCES_IN_VIEW = counts[1]; CFG.NUM_OF_WASTELAND_PROVINCES_IN_VIEW = counts[2]; kept = null; }

  int hover() { if (down && dragged) return -1; picked = at(Gdx.input.getX(), Gdx.input.getY()); return picked; }
  void mapHover(int x, int y) { picked = at(x, y); }
  void after() { takeBack(); if (!dragged && picked >= 0 && !CFG.chooseProvinceMode && playing() && CFG.game.getActiveProvinceID() != picked) CFG.game.setActiveProvinceID(picked); }
  int picked() { return picked; }
  void wheel(float a) { zoom = clamp(zoom * (float) Math.exp(-a * .14f), .8f, 16f); fly = false; touch(); }
  private static float clamp(float v, float a, float b) { return Math.max(a, Math.min(b, v)); } private void touch() { dirty = true; sharp = false; moved = System.currentTimeMillis(); }
  private int at(int x, int y) { try { int w = Gdx.graphics.getWidth(), h = Gdx.graphics.getHeight(); float half = Math.min(w, h) / 2f; return globe.pick(lon, lat, zoom, (x - w / 2f) / half, (h / 2f - y) / half); } catch (Throwable t) { return -1; } }
  private final float[] q = new float[3]; private float[] ux, uy, uz; private float sl, cl, sa, ca;

  private void aim() { if (ux == null) { int n = pLon.length; ux = new float[n]; uy = new float[n]; uz = new float[n]; for (int i = 0; i < n; i++) { double c = Math.cos(pLat[i]); ux[i] = (float) (c * Math.sin(pLon[i])); uy[i] = (float) Math.sin(pLat[i]); uz[i] = (float) (c * Math.cos(pLon[i])); } } sl = (float) Math.sin(lon); cl = (float) Math.cos(lon); sa = (float) Math.sin(lat); ca = (float) Math.cos(lat); }
  private boolean place(int p, int w, int h) { float x = ux[p] * cl - uz[p] * sl, z = uz[p] * cl + ux[p] * sl; q[2] = uy[p] * sa + z * ca; if (q[2] <= .12f) return false; float r = Math.min(w, h) / 2f * zoom; q[0] = w / 2f + x * r; q[1] = h / 2f + (uy[p] * ca - z * sa) * r; return q[2] > .12f && q[0] > -40 && q[1] > -30 && q[0] < w + 40 && q[1] < h + 30; }

  void world(SpriteBatch game) { boolean run = game.isDrawing(); if (run) game.end(); try { int w = Gdx.graphics.getWidth(), h = Gdx.graphics.getHeight(); start(w, h); follow(); minimap(CFG.map.getMapBG()); earth(); view3d.draw(lon, lat, zoom, w, h, Gdx.graphics.getBackBufferWidth() / (float) w); b.begin(); try { marks(w, h); } catch (RuntimeException t) { if (!told) { told = true; System.out.println("Holloway label: " + t); } } b.end(); } catch (Throwable t) { broken = true; System.out.println("Holloway globe off, flat map used: " + t); if (b != null && b.isDrawing()) b.end(); } if (run) game.begin(); }
  private void start(int w, int h) { if (b == null) { b = new SpriteBatch(1000); Pixmap p = new Pixmap(1, 1, Pixmap.Format.RGBA8888); p.setColor(Color.WHITE); p.fill(); white = new Texture(p); p.dispose(); } b.getProjectionMatrix().setToOrtho2D(0, 0, w, h); b.setColor(Color.WHITE); b.enableBlending(); b.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA); }

  private boolean jump; void jumped() { jump = true; }
  private void follow() { Map_Coordinates m = CFG.map.getMapCoordinates(); int x = m.getPosX(), y = m.getPosY(); if (fx == Integer.MIN_VALUE) { fx = x; fy = y; } if (jump && !down && (x != fx || y != fy)) { jump = false; float k = CFG.map.getMapScale().getCurrentScale(), cx = CFG.GAME_WIDTH / 2f / k - x, cy = CFG.GAME_HEIGHT / 2f / k - y; int best = -1; double d = 1e18; for (int i = 0; i < pLon.length; i++) { Province p = CFG.game.getProvince(i); double e = Math.pow(p.getCenterX() - cx, 2) + Math.pow(p.getCenterY() - cy, 2); if (e < d) { d = e; best = i; } } look(best); } fx = x; fy = y;
    if (fly) { float a = (float) Math.IEEEremainder(tLon - lon, 2 * Math.PI), c = tLat - lat; if (Math.abs(a) + Math.abs(c) < .002f) { fly = false; lon = tLon; lat = tLat; } else { lon += a * .2f; lat += c * .2f; } touch(); } }
  private void marks(int w, int h) { aim(); boolean g = playing(); Player me = g ? CFG.game.getPlayer(CFG.PLAYER_TURNID) : null; int n = pLon.length; boolean fog = g && CFG.FOG_OF_WAR > 0;
    if (g) { Civilization c = CFG.game.getCiv(me()); for (int i = 0; i < c.getMoveUnitsSize(); i++) { Move_Units m = c.getMoveUnits(i); if (!place(m.getFromProvinceID(), w, h)) continue; float x = q[0], y = q[1]; if (!place(m.getToProvinceID(), w, h)) continue; float dx = q[0] - x, dy = q[1] - y, l = (float) Math.hypot(dx, dy); b.setColor(.96f, .80f, .36f, .95f); b.draw(white, x, y - 1.5f, 0, 1.5f, l, 3, 1, 1, (float) Math.toDegrees(Math.atan2(dy, dx)), 0, 0, 1, 1, false, false); b.draw(white, q[0] - 4, q[1] - 4, 8, 8); b.setColor(Color.WHITE); } }
    for (int i = 1; i < CFG.game.getCivsSize(); i++) { Civilization c = CFG.game.getCiv(i); int p = c.getCapitalProvinceID(); if (c.getNumOfProvinces() <= 0 || p < 0 || p >= n || CFG.game.getProvince(p).getCivID() != i) continue; float need = c.getNumOfProvinces() > 60 ? .8f : c.getNumOfProvinces() > 14 ? 1.5f : 3f; if (zoom < need || !place(p, w, h)) continue; float x = q[0], y = q[1]; Image f = c.getFlag(); if (f != null && f.getTexture() != null) { b.draw(white, x - 13, y - 9, 26, 18); b.draw(f.getTexture(), x - 12, y - 8, 24, 16); } text(c.getCivName(), x, y - 13, zoom > 3 ? .72f : .6f); }
    if (zoom > 1.7f) for (int p = 0; p < n; p++) { if (!place(p, w, h)) continue; Province v = CFG.game.getProvince(p); int o = v.getCivID(), a = 0; if (fog && !me.getFogOfWar(p)) continue; for (int k = 0; k < v.getCivsSize(); k++) if (v.getArmy(k) > 0) { a += v.getArmy(k); if (v.getSeaProvince()) o = v.getCivID(k); } if (a <= 0) continue; float x = q[0], y = q[1] + (o > 0 && CFG.game.getCiv(o).getCapitalProvinceID() == p ? 20 : 0); String s = a > 99999 ? a / 1000 + "k" : "" + a; float r = s.length() * 7 + 26; b.setColor(0, 0, 0, .78f); b.draw(white, x - r / 2, y - 9, r, 18); b.setColor(Color.WHITE); Image f = o > 0 ? CFG.game.getCiv(o).getFlag() : null; if (f != null && f.getTexture() != null) b.draw(f.getTexture(), x - r / 2 + 3, y - 5, 15, 10); text(s, x + 9, y + 6, .58f); }
    if (zoom > 6) for (int p = 0; p < n; p++) { if (!place(p, w, h)) continue; Province v = CFG.game.getProvince(p); if (v.getSeaProvince() || v.getCitiesSize() == 0) continue; text(v.getCity(0).getCityName(), q[0], q[1] - (v.getIsCapital() ? 27 : 12), .5f); } }
  private int lastView = -9, lastPick = -9; private long wake;

  int frames;
  private long looked; void keepAwake() { frames++; long now = System.currentTimeMillis(); if (CFG.game != null && CFG.menuManager != null && CFG.game.getPlayersSize() > 0) { if (CFG.menuManager.getInCreateNewGame()) Holloway.watchPicker(); else if (!quiet && CFG.menuManager.getInGameView()) { quiet = true; com.badlogic.gdx.Gdx.app.setLogLevel(0); } } if (now - looked > 700) { looked = now; if (CFG.game != null && CFG.map != null) Holloway.checkColours(); } if (!active()) return; int v = CFG.viewsManager.getActiveViewID(), a = CFG.game.getActiveProvinceID(); if (v != lastView || a != lastPick) { lastView = v; lastPick = a; wake = now + 700; } if (fly || dirty || !sharp || now < wake) CFG.setRender_3(true); }
  private boolean quiet;
  private final java.util.ArrayDeque<String> news = new java.util.ArrayDeque<>();
  synchronized void news(String s) { if (news.size() < 8) news.add(s); CFG.setRender_3(true); }
  private synchronized String nextNews() { return news.poll(); }
  void draw() { long now = System.currentTimeMillis(); if (now <= until && CFG.menuManager != null && CFG.menuManager.getInGameView() && CFG.menuManager.getVisibleInGame_Event()) return; if (now > until) { if (news.isEmpty() || !CFG.menuManager.getInGameView() || CFG.menuManager.getVisibleInGame_Event()) return; String s = nextNews(); if (s == null) return; say = s; until = now + 3200; } CFG.setRender_3(true); int w = Gdx.graphics.getWidth(), h = Gdx.graphics.getHeight(); start(w, h); b.begin(); b.setColor(0, 0, 0, .72f); b.draw(white, w / 2f - 240, h - 130, 480, 40); b.setColor(Color.WHITE); text(say, w / 2f, h - 103, .85f); b.end(); }
  private void text(String s, float x, float y, float k) { try { write(s, x, y, k); } catch (RuntimeException e) { } }
  private void write(String s, float x, float y, float k) { BitmapFont f = CFG.fontMain; if (f == null || s == null || s.isBlank()) return; float ox = f.getData().scaleX, oy = f.getData().scaleY; f.getData().setScale(ox * k); GlyphLayout g = new GlyphLayout(f, s, new Color(0, 0, 0, .85f), 0, com.badlogic.gdx.utils.Align.left, false); f.draw(b, g, x - g.width / 2 + 1, y - 1); g.setText(f, s, new Color(.97f, .94f, .86f, 1), 0, com.badlogic.gdx.utils.Align.left, false); f.draw(b, g, x - g.width / 2, y); f.getData().setScale(ox, oy); }
  private holloway.engine.ColourReader reader; private int[] shown; private boolean reading; private long lastRead; private int lastKey; private java.util.List<Integer> all; private java.lang.reflect.Field view;

  private void readColours() { int n = pLon.length, key = CFG.game.getActiveProvinceID() * 97 + CFG.viewsManager.getActiveViewID() * 31 + System.identityHashCode(Game_Render_Province.drawProvinces); long now = System.currentTimeMillis(); if (key == lastKey && now - lastRead < 250) return; lastKey = key; lastRead = now; int size = CFG.NUM_OF_PROVINCES_IN_VIEW; Object old = null;
    try { if (reader == null) { reader = new holloway.engine.ColourReader(); view = Game.class.getDeclaredField("lProvincesInView"); view.setAccessible(true); all = new java.util.ArrayList<>(); for (int i = 0; i < n; i++) if (!CFG.game.getProvince(i).getSeaProvince() && CFG.game.getProvince(i).getWasteland() < 0) all.add(i); shown = new int[n]; } old = view.get(CFG.game); view.set(CFG.game, all); CFG.NUM_OF_PROVINCES_IN_VIEW = all.size(); java.util.Arrays.fill(shown, -1); reading = true; reader.setColor(Color.WHITE); Game_Render_Province.drawProvinces.draw(reader); } catch (Throwable t) { if (!told) { told = true; System.out.println("Holloway map mode colours: " + t); } } finally { reading = false; if (old != null) try { view.set(CFG.game, old); } catch (IllegalAccessException e) { } CFG.NUM_OF_PROVINCES_IN_VIEW = size; } }
  private boolean told;

  boolean paint(Province p, SpriteBatch g) { if (!reading || g != reader) return false; Color c = g.getColor(); float a = Math.max(.35f, Math.min(1, c.a * 1.35f)); int r = (int) ((c.r * a + .20f * (1 - a)) * 255), l = (int) ((c.g * a + .21f * (1 - a)) * 255), u = (int) ((c.b * a + .22f * (1 - a)) * 255); int id = p.getProvinceID(); if (id >= 0 && id < shown.length) shown[id] = r << 16 | l << 8 | u; return true; }
  private boolean mode() { return playing() && (CFG.viewsManager.getActiveViewID() >= 0 || CFG.chooseProvinceMode); }

  boolean minimap(Map_BG m) { try { java.lang.reflect.Field f = Map_BG.class.getDeclaredField("minimapOfCivilizations"); f.setAccessible(true); if (f.get(m) != null) return true; int w = m.getMinimapWidth(), h = m.getMinimapHeight(); if (w <= 0 || h <= 0) return true; if (mini == null) mini = java.nio.file.Files.readAllBytes(Path.of(Boot.dir(), "holloway", "mini_ids.bin")); Pixmap p = new Pixmap(w, h, Pixmap.Format.RGBA8888); p.setBlending(Pixmap.Blending.None); for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) { int k = (y * 512 / h * 1024 + x * 1024 / w) * 2, id = (mini[k] & 255 | (mini[k + 1] & 255) << 8) - 1, c = 0x16283c; if (id >= 0 && id < CFG.game.getProvincesSize() && !CFG.game.getProvince(id).getSeaProvince()) { int o = CFG.game.getProvince(id).getCivID(); Civilization v = o > 0 ? CFG.game.getCiv(o) : null; c = v == null ? 0x6a6a66 : v.getR() << 16 | v.getG() << 8 | v.getB(); } p.drawPixel(x, y, c << 8 | 255); } f.set(m, new Image(new Texture(p))); p.dispose(); return true; } catch (Throwable t) { if (!told) { told = true; System.out.println("Holloway minimap: " + t); } return false; } }
  int colourOf(int p) { return col[p]; }
  private byte[] mini;
  private void earth() throws Throwable { int n = pLon.length, sum = CFG.game.getActiveProvinceID(); if (col == null) col = new int[n]; for (int i = 0; i < n; i++) { Province p = CFG.game.getProvince(i); int c = p.getCivID(); Civilization v = c > 0 ? CFG.game.getCiv(c) : null; int r = p.getSeaProvince() ? 0x01000000 : v == null ? 0x7a7a74 : v.getR() << 16 | v.getG() << 8 | v.getB(); col[i] = r; } boolean mode = mode(); if (mode) { readColours(); if (shown != null) for (int i = 0; i < n; i++) if (col[i] >> 24 != 1) col[i] = shown[i] >= 0 ? shown[i] : 0x3a3c40; } try { if (high == null) { high = Game.class.getDeclaredField("lHighlightedProvinces"); high.setAccessible(true); } for (Object o : (java.util.List<?>) high.get(CFG.game)) bright((int) o, .35f); } catch (ReflectiveOperationException e) { } if (!mode) bright(CFG.game.getActiveProvinceID(), .45f); for (int r : col) sum = sum * 31 + r; if (sum != owners) { owners = sum; dirty = true; }
    if (view3d == null) view3d = new holloway.engine.GlobeView(Path.of(Boot.dir(), "holloway", "globe_ids.bin"), Path.of(Boot.dir(), "holloway", "globe_look.bin"), 8192, 4096, 4096, 2048, n); if (dirty || !sent) { view3d.colours(col); sent = true; } dirty = false; sharp = true; }
  private holloway.engine.GlobeView view3d; private boolean sent;
  private void bright(int p, float t) { if (p < 0 || p >= col.length) return; int c = col[p]; if (c >> 24 == 1) return; int r = c >> 16 & 255, g = c >> 8 & 255, l = c & 255; col[p] = (int) (r + (255 - r) * t) << 16 | (int) (g + (244 - g) * t) << 8 | (int) (l + (200 - l) * t); }
}
