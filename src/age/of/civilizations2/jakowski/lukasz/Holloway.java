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
import com.badlogic.gdx.Gdx; import java.io.*; import java.util.*;

public final class Holloway {
  static boolean ww1() { try { return tag().startsWith("ww1_"); } catch (Throwable t) { return false; } }
  static int fit(int height, float ppi) { int[] b = {68, 90, 120, 137, 160}; int k = 0; for (int i = 1; i < b.length; i++) if (b[i] * 560 <= height * 68 && b[i] <= ppi * .345f) k = i; return k + 1; }
  public static void size() { try { String s = System.getProperty("holloway.ui"); int k = s == null ? -1 : Integer.parseInt(s), h = Math.min(Gdx.graphics.getWidth(), Gdx.graphics.getHeight()); if (CFG.isAndroid()) k = fit(h, Gdx.graphics.getPpiX()); else if (k == 0) k = h >= 1900 ? 3 : h >= 1300 ? 2 : 1; if (k > 0) ConfigINI.iUIScale = Math.min(k, 5); } catch (Throwable t) { System.out.println("Holloway size: " + t); } }
  public static com.badlogic.gdx.math.Vector2 safe(com.badlogic.gdx.math.Vector2 v) { try { String s = System.getProperty("holloway.notch"); if (s != null) return new com.badlogic.gdx.math.Vector2(Integer.parseInt(s), 0); if (CFG.isAndroid()) return new com.badlogic.gdx.math.Vector2(Gdx.graphics.getSafeInsetLeft(), Gdx.graphics.getSafeInsetRight()); } catch (Throwable t) { System.out.println("Holloway notch: " + t); } return v; }
  static String tag() { return CFG.game.getGameScenarios().getScenarioTag(CFG.game.getScenarioID()); }

  public static void values() { try { if (!ww1()) return; String[] l = Gdx.files.internal("holloway/values_1914.txt").readString().split("\n"); double a = 0, b = 0; for (String x : l) { String[] v = x.split(" "); int e = CFG.game.getProvince(Integer.parseInt(v[0])).getEconomy(); a += e; b += e * Double.parseDouble(v[1]); }
      for (String x : l) { String[] v = x.split(" "); Province p = CFG.game.getProvince(Integer.parseInt(v[0])); if (p.getEconomy() > 0) { p.setEconomy(city(p.getEconomy() * Double.parseDouble(v[1]) * a / b)); p.setDevelopmentLevel(Float.parseFloat(v[2])); } } } catch (Throwable t) { System.out.println("Holloway values: " + t); } }
  private static float[] rich; private static String richFor = "";

  public static float share(int p, float v) { try { String t = tag(); if (!t.equals(richFor)) { float[] r = null; if (t.startsWith("ww1_")) { r = new float[CFG.game.getProvincesSize()]; java.util.Arrays.fill(r, 1f); for (String x : Gdx.files.internal("holloway/values_1914.txt").readString().split("\\n")) { String[] w = x.split(" "); r[Integer.parseInt(w[0])] = Float.parseFloat(w[3]); } } rich = r; richFor = t; } return rich == null || p < 0 || p >= rich.length ? v : v * rich[p]; } catch (Throwable e) { return v; } }

  private static int city(double e) { return (int) Math.max(5, e <= 1200 ? e : 1200 + 3800 * (1 - Math.exp(-(e - 1200) / 9000))); }

  public static void news(int a, int b) { try { if (!ww1() || a <= 0 || b <= 0 || !CFG.menuManager.getInGameView() || CFG.game.getCivsAtWar(a, b) || !mine(a) && !mine(b)) return; o().news(CFG.game.getCiv(a).getCivName() + " declares war on " + CFG.game.getCiv(b).getCivName()); } catch (Throwable e) { } }
  private static boolean mine(int c) { int me = CFG.game.getPlayer(CFG.PLAYER_TURNID).getCivID(); Civilization m = CFG.game.getCiv(me), x = CFG.game.getCiv(c); return c == me || x.getPuppetOfCivID() == me || m.getPuppetOfCivID() == c || m.getAllianceID() > 0 && m.getAllianceID() == x.getAllianceID(); }

  private static final String[] MONTHS = {"January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"};

  public static String month(int m) { return CFG.langManager.get(MONTHS[Math.floorMod(m - 1, 12)]); }
  private static long day(Event_Date d) { return d.iEventYear * 10000L + d.iEventMonth * 100 + d.iEventDay; }

  public static boolean events(EventsManager m) {
    long now = Game_Calendar.currentYear * 10000L + Game_Calendar.currentMonth * 100 + Game_Calendar.currentDay;
    for (int i = 0; i < m.getEventsSize(); i++) try { Event_GameData e = m.getEvent(i); if (e.getWasFired() || day(e.getEventDate_Since()) > now || ENDING.contains(String.valueOf(e.getEventTag())) && winning(e.getCivID()) || String.valueOf(e.getEventTag()).startsWith("ww1_rail_") && !needed(e.getEventTag(), now) || theirs(e.getEventTag())) continue;
      if (!e.getWasTriedToRunOnce()) { e.setWasTriedToRunOnce(true); m.checkCondtsitionsAndTryRun(i); } else if (e.getEventDate_Until().iEventYear == 9999999 || day(e.getEventDate_Until()) > now) m.checkCondtsitionsAndTryRun(i);
    } catch (Throwable t) { oops("event " + i, t); }
    if (ww1()) { try { camps(); armistice(); tidy(); trenches(); } catch (Throwable t) { oops("armistice", t); } try { ledger(); } catch (Throwable t) { oops("ledger", t); } } return true; }

  public static boolean answer(Civilization c) {
    if (c.getControlledByPlayer()) return false;
    while (c.getEventsToRunSize() > 0) { int id = c.getEventsToRun(0); c.removeEventToRun(0); try { Event_GameData e = CFG.eventsManager.getEvent(id); int all = 0, n = e.lDecisions.size(), pick = 0; for (Event_Decision d : e.lDecisions) all += Math.max(0, d.iAIChance);
        if (all > 0) { int r = CFG.oR.nextInt(all); while (pick < n - 1 && (r -= Math.max(0, e.lDecisions.get(pick).iAIChance)) >= 0) pick++; } else if (n > 0) pick = CFG.oR.nextInt(n);
        if (n == 0) continue; int who = e.getCivID(); (who >= 0 ? CFG.game.getCiv(who) : c).addEvent_DecisionTaken(e.getEventTag() + "_" + pick); e.lDecisions.get(pick).executeDecision(); } catch (Throwable t) { oops("answer " + id, t); } }
    return true; }
  private static void oops(String w, Throwable t) { System.err.println("Holloway: " + w + " " + t); }

  private static void coresOf(int c) { int turn = Game_Calendar.TURN_ID; for (int i = 0, n = CFG.game.getProvincesSize(); i < n; i++) { Province p = CFG.game.getProvince(i); if (!p.getSeaProvince() && p.getCivID() == c && !p.getCore().getHaveACore(c)) p.getCore().addNewCore(c, turn); } }
  private static boolean entente(String s) { return BIG.contains(s) && !CENTRAL.contains(s); }

  private static boolean feud(String w, String h, float x, float y) { return switch (w) { case "HEJ" -> h.equals("OTT") && y < 34 && x > 34.5f; case "NEJ" -> h.equals("HAI") || h.equals("OTT") && y < 30; case "HAI" -> h.equals("NEJ"); case "OMI" -> h.equals("OMN"); case "OMN" -> h.equals("OMI"); case "SNU" -> (h.equals("EGY") && x < 28.5f || h.equals("ITA") && y < 34) && y > 21; default -> false; }; }
  private static boolean arabia(String s) { return "HEJ HAI NEJ YEM LEB QTR KUW ASR HDR OMN OMI BHR".contains(s); }

