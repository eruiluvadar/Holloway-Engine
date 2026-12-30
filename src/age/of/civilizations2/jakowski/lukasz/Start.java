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
import com.badlogic.gdx.*;

public final class Start extends AoCGame { static int wide = 1296, high = 720; static Start self; public Start(LinkHandler l) { super(l); self = this; } @Override public void create() { try { Boot.enter(); } catch (Exception e) { System.out.println("Holloway folder: " + e); } holloway.engine.SafeGL g = new holloway.engine.SafeGL(Gdx.graphics.getGL20()); Gdx.graphics.setGL20(g); Gdx.gl20 = g; Gdx.gl = g; super.create(); }
    static final Overlay over = new Overlay();
    @Override public void render() { try { over.keepAwake(); } catch (Throwable t) { } super.render(); try { over.draw(); } catch (Throwable t) { System.out.println("Holloway overlay: " + t); } }
    @Override public boolean keyDown(int k) { return over.key(k) || super.keyDown(k); }
    static float wheel;
    @Override public boolean touchUp(int x, int y, int p, int b) { try { return super.touchUp(x, y, p, b); } finally { if (Holloway.clicked) { Holloway.clicked = false; over.after(); } } }
    @Override public boolean scrolled(float x, float y) { wheel = y; return super.scrolled(x, y); } }