  private static String occupier(String h, boolean central, float x, float y) {
    if (central) return switch (h) { case "RUS" -> x > 40 && y < 44 ? "OTT" : "GER"; case "FRA", "BEL", "LUX" -> y > 45 && x > -5 ? "GER" : null; case "SER" -> x > 21.7f || y < 42.6f ? "BUL" : "AUH"; case "MNT", "ITA" -> y > 44 || h.equals("MNT") ? "AUH" : null; case "ALB" -> y > 40.9f ? "AUH" : null; case "ROM" -> x > 27 && y < 45 ? "BUL" : "AUH"; case "GRE" -> "BUL"; case "PER" -> x < 48.5f ? "OTT" : null; case "EGY" -> x > 32.2f ? "OTT" : null; default -> null; };
    return switch (h) { case "GER" -> y > 45 ? x < 11 ? "FRA" : "RUS" : x > 110 ? y > 0 ? "JAP" : x > 165 ? "NZL" : "AST" : y < -15 ? "SAF" : x < 17 ? "FRA" : "GBR"; case "AUH" -> x < 15.6f && y < 47.3f ? "ITA" : y < 45.5f ? "SER" : y < 47.6f && x > 21.5f ? "ROM" : "RUS"; case "OTT" -> x > 37.5f && y > 37 ? "RUS" : y > 36.5f ? x < 27.5f && y > 39.6f ? "GBR" : null : y > 33.2f && x < 41 ? "FRA" : "GBR"; case "BUL" -> x > 24 && y < 42 ? "GRE" : "SER"; case "RWN", "URU" -> "BEL"; case "ALB" -> y < 41 ? "ITA" : "SER"; case "PER" -> y > 34 ? "RUS" : "GBR"; default -> null; }; }

  private static void tidy() { if (!tag().equals("ww1_historical")) return; int d = Game_Calendar.currentYear * 100 + Game_Calendar.currentMonth; if (d < 191407 || d > 192312) return; if (home == null || home.length != CFG.game.getProvincesSize()) map1914(); java.util.HashMap<String, Integer> id = new java.util.HashMap<>(); for (int c = CFG.game.getCivsSize() - 1; c > 0; c--) { String w = who(c); if (w != null) id.put(w, c); }
    java.util.TreeMap<Long, java.util.List<Integer>> move = new java.util.TreeMap<>(); for (int i = 0; i < home.length; i++) { String h = home[i]; if (h == null || h.equals("-")) continue; int o = CFG.game.getProvince(i).getCivID(); if (o <= 0) continue; String w = who(o); Integer hid = id.get(h); if (w == null || w.equals(h) || hid == null || CFG.game.getCiv(o).getControlledByPlayer()) continue; if (h.equals("RUS") && d >= 191711 && !BIG.contains(w) || d > 191810 && !(h.equals("OTT") && "ROM BEL POR USA JAP SER LEB KUW YEM HAI QTR EGY HDR".contains(w)) && (BIG.contains(h) || !arabia(h) && !h.equals("EGY") && !h.equals("SNU") && !w.equals("SNU"))) continue;
      String side = w; int lord = CFG.game.getCiv(o).getPuppetOfCivID(); if (!BIG.contains(w) && lord > 0 && lord != o && who(lord) != null) side = who(lord); boolean central = CENTRAL.contains(side), known = BIG.contains(side); String want; boolean ours = BIG.contains(h) && known && CENTRAL.contains(h) == central;
      if (ours) want = h; else if (known) { want = occupier(h, central, lon[i], lat[i]); if (want == null || feud(w, h, lon[i], lat[i])) want = feud(w, h, lon[i], lat[i]) ? w : h; } else if (BIG.contains(h) || arabia(h) || arabia(w) || w.equals("SNU") || far(o, i)) want = feud(w, h, lon[i], lat[i]) ? w : h; else continue;
      if (d > 191810 && h.equals("OTT")) want = lat[i] > 36.7f ? h : lon[i] < 41 && lat[i] > 33.2f ? "FRA" : "GBR"; if (want.equals(w)) continue; Integer t = id.get(want); if (t == null || CFG.game.getCiv(t).getControlledByPlayer() && !want.equals(h)) continue; if (!want.equals(h) && !want.equals("BEL") && !CFG.game.getCivsAtWar(t, hid) && d <= 191810) { if (BIG.contains(h)) { t = hid; } else continue; } holloway.engine.Kit.in(move, (long) t << 32 | o, () -> new java.util.ArrayList<>()).add(i); }
    for (var e : move.entrySet()) { int to = (int) (e.getKey() >> 32), from = (int) (long) e.getKey(); Event_Outcome_Occupy q = new Event_Outcome_Occupy(); q.setCivID(to); q.setCivID2(from); q.setProvinces(e.getValue()); q.outcomeAction(); for (int i : e.getValue()) if (home[i].equals(who(to))) CFG.game.getProvince(i).setTrueOwnerOfProvince(to); tidied += e.getValue().size(); } }
  private static boolean far(int c, int i) { int cap = CFG.game.getCiv(c).getCapitalProvinceID(); if (cap < 0 || cap >= lon.length) return false; double a = (lon[cap] - lon[i]) * Math.cos(Math.toRadians(lat[i])), b = lat[cap] - lat[i]; return a * a + b * b > 400; }

  private static void trenches() { if (!ww1() || home == null) return; for (int c = 1, n = CFG.game.getCivsSize(); c < n; c++) { Civilization v = CFG.game.getCiv(c); String w = who(c); if (w == null || !BIG.contains(w) || v.getControlledByPlayer() || !v.isAtWar()) continue; int usual = switch (w) { case "GER" -> 110000; case "RUS" -> 90000; case "FRA" -> 85000; case "GBR" -> 70000; case "USA" -> 80000; case "AUH" -> 70000; case "OTT", "ITA" -> 50000; default -> 20000; }; int all = v.getNumOfUnits(); if (all <= usual) continue; double keep = all > usual * 2 ? .92 : .96; for (int i = 0, z = v.getNumOfProvinces(); i < CFG.game.getProvincesSize(); i++) { Province p = CFG.game.getProvince(i); int a = p.getArmyCivID(c); if (a > 400) p.updateArmy(c, (int) (a * keep)); } v.buildNumOfUnits(); } }
  static int tidied;

  static String fire(String tag, int choice) { StringBuilder b = new StringBuilder(); for (int i = 0; i < CFG.eventsManager.getEventsSize(); i++) { Event_GameData e = CFG.eventsManager.getEvent(i); if (!tag.equals(e.getEventTag())) continue; for (Event_Outcome o : e.lDecisions.get(choice).lOutcomes) { if (!(o instanceof Event_Outcome_AddArmy x)) { o.outcomeAction(); continue; } int c = x.getCivID(); long was = onMap(c); String k = c + ":" + x.getValue() + ":" + x.getProvinces().get(0) + ":" + x.getProvinces().size(); o.outcomeAction(); int own = 0; int[] f = fronts == null ? null : fronts.get(k); if (f != null) for (int q = 1; q < f.length; q++) if (CFG.game.getProvince(f[q]).getCivID() == c) own++; b.append(who(c) + " " + x.getValue() + " x" + (f == null ? "no list" : f[0] + ", list " + (f.length - 1) + ", own land in it " + own) + ": " + was + "->" + onMap(c) + "; "); } return b.toString(); } return "no such event"; }

  static String holders() { if (home == null) map1914(); java.util.TreeMap<String, Integer> m = new java.util.TreeMap<>(); for (int i = 0; i < home.length; i++) { String h = home[i], w = who(CFG.game.getProvince(i).getCivID()); if (h != null && !h.equals("-") && !h.equals(w)) holloway.engine.Kit.add(m, h + ">" + w, 1); } return m.toString().replace(", ", " "); }
  private static int own(String t) { for (int c = 1, n = CFG.game.getCivsSize(); c < n; c++) if (t.equals(who(c))) return c; return 0; }

  private static java.lang.reflect.Field moving; private static final java.util.HashMap<Integer, Integer> most = new java.util.HashMap<>(); private static int goal = -1; static int stopped;

  public static void marching(Game_Action g) { most.clear(); goal = -1; try { if (moving == null) { moving = Game_Action.class.getDeclaredField("currentMoveUnits"); moving.setAccessible(true); } MoveUnits_TurnData m = (MoveUnits_TurnData) moving.get(g); goal = m.getMoveUnits(0).getToProvinceID(); Province p = CFG.game.getProvince(goal);
      for (int i = 0; i < m.getMoveUnitsSize(); i++) { int c = m.getCivID(i); holloway.engine.Kit.add(most, c, Math.max(0, m.getMoveUnits(i).getNumOfUnits()) + (most.containsKey(c) ? 0 : Math.max(0, p.getArmyCivID(c)))); } } catch (Throwable t) { goal = -1; oops("march", t); } }

  public static void arrived() { if (goal < 0) return; try { Province p = CFG.game.getProvince(goal); for (var e : most.entrySet()) { int now = p.getArmyCivID(e.getKey()); if (now > e.getValue()) { if (stopped++ < 12) System.err.println("Holloway army: " + CFG.game.getCiv(e.getKey()).getCivTag() + " at " + goal + " had " + now + ", can be " + e.getValue()); p.updateArmy(e.getKey(), e.getValue()); CFG.game.getCiv(e.getKey()).buildNumOfUnits(); } } } catch (Throwable t) { oops("arrive", t); } goal = -1; }

  private static long[] had = new long[0], got = new long[0]; private static int bookTurn = -9; private static final ThreadLocal<long[]> open = new ThreadLocal<>();
  private static long coming(int c) { long t = 0; Civilization v = CFG.game.getCiv(c); for (int i = v.getRecruitArmySize() - 1; i >= 0; i--) t += v.getRecruitArmy(i).getArmy(); return t; }
  private static long marchingNow(int c) { long t = 0; Civilization v = CFG.game.getCiv(c); for (int i = v.getMoveUnitsSize() - 1; i >= 0; i--) t += v.getMoveUnits(i).getNumOfUnits(); return t; }
  private static synchronized void book(int c, long n) { if (c >= got.length) got = java.util.Arrays.copyOf(got, Math.max(c + 1, CFG.game.getCivsSize())); if (n > 0) got[c] += n; }
  public static void hiring(int p, int n, int c) { try { open.set(new long[]{c, p, coming(c) + CFG.game.getProvince(p).getArmyCivID(c)}); } catch (Throwable t) { open.remove(); } }
  public static void hired() { long[] o = open.get(); open.remove(); if (o != null) try { int c = (int) o[0]; book(c, coming(c) + CFG.game.getProvince((int) o[1]).getArmyCivID(c) - o[2]); } catch (Throwable t) { oops("hired", t); } }
  private static long onMap(int c) { long t = 0; for (int i = 0, n = CFG.game.getProvincesSize(); i < n; i++) t += Math.max(0, CFG.game.getProvince(i).getArmyCivID(c)); return t; }
  private static final ThreadLocal<long[]> present = new ThreadLocal<>();
  private static boolean friends(int a, int b) { if (home == null || home.length != CFG.game.getProvincesSize()) map1914(); String x = who(a), y = who(b); if (x == null || y == null || !BIG.contains(x) || !BIG.contains(y) || CENTRAL.contains(x) != CENTRAL.contains(y)) return false; for (int c = 1, n = CFG.game.getCivsSize(); c < n; c++) { String w = who(c); if (w != null && BIG.contains(w) && CFG.game.getCivsAtWar(a, c) && CFG.game.getCivsAtWar(b, c)) return true; } return false; }
  private static java.util.HashMap<String, int[]> fronts;

  public static boolean supply(Event_Outcome_AddArmy o) { try { if (!ww1()) return false; if (fronts == null) { java.util.HashMap<String, int[]> m = new java.util.HashMap<>(); for (String l : Gdx.files.internal("holloway/troops_1914.txt").readString().split("\n")) { int k = l.indexOf(' '); if (k > 0) m.put(l.substring(0, k), holloway.engine.Kit.numbers(l.substring(k + 1).trim().split(","))); } fronts = m; }
      java.util.List<Integer> L = o.getProvinces(); if (L.isEmpty()) return false; int c = o.getCivID(), men = o.getValue(); int[] f = fronts.get(c + ":" + men + ":" + L.get(0) + ":" + L.size()); if (f == null || men <= 0) return false; int left = f[0]; long got = 0;
      for (int pass = 0; pass < 2 && left > 0; pass++) for (int i = 1; i < f.length && left > 0; i++) { Province p = CFG.game.getProvince(f[i]); if (p.getSeaProvince() || p.getWasteland() >= 0) continue; int h = p.getCivID(); boolean mine = h == c, ally = h > 0 && h != c && !CFG.game.getCivsAtWar(c, h) && (CFG.game.getCiv(c).getAllianceID() > 0 && CFG.game.getCiv(c).getAllianceID() == CFG.game.getCiv(h).getAllianceID() || CFG.game.getCiv(h).getPuppetOfCivID() == c || CFG.game.getMilitaryAccess(c, h) > 0 || friends(c, h)); if (pass == 0 ? !mine : !ally) continue; p.updateArmy(c, p.getArmyCivID(c) + men); got += men; left--; }
      if (got > 0) { book(c, got); CFG.game.getCiv(c).buildNumOfUnits(); } return got > 0; } catch (Throwable t) { oops("supply", t); return false; } }
  public static void gift(int c) { try { present.set(new long[]{c, onMap(c)}); } catch (Throwable t) { present.remove(); } }
  public static void given() { long[] o = present.get(); present.remove(); if (o != null) try { book((int) o[0], onMap((int) o[0]) - o[1]); } catch (Throwable t) { oops("given", t); } }
  static long removed;
  private static synchronized void ledger() { int turn = Game_Calendar.TURN_ID, n = CFG.game.getCivsSize(), z = CFG.game.getProvincesSize(); long[] now = new long[n];
    for (int i = 0; i < z; i++) { Province p = CFG.game.getProvince(i); for (int k = p.getCivsSize() - 1; k >= 0; k--) { int c = p.getCivID(k); if (c > 0 && c < n) now[c] += Math.max(0, p.getArmy(k)); } }
    long[] road = new long[n]; for (int c = 1; c < n; c++) { road[c] = coming(c) + marchingNow(c); }
    if (got.length < n) got = java.util.Arrays.copyOf(got, n);
    if (turn == bookTurn + 1 || turn == bookTurn) for (int c = 1; c < Math.min(n, had.length); c++) { long may = had[c] + got[c], all = now[c] + road[c]; if (had[c] < 0 || all <= may + 50 || now[c] == 0) continue; double f = Math.max(0, may - road[c]) / (double) now[c]; long left = 0;
        for (int i = 0; i < z; i++) { Province p = CFG.game.getProvince(i); int a = p.getArmyCivID(c); if (a <= 0) continue; int b = (int) Math.round(a * f); if (b != a) p.updateArmy(c, b); left += b; } removed += now[c] - left; now[c] = left; CFG.game.getCiv(c).buildNumOfUnits(); }
    had = new long[n]; for (int c = 1; c < n; c++) had[c] = CFG.game.getCiv(c).getNumOfProvinces() == 0 ? -1 : now[c] + road[c]; got = new long[n]; bookTurn = turn; }

  private static float[] lon, lat; private static String[] home; private static java.util.Map<String, String> code;
  private static synchronized void map1914() { if (home != null && home.length == CFG.game.getProvincesSize()) return; int n = CFG.game.getProvincesSize(); float[] x = new float[n], y = new float[n]; String[] h = new String[n]; for (String l : Gdx.files.internal("holloway/fronts_1914.txt").readString().split("\n")) { String[] w = l.trim().split(" "); int i = Integer.parseInt(w[0]); x[i] = Float.parseFloat(w[1]); y[i] = Float.parseFloat(w[2]); h[i] = w[3]; }
    java.util.Map<String, String> c = new HashMap<>(); for (String l : Gdx.files.internal("holloway/tags_1914.txt").readString().split("\n")) { String[] w = l.trim().split(" "); c.put(w[1], w[0]); holloway.engine.Kit.first(c, w[1].split("_")[0], w[0]); } c.put("comr", "RUS"); c.put("raus", "AUH"); c.put("sibb", "SIB"); c.put("rosobl", "DON"); c.put("pol", "POL"); c.put("rukrr", "UPR"); c.put("transkav", "TCF"); c.put("est", "EST"); c.put("lat", "LVA"); c.put("lit", "LTU"); c.put("czsl", "CZS"); c.put("hun", "HUN"); c.put("yugo", "SER"); c.put("tur_p", "OTT"); lon = x; lat = y; code = c; home = h; }

  private static volatile String[] whos = new String[0]; private static volatile int whosTurn = -1;
  private static String who(int c) { if (c < 0) return null; int t = Game_Calendar.TURN_ID; String[] w = whos; if (t != whosTurn || c >= w.length) { w = new String[CFG.game.getCivsSize()]; for (int i = 0; i < w.length; i++) w[i] = whoIs(i); whos = w; whosTurn = t; } return c < w.length ? w[c] : null; }
  private static String whoIs(int c) { String t = CFG.game.getCiv(c).getCivTag(), v = code.get(t); return v != null ? v : code.get(t.split("_")[0]); }
  static final java.util.concurrent.ConcurrentHashMap<String, Integer> tries = new java.util.concurrent.ConcurrentHashMap<>();
  private static volatile int heldTurn = -1; private static volatile Map2 held = new Map2(); private static final class Map2 extends java.util.concurrent.ConcurrentHashMap<String, int[]> { }
  private static boolean europe(int i) { return lat[i] > 35.5f && lon[i] > -12 && lon[i] < 60; }

  private static synchronized int[] lost(String s) { int t = Game_Calendar.TURN_ID; Map2 m = held; if (t != heldTurn) { m = new Map2(); for (int i = 0; i < home.length; i++) { String h = home[i]; if (h != null && h.equals("RUS") && !europe(i) && "JAP".equals(who(CFG.game.getProvince(i).getCivID()))) holloway.engine.Kit.in(m, "RUS>JAP", () -> new int[2])[0]++; if (h == null || !BIG.contains(h) || !europe(i)) continue; int[] v = holloway.engine.Kit.in(m, h.equals("RUS") && lat[i] < 51.4f ? "RUS south" : h, () -> new int[2]); v[1]++; String w = who(CFG.game.getProvince(i).getCivID()); if (!h.equals(w)) { v[0]++; holloway.engine.Kit.in(m, h + ">" + w, () -> new int[2])[0]++; } } held = m; heldTurn = t; } return holloway.engine.Kit.or(m, s, new int[]{0, 1}); }
  private static final java.util.Map<String, float[]> HEART = new HashMap<>(); static { HEART.put("GER", new float[]{13.4f, 52.5f}); HEART.put("FRA", new float[]{2.4f, 48.7f}); HEART.put("RUS", new float[]{30.3f, 59.9f}); HEART.put("AUH", new float[]{16.4f, 48.2f}); HEART.put("ITA", new float[]{12.5f, 41.9f}); HEART.put("OTT", new float[]{29f, 41f}); HEART.put("BUL", new float[]{23.3f, 42.7f}); HEART.put("GRE", new float[]{23.7f, 38f}); HEART.put("GBR", new float[]{-.1f, 51.5f}); }

  private static float share(String s, int d) { return switch (s) {
    case "FRA" -> .3f; case "GER" -> d >= 191811 ? 1 : .11f; case "BEL" -> .97f; case "GBR", "POR", "USA", "JAP" -> 0;
    case "RUS" -> d >= 191711 ? .5f : d >= 191606 ? .24f : d >= 191505 ? .2f : .13f; case "AUH" -> d >= 191810 ? 1 : .32f; case "ITA" -> .35f;
    case "SER" -> d >= 191510 ? 1 : .6f; case "MNT" -> d >= 191512 ? 1 : .5f; case "ROM" -> .85f; case "BUL" -> d >= 191809 ? 1 : .3f; case "GRE" -> .35f; case "OTT" -> d >= 191810 ? 1 : .36f; default -> 1; }; }

  public static boolean beyond(int from, int p, int c) { try { if (!tag().equals("ww1_historical")) return false; if (home == null || home.length != CFG.game.getProvincesSize()) map1914(); Province q = CFG.game.getProvince(p); String s = home[p]; if (q.getSeaProvince() || s == null || s.equals("-")) return false; int o = q.getCivID();
      if (o > 0 && o != c && !CFG.game.getCiv(c).getControlledByPlayer() && !CFG.game.getCiv(o).getControlledByPlayer() && CFG.game.getCivsAtWar(o, c)) { int now = Game_Calendar.currentYear * 100 + Game_Calendar.currentMonth; String w = who(c); if (now >= 191407 && now <= 191810 && w != null && !w.equals(s)) { boolean europe = europe(p); if (w.equals("JAP") && lon[p] < 105 || w.equals("USA") && !(europe && lon[p] > 1 && lon[p] < 9)) return true; if (!BIG.contains(w)) { boolean f = feud(w, s, lon[p], lat[p]); if (BIG.contains(s) && !(f || s.equals("GER") && lat[p] < 10 && "SAF AST NZL".contains(w))) return true; if (!BIG.contains(s) && !f && (arabia(s) || arabia(w) || w.equals("SNU") || europe)) return true; } else if (!BIG.contains(s) && occupier(s, CENTRAL.contains(w), lon[p], lat[p]) == null) return true; } }
      if (o > 0 && o != c && !CFG.game.getCiv(c).getControlledByPlayer() && !CFG.game.getCiv(o).getControlledByPlayer() && CFG.game.getCivsAtWar(o, c)) { int now = Game_Calendar.currentYear * 100 + Game_Calendar.currentMonth; String w = String.valueOf(who(c)); if (now >= 191802 && now <= 192312 && (now >= 191811 || s.equals("RUS") && !CENTRAL.contains(w))) { float x = lon[p], y = lat[p]; if (s.equals("RUS")) { String now2 = String.valueOf(who(o)); if (w.equals("RUS") && now2.equals("SIB")) return now < 191905 && x > 52 || now < 191910 && x > 66 || now < 191912 && x > 80; if (w.equals("RUS") && now2.equals("DON")) return now < 191910; if (w.equals("SIB")) return x < 50; if (w.equals("DON")) return y > 52.8f; if (w.equals("JAP")) { lost("RUS"); int[] u = held.get("RUS>JAP"); return x < 106 || u != null && u[0] >= 12; } if (w.equals("POL")) return x > 31; if (w.equals("USA") || w.equals("GBR") || w.equals("FRA")) return true; } else if (s.equals("OTT")) { if (w.equals("GRE")) return x > 31.6f || y < 36.6f; if (w.equals("FRA")) return x < 34.2f || x > 39.4f || y > 38; if (!feud(w, s, x, y) && !w.equals("OTT")) return true; } else if (BIG.contains(s) && !w.equals(s)) return true; } }

      if (o > 0 && o != c && !CFG.game.getCiv(c).getControlledByPlayer() && CFG.game.getCivsAtWar(o, c)) { String w = String.valueOf(who(c)); int cap = CFG.game.getCiv(c).getCapitalProvinceID(); if (!BIG.contains(w) && !w.equals(s) && cap >= 0 && !(s.equals("GER") && "SAF AST NZL".contains(w))) { double a = (lon[cap] - lon[p]) * Math.cos(Math.toRadians(lat[p])), b = lat[cap] - lat[p]; if (a * a + b * b > 400) return true; }
        int now = Game_Calendar.currentYear * 100 + Game_Calendar.currentMonth; if (now >= 191409 && now < 191808 && entente(w) && "GER".equals(who(o)) && !CFG.game.getCiv(o).getControlledByPlayer() && (s.equals("BEL") && lon[p] > 3.1f && europe(p) || s.equals("FRA") && lat[p] > 49.45f && lon[p] > 3.4f && europe(p))) return true; }
      if (!BIG.contains(s)) return false;
      if (o <= 0 || o == c || CFG.game.getCiv(c).getControlledByPlayer() || CFG.game.getCiv(o).getControlledByPlayer() || !CFG.game.getCivsAtWar(o, c) || !s.equals(who(o))) return false; int d = Game_Calendar.currentYear * 100 + Game_Calendar.currentMonth; if (d < 191407 || d > 191812) return false; float x = lon[p], y = lat[p];
      if (!europe(p)) return s.equals("OTT") ? !arab(x, y, d) : (s.equals("USA") || s.equals("JAP") || s.equals("RUS")) && !(s.equals("RUS") && d >= 191801);
      if (CFG.game.getProvince(from).getSeaProvince()) return !(s.equals("OTT") && y > 39.7f && y < 40.6f && x < 27.4f && d >= 191504 && d <= 191512);
      float m = share(s, d); if (m >= 1) return false; float[] h = HEART.get(s); if (h != null) { double a = (x - h[0]) * Math.cos(Math.toRadians(y)), b = y - h[1]; if (a * a + b * b < (s.equals("FRA") ? 1.0 : s.equals("RUS") ? 9 : 2.6)) return true; }
      int[] v = lost(s.equals("RUS") && y < 51.4f ? "RUS south" : s); if (v[0] >= v[1] * m) return true; String k = s + ">" + who(c); int most = switch (k) { case "AUH>SER" -> 6; case "AUH>MNT" -> 2; case "GER>FRA" -> 8; case "GER>GBR", "GER>BEL" -> 5; case "GER>RUS" -> d < 191503 ? 8 : 4; case "AUH>ITA" -> 8; default -> 999; }; int[] u = holloway.engine.Kit.in(held, k, () -> new int[2]); if (u[0] >= most) return true; u[0]++; v[0]++; return false; } catch (Throwable t) { oops("front", t); return false; } }

  private static boolean arab(float x, float y, int d) { return d >= 191810 || d >= 191411 && x > 46 && y < 31.6f || d >= 191703 && x > 43 && y < 35 || d >= 191711 && x < 37 && y < 32.2f || d >= 191606 && y < 30; }

  public static boolean pointless(boolean player, int war) { return player || ww1(); }
  public static void offer(boolean b, int to, PeaceTreaty_GameData t) { if (!ww1()) DiplomacyManager.sendPeaceTreaty(b, to, t); }

  public static boolean tooSoon(PeaceTreaty_GameData t) { try { if (!tag().equals("ww1_historical")) return false; if (home == null || home.length != CFG.game.getProvincesSize()) map1914(); int d = Game_Calendar.currentYear * 100 + Game_Calendar.currentMonth, big = 0; if (d >= 191811 || d < 191407) return false; boolean out = false;
      for (Object l : new Object[]{t.lCivsData_Defenders, t.lCivsData_Aggressors}) for (PeaceTreaty_Civs q : (java.util.List<PeaceTreaty_Civs>) l) { if (CFG.game.getCiv(q.iCivID).getControlledByPlayer()) return false; String c = String.valueOf(who(q.iCivID)); if (c.equals("RUS") && d >= 191712 || c.equals("ROM") && d >= 191805) out = true; if ("GER AUH OTT BUL FRA GBR RUS ITA SER BEL ROM JAP USA MNT GRE POR".contains(c)) big++; }
      return big > 1 && !out; } catch (Throwable e) { oops("peace", e); return false; } }

  private static boolean theirs(String tag) { if (tag == null || !tag.startsWith("ww1_fall_") || !tag().equals("ww1_historical")) return false; if (home == null || home.length != CFG.game.getProvincesSize()) map1914(); String[] w = tag.toUpperCase().split("_"); if (w.length < 4 || !BIG.contains(w[2]) || !BIG.contains(w[3])) return false; String me = String.valueOf(who(CFG.game.getPlayer(CFG.PLAYER_TURNID).getCivID())); return !me.equals(w[2]) && !me.equals(w[3]); }
  private static java.util.HashMap<String, String[]> rails; private static final java.util.concurrent.ConcurrentHashMap<String, Integer> helped = new java.util.concurrent.ConcurrentHashMap<>();

  private static boolean needed(String tag, long now) { try { if (rails == null) { java.util.HashMap<String, String[]> m = new java.util.HashMap<>(); for (String l : Gdx.files.internal("holloway/rails_1914.txt").readString().split("\n")) { int k = l.indexOf(' '); if (k > 0) m.put(l.substring(0, k), l.substring(k + 1).trim().split(" ")); } rails = m; } if (home == null || home.length != CFG.game.getProvincesSize()) map1914();
      String[] r = rails.get(tag); if (r == null || now < Long.parseLong(r[0]) || now > Long.parseLong(r[1])) return false; String base = tag.replaceAll("_\\d$", ""); int t = Game_Calendar.TURN_ID; Integer last = helped.get(base); if (last != null && t >= last && t - last < 20) return false; boolean yes = switch (r[2]) { case "always" -> true; case "lost" -> { int[] v = lost(r[3]).clone(); if (r[3].equals("RUS")) { int[] w = lost("RUS south"); v[0] += w[0]; v[1] += w[1]; } yield v[0] * 100 > v[1] * Integer.parseInt(r[5]); } case "holds" -> { lost(r[3]); int[] u = held.get(r[3] + ">" + r[4]); yield (u == null ? 0 : u[0]) < Integer.parseInt(r[6]); } default -> false; }; if (yes) helped.put(base, t); return yes; } catch (Throwable x) { oops("rail " + tag, x); return false; } }
  private static final java.util.Set<String> ENDING = java.util.Set.of("ww1_ger_november", "ww1_end_dissolve", "ww1_tr_mudros", "ww1_bu_abdication");

  private static boolean winning(int c) { try { if (!CFG.game.getCiv(c).getControlledByPlayer()) return false; if (home == null || home.length != CFG.game.getProvincesSize()) map1914(); String w = who(c); int had = 0; for (String h : home) if (w.equals(h)) had++; return CFG.game.getCiv(c).getNumOfProvinces() >= had * .65; } catch (Throwable t) { return false; } }
  private static final java.util.Set<String> LATER = java.util.Set.of("RUS SIB", "RUS DON", "RUS POL", "RUS UPR", "RUS TCF", "RUS FIN", "RUS EST", "RUS LVA", "RUS LTU", "RUS JAP", "GRE OTT", "FRA OTT", "OTT TCF", "HEJ OTT", "HEJ NEJ", "HAI NEJ", "LTU POL", "POL UPR", "ITA SNU", "AFG GBR", "AFG IND", "OMI OMN", "SPA MOR", "MEX SON");

  private static boolean noWar(String a, String b, int d) { if (a == null || b == null) return false; if ("CHI FEN SIC GDC GAN GZH YUN GXC SHX XIN MAC".contains(a) && "CHI FEN SIC GDC GAN GZH YUN GXC SHX XIN MAC".contains(b)) return false; if (a.equals(b)) return true; String k = a.compareTo(b) < 0 ? a + " " + b : b + " " + a; if (!LATER.contains(k) && !LATER.contains(k.substring(4) + " " + k.substring(0, 3))) return true; return k.equals("FRA OTT") && d > 192110 || k.equals("GRE OTT") && d > 192210 || k.equals("JAP RUS") && d > 192210 || k.equals("POL RUS") && d > 192103 || k.startsWith("AFG") && d > 191908; }
  private static final String BIG = "GER AUH OTT BUL FRA GBR RUS ITA SER BEL ROM JAP USA MNT GRE POR";

  public static boolean allies(int a, int b) { try { if (!tag().equals("ww1_historical") || CFG.game.getCiv(a).getControlledByPlayer() || CFG.game.getCiv(b).getControlledByPlayer()) return false; if (home == null || home.length != CFG.game.getProvincesSize()) map1914(); int d = Game_Calendar.currentYear * 100 + Game_Calendar.currentMonth; String x = who(a), y = who(b); if (d >= 191812 && d <= 192312) return noWar(x, y, d); if (d > 192012 || x == null || y == null || !BIG.contains(x) || !BIG.contains(y)) return false; if (d >= 191711 && (x.equals("RUS") || y.equals("RUS"))) return false; return CENTRAL.contains(x) == CENTRAL.contains(y); } catch (Throwable t) { oops("allies", t); return false; } }

  private static void camps() { if (!tag().equals("ww1_historical")) return; if (home == null || home.length != CFG.game.getProvincesSize()) map1914(); int d = Game_Calendar.currentYear * 100 + Game_Calendar.currentMonth; boolean italy = d < 191505, later = d >= 191812 && d <= 192312; java.util.ArrayList<Integer> L = new java.util.ArrayList<>(); for (int c = 1, n = CFG.game.getCivsSize(); c < n; c++) { String w = who(c); if (w != null && (later || BIG.contains(w)) && CFG.game.getCiv(c).getNumOfProvinces() > 0 && CFG.game.getCiv(c).isAtWar()) L.add(c); }
    for (int a : L) for (int b : L) if (a < b && CFG.game.getCivsAtWar(a, b) && (allies(a, b) || italy && ("ITA".equals(who(a)) || "ITA".equals(who(b))) && !CFG.game.getCiv(a).getControlledByPlayer() && !CFG.game.getCiv(b).getControlledByPlayer())) { CFG.game.whitePeace(a, b); if (later) CFG.game.setCivTruce(a, b, 400); }
    if (later) settle(); if (d >= 191911 && d <= 192312) { int gb = own("GBR"), fr = own("FRA"); if (fr > 0 && !CFG.game.getCiv(fr).getControlledByPlayer()) give(fr, i -> { if (!"OTT".equals(home[i]) && !"LEB".equals(home[i]) || lat[i] < 32.9f || lat[i] > 36.7f || lon[i] < 35 || lon[i] > 41.9f) return false; int o = CFG.game.getProvince(i).getCivID(); if (CFG.game.getCiv(o).getControlledByPlayer()) return false; String w = String.valueOf(who(o)); return o == gb || w.equals("OTT") || w.equals("LEB") || w.equals("HEJ") && d >= 192008; }); } }

  private static void settle() { java.util.TreeMap<Long, java.util.List<Integer>> m = new java.util.TreeMap<>(); for (int i = 0; i < home.length; i++) { Province p = CFG.game.getProvince(i); if (p.getSeaProvince()) continue; int o = p.getCivID(), t = p.getTrueOwnerOfProvince(); if (o <= 0 || t <= 0 || o == t || CFG.game.getCiv(o).getControlledByPlayer() || CFG.game.getCivsAtWar(o, t)) continue; holloway.engine.Kit.in(m, (long) t << 32 | o, () -> new java.util.ArrayList<>()).add(i); } for (var e : m.entrySet()) { Event_Outcome_ChangeOwner q = new Event_Outcome_ChangeOwner(); q.setCivID((int) (e.getKey() >> 32)); q.setCivID2((int) (long) e.getKey()); q.setProvinces(e.getValue()); q.outcomeAction(); } }
  private static void give(int to, holloway.engine.Kit.Which which) { java.util.TreeMap<Integer, java.util.List<Integer>> by = new java.util.TreeMap<>(); for (int i = 0; i < CFG.game.getProvincesSize(); i++) { Province p = CFG.game.getProvince(i); if (!p.getSeaProvince() && p.getCivID() > 0 && p.getCivID() != to && which.test(i)) holloway.engine.Kit.in(by, p.getCivID(), () -> new java.util.ArrayList<>()).add(i); } for (var e : by.entrySet()) { Event_Outcome_ChangeOwner o = new Event_Outcome_ChangeOwner(); o.setCivID(to); o.setCivID2(e.getKey()); o.setProvinces(e.getValue()); o.outcomeAction(); } }

  private static void colonies(int ger) { java.util.HashMap<String, Integer> id = new java.util.HashMap<>(); for (int c = CFG.game.getCivsSize() - 1; c > 0; c--) if (who(c) != null && CFG.game.getCiv(c).getNumOfProvinces() > 0) id.put(who(c), c); java.util.HashSet<String> to = new java.util.HashSet<>(); for (int i = 0; i < home.length; i++) if ("GER".equals(home[i]) && !(lat[i] > 45 && lon[i] < 30)) to.add(occupier("GER", false, lon[i], lat[i])); for (String w : to) { Integer t = id.get(w); if (t == null) continue; give(t, i -> "GER".equals(home[i]) && !(lat[i] > 45 && lon[i] < 30) && w.equals(occupier("GER", false, lon[i], lat[i])) && !CFG.game.getCiv(CFG.game.getProvince(i).getCivID()).getControlledByPlayer()); for (int i = 0; i < home.length; i++) if ("GER".equals(home[i]) && !(lat[i] > 45 && lon[i] < 30) && CFG.game.getProvince(i).getCivID() == t) CFG.game.getProvince(i).setTrueOwnerOfProvince(t); }
    for (String z : new String[]{"RWN", "URU"}) { Integer r = id.get(z), b = id.get("BEL"); if (r != null && b != null) CFG.game.setVassal_OfCiv(b, r); if (b != null) { give(b, i -> z.equals(home[i]) && r == null); for (int i = 0; i < home.length; i++) if (z.equals(home[i]) && CFG.game.getProvince(i).getCivID() == b) CFG.game.getProvince(i).setTrueOwnerOfProvince(b); } } }

  private static void goHome() { for (String s : new String[]{"FRA", "BEL", "SER", "ROM", "ITA", "MNT", "GRE", "LUX"}) for (int c = 1, n = CFG.game.getCivsSize(); c < n; c++) if (s.equals(who(c))) { give(c, i -> { if (!s.equals(home[i]) || lat[i] < 35 || lon[i] > 45 || lon[i] < -12) return false; int o = CFG.game.getProvince(i).getCivID(); String w = who(o); return w != null && BIG.contains(w) && !CFG.game.getCiv(o).getControlledByPlayer(); }); break; } }
  private static final String[][] ENDS = {{"GER", "ww1_ger_november_0", "191903"}, {"AUH", "ww1_end_dissolve_0", "191903"}, {"OTT", "ww1_tr_mudros_0", "191903"}, {"BUL", "ww1_bu_abdication_0", "191903"}, {"RUS", "ww1_rus_brest_0", "191808"}};
  private static final java.util.List<String> CENTRAL = java.util.List.of("GER", "AUH", "OTT", "BUL");

  private static void armistice() { if (home == null || home.length != CFG.game.getProvincesSize()) map1914(); int d = Game_Calendar.currentYear * 100 + Game_Calendar.currentMonth; if (d < 191802 || d > 191903) return;
    for (String[] z : ENDS) { if (d > Integer.parseInt(z[2])) continue; for (int c = 1, n = CFG.game.getCivsSize(); c < n; c++) { if (!z[0].equals(who(c)) || !CFG.game.getCiv(c).getEvent_TookDecision(z[1])) continue;
        if (z[0].equals("GER")) { int g = c; give(c, i -> { int o = CFG.game.getProvince(i).getCivID(); return "GER".equals(home[i]) && lat[i] > 45 && CFG.game.getCivsAtWar(g, o) && !CFG.game.getCiv(o).getControlledByPlayer(); }); if (d <= 191812) goHome(); colonies(c); }
        for (int o = 1; o < n; o++) { if (o == c || !CFG.game.getCivsAtWar(c, o)) continue; String w = who(o); if (w == null || z[0].equals("RUS") && !CENTRAL.contains(w)) continue; CFG.game.whitePeace(c, o); CFG.game.setCivTruce(c, o, 40); } } } }

  private static boolean underdog(Civilization c) { try { return ww1() && c.getControlledByPlayer() && Game_Calendar.currentYear < 1920 && home != null && CENTRAL.contains(String.valueOf(who(c.getCivID()))); } catch (Throwable t) { return false; } }
  public static float fight(float v, Civilization c) { return underdog(c) ? v + .2f : v; }

  private static int find(String s) { s = s.trim().toLowerCase(); if (s.equals("me")) return CFG.game.getPlayer(CFG.PLAYER_TURNID).getCivID(); int part = -1; for (int i = 1; i < CFG.game.getCivsSize(); i++) { if (CFG.game.getCiv(i).getNumOfProvinces() == 0) continue; String n = CFG.game.getCiv(i).getCivName().toLowerCase(); if (n.equals(s) || String.valueOf(who(i)).toLowerCase().equals(s)) return i; if (part < 0 && (n.startsWith(s) || n.contains(s))) part = i; } return part; }
  private static void tell(String s) { Commands.addMessage(s); }

  static int annex(int from, int to) { java.util.TreeMap<Integer, java.util.List<Integer>> by = new java.util.TreeMap<>(); int k = 0; for (int i = 0; i < CFG.game.getProvincesSize(); i++) { Province p = CFG.game.getProvince(i); if (p.getSeaProvince() || p.getCivID() <= 0 || p.getCivID() != from && p.getTrueOwnerOfProvince() != from) continue; if (p.getArmyCivID(from) > 0) p.updateArmy(from, 0); holloway.engine.Kit.in(by, p.getCivID(), () -> new java.util.ArrayList<>()).add(i); k++; }
    for (var e : by.entrySet()) { if (e.getKey() == to) { for (int i : e.getValue()) CFG.game.getProvince(i).setTrueOwnerOfProvince(to); continue; } Event_Outcome_ChangeOwner o = new Event_Outcome_ChangeOwner(); o.setCivID(to); o.setCivID2(e.getKey()); o.setProvinces(e.getValue()); o.outcomeAction(); } coresOf(to); return k; }
  public static boolean console(String line) { try { String[] w = line.trim().split("\\s+", 2); String c = w[0].toLowerCase(), a = w.length > 1 ? w[1].trim() : ""; if (home == null || home.length != CFG.game.getProvincesSize()) map1914(); int me = CFG.game.getPlayer(CFG.PLAYER_TURNID).getCivID();
      switch (c) {
        case "help", "commands" -> { tell("annex <country>   or   annex <country> to <country>"); tell("vassal <country>   free <country>   core"); tell("peaceall   event <part of its title>"); return false; }
        case "annex" -> { String[] q = a.split("(?i)\\s+to\\s+"); int f = find(q[0]), t = q.length > 1 ? find(q[1]) : me; if (f < 0 || t < 0 || f == t) tell("No such country: " + a); else { String n = CFG.game.getCiv(f).getCivName(); tell(n + " annexed by " + CFG.game.getCiv(t).getCivName() + ", " + annex(f, t) + " provinces"); } }
        case "vassal" -> { int f = find(a); if (f < 0 || f == me) tell("No such country: " + a); else { CFG.game.whitePeace(me, f); CFG.game.setVassal_OfCiv(me, f); tell(CFG.game.getCiv(f).getCivName() + " is now your vassal"); } }
        case "free" -> { int f = find(a); if (f < 0) tell("No such country: " + a); else { CFG.game.getCiv(f).setPuppetOfCivID(f); tell(CFG.game.getCiv(f).getCivName() + " is independent"); } }
        case "core" -> { coresOf(me); tell("All your land is core land"); }
        case "peaceall" -> { int k = 0; for (int i = 1; i < CFG.game.getCivsSize(); i++) if (i != me && CFG.game.getCivsAtWar(me, i)) { CFG.game.whitePeace(me, i); CFG.game.setCivTruce(me, i, 40); k++; } tell("Peace with " + k + " countries"); }
        case "event" -> { int hit = -1; for (int i = 0; i < CFG.eventsManager.getEventsSize() && hit < 0; i++) if (!a.isEmpty() && CFG.eventsManager.getEvent(i).getEventName().toLowerCase().contains(a.toLowerCase())) hit = i; if (hit < 0) tell("No such event: " + a); else { Event_GameData e = CFG.eventsManager.getEvent(hit); CFG.eventsManager.tryRunEvent(hit); Civilization v = CFG.game.getCiv(e.getCivID()); tell(e.getEventName() + " for " + v.getCivName()); v.runNextEvent(); } }
        default -> { return false; } }
      return true; } catch (Throwable t) { oops("console", t); return false; } }

  public static boolean spared(Event_Outcome_Occupy o) { try { int c = o.getCivID2(); return ww1() && c > 0 && CFG.game.getCiv(c).getControlledByPlayer() && o.getProvinces().size() > 1; } catch (Throwable t) { return false; } }

  public static boolean sparedLand(Event_Outcome_ChangeOwner o) { boolean no = sparedHere(o); if (!no && ww1()) try { int from = o.getCivID2(), to = o.getCivID(); if (from > 0 && to > 0) for (int i : o.getProvinces()) { Province p = CFG.game.getProvince(i); if (p.getCivID() != from && p.getTrueOwnerOfProvince() == from) p.setTrueOwnerOfProvince(to); } } catch (Throwable t) { oops("land", t); } return no; }
  private static boolean sparedHere(Event_Outcome_ChangeOwner o) { try { int c = o.getCivID2(); if (!ww1() || c <= 0 || !CFG.game.getCiv(c).getControlledByPlayer()) return false; if (home == null || home.length != CFG.game.getProvincesSize()) map1914(); String a = String.valueOf(who(c)), b = String.valueOf(who(o.getCivID())); return a.equals("MEX") && b.equals("SON") || a.equals("SON") && b.equals("MEX"); } catch (Throwable t) { return false; } }
  private static long small;
  public static boolean later() { long n = System.currentTimeMillis(); try { if (CFG.menuManager.getInGameView() && n - small < 4000) return true; } catch (Throwable t) { } small = n; return false; }

  public static float bonus(float v) { return ww1() ? Math.max(-.25f, Math.min(.25f, v)) : v; }

  public static float tax(int p, float v) { float t = share(p, v); try { if (rich == null) return t; float l = CFG.game.getCiv(CFG.game.getProvince(p).getCivID()).getTaxationLevel(); return l > .12f ? t * (float) Math.pow(.12f / l, .6f) : t; } catch (Throwable e) { return t; } }

  public static int balance(int c, int b) { if (!ww1()) return b; if (b > 0 && underdog(CFG.game.getCiv(c))) b = Math.round(b * 1.6f); if (b > 1000) return 1000 + Math.round((b - 1000) * .1f); if (b < 900) try { Civilization v = CFG.game.getCiv(c); if (!v.getControlledByPlayer()) { if (v.isAtWar() && home != null && (BIG.contains(String.valueOf(who(c))) || fresh(c))) return Math.max(b, 900); if (b < 60 && v.getMoney() < 0) return 60; } } catch (Throwable e) { } return b; }

  private static boolean fresh(int c) { String w = home == null ? null : who(c); return w != null && (w.equals("SIB") || w.equals("DON") || w.equals("POL")); }

  public static float upkeep(float v, int p, int n, int c) { if (!ww1()) return v; try { Civilization x = CFG.game.getCiv(c); float k = x.isAtWar() ? fresh(c) ? .12f : 1 : 2; if (underdog(x)) k *= .7f; if (n > 0 && x.getCapitalProvinceID() == p) return v * k * Math.max(0, n - 2750) / n; return v * k; } catch (Throwable t) { return v * 2; } }

  public static float cost(int p, float v) { float c = share(p, v); try { if (rich == null) return v; int cap = CFG.game.getCiv(CFG.game.getProvince(p).getCivID()).getCapitalProvinceID(); return cap >= 0 && cap < rich.length && rich[cap] > .7f ? Math.max(c, v * .8f) : c; } catch (Throwable e) { return c; } }

  static boolean clicked; private static Overlay o() { return Start.over; } public static boolean globe() { return o().active(); }
  public static boolean world(com.badlogic.gdx.graphics.g2d.SpriteBatch b, int part) { if (!globe()) return false; if (part == 0) o().world(b); return globe(); }
  public static boolean hit(int p) { return p == o().picked(); } public static int seen(int p) { return globe() && o().picked() >= 0 ? o().picked() : p; }

  public static boolean select(Game g) { if (!globe() || CFG.chooseProvinceMode || o().picked() < 0) return false; g.setActiveProvinceID(o().picked()); choose(g); return true; }

  private static int chosen = -1; static void watchPicker() { Game g = CFG.game; int p = g.getActiveProvinceID(); if (p == chosen) return; chosen = p; if (p >= 0 && !g.getProvince(p).getSeaProvince()) choose(g); }
  private static void choose(Game g) { if (!CFG.menuManager.getInCreateNewGame() || g.getPlayersSize() != 1 || g.getActiveProvinceID() < 0) return; int c = g.getProvince(g.getActiveProvinceID()).getCivID(); if (c <= 0 || g.getCiv(c).getNumOfProvinces() <= 0 || g.getPlayer(0).getCivID() == c) return; g.getPlayer(0).setCivID(c); g.getPlayer(0).loadPlayersFlag(); }
  public static void jumped() { if (globe()) o().jumped(); } public static int hover() { return o().hover(); }
  public static void look(int p) { if (globe()) o().look(p); }
  public static void down(int x, int y) { if (globe()) o().mapDown(x, y); } public static boolean drag(int x, int y) { if (!globe()) return false; o().mapDrag(x, y); return true; } public static boolean up(int x, int y) { if (!globe()) return false; boolean turned = o().mapUp(x, y); clicked = !turned; return turned; }
  public static boolean paint(Province p, com.badlogic.gdx.graphics.g2d.SpriteBatch b) { return o().paint(p, b); } public static boolean minimap(Map_BG m) { return globe() && o().minimap(m); }
  public static boolean zoom() { if (!globe()) return false; o().wheel(Start.wheel == 0 ? 1 : Start.wheel); return true; }
  private static float gap(int[] a, int[] b) { float r = (a[0] + b[0]) / 2f, x = a[0] - b[0], y = a[1] - b[1], z = a[2] - b[2]; return (float) Math.sqrt((2 + r / 256) * x * x + 4 * y * y + (2 + (255 - r) / 256) * z * z); }

  static void colours(Game g) { java.util.List<Integer> o = new ArrayList<>(); for (int i = 1; i < g.getCivsSize(); i++) o.add(i); java.util.Collections.sort(o, (a, b) -> g.getCiv(b).getNumOfProvinces() - g.getCiv(a).getNumOfProvinces()); java.util.List<int[]> used = new ArrayList<>(); int changed = 0; for (int i : o) { Civilization c = g.getCiv(i); int[] w = {c.getR(), c.getG(), c.getB()}, best = w; float need = c.getNumOfProvinces() > 0 ? 62 : 34; if (near(w, used) < need) { float score = -1e9f; for (int h = 0; h < 48; h++) for (int s = 0; s < 3; s++) for (int l = 0; l < 5; l++) { int k = holloway.engine.Kit.colour(h / 48f, .38f + s * .24f, .34f + l * .14f); int[] t = {k >> 16 & 255, k >> 8 & 255, k & 255}; float n = near(t, used), v = Math.min(n, need) * 100 - gap(t, w) * .5f; if (v > score) { score = v; best = t; } } c.setR(best[0]); c.setG(best[1]); c.setB(best[2]); changed++; } used.add(best); } System.out.println("Holloway colours made different: " + changed); }
  private static float near(int[] a, java.util.List<int[]> u) { float m = 1e9f; for (int[] b : u) m = Math.min(m, gap(a, b)); return m; } private static int coloured = -1;
  private static int sum(Game g) { int k = g.getCivsSize(); for (int i = 1; i < g.getCivsSize(); i++) { Civilization c = g.getCiv(i); k = k * 31 + (c.getR() << 16 | c.getG() << 8 | c.getB()); } return k; }

  static void checkColours() { Game g = CFG.game; if (g == null || !ww1() || g.getCivsSize() < 3 || sum(g) == coloured) return; colours(g); coloured = sum(g); CFG.map.getMapBG().disposeMinimapOfCivilizations(); }
  private static boolean opened;

  @SuppressWarnings("unchecked") public static void song(SoundsManager m) { if (opened) return; try { java.lang.reflect.Field l = SoundsManager.class.getDeclaredField("lTitles"), i = SoundsManager.class.getDeclaredField("iCurrentMusicID"); l.setAccessible(true); i.setAccessible(true); java.util.List<String> t = (java.util.List<String>) l.get(m); int k = t.indexOf("God_Save_the_King.mp3"); if (k < 0) return; int now = Math.max(0, Math.min(t.size() - 1, i.getInt(m))), next = (now + 1) % t.size(); java.util.Collections.swap(t, k, now); if (next != now) t.add(next, t.get(now)); } catch (ReflectiveOperationException e) { System.out.println("Holloway music: " + e); } }

  @SuppressWarnings("unchecked") public static void played(SoundsManager m) { if (opened) return; opened = true; try { java.lang.reflect.Field l = SoundsManager.class.getDeclaredField("lTitles"); l.setAccessible(true); java.util.List<String> t = (java.util.List<String>) l.get(m); int a = t.indexOf("God_Save_the_King.mp3"), b = t.lastIndexOf("God_Save_the_King.mp3"); if (a != b) t.remove(b); } catch (ReflectiveOperationException e) { } }
  public static String presenter() { return "Ilúvatar"; }
  private static java.util.Map<String, LeaderOfCiv_GameData> rulers; private static java.util.HashMap<String, java.util.TreeMap<Integer, LeaderOfCiv_GameData>> dated = new java.util.HashMap<>();

  public static boolean settle(boolean v) { return v && !ww1(); }

  public static boolean ruled(Game g) { if (rulers == null || !ww1()) return false; leaders(g); return true; }

  public static void leaders(Game g) { try { if (!ww1()) return; java.util.Map<String, LeaderOfCiv_GameData> m = rulers; if (m == null) { m = new HashMap<>(); for (String f : Gdx.files.internal("game/leaders/Age_of_Civilizations").readString().split(";")) if (f.startsWith("ww1_")) try (ObjectInputStream in = new ObjectInputStream(Gdx.files.internal("game/leaders/" + f).read())) { Leader_GameData d = (Leader_GameData) in.readObject(); for (int i = 0; i < d.getCivsSize(); i++) m.put(d.getCiv(i).replace("w:", ""), d.getLeaderOfCiv()); } java.util.HashMap<String, java.util.TreeMap<Integer, LeaderOfCiv_GameData>> dd = new java.util.HashMap<>(); for (var z : m.entrySet()) { int k = z.getKey().indexOf('#'); if (k > 0) holloway.engine.Kit.in(dd, z.getKey().substring(0, k), () -> new java.util.TreeMap<>()).put(Integer.parseInt(z.getKey().substring(k + 1)), z.getValue()); } dated = dd; rulers = m; }
      for (int i = 1; i < g.getCivsSize(); i++) { String q = g.getCiv(i).getCivTag(); LeaderOfCiv_GameData l = m.get(q); int day = Game_Calendar.currentYear * 10000 + Game_Calendar.currentMonth * 100 + Game_Calendar.currentDay; for (var z : holloway.engine.Kit.or(dated, q, new java.util.TreeMap<>()).entrySet()) if (day >= z.getKey()) l = z.getValue(); if (l == null && Game_Calendar.TURN_ID > 1) { l = m.get(q.split("_")[0]); if (l == null) continue; } g.getCiv(i).civGameData.leaderData = l; }

      if (tag().equals("ww1_historical") && Game_Calendar.TURN_ID <= 1) Game_Calendar.AI_AGGRESSIVNESS = 0f; } catch (Throwable t) { System.out.println("Holloway leaders: " + t); } }
}
