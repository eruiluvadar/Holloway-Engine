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
import com.badlogic.gdx.Gdx; import java.util.concurrent.*; import java.util.concurrent.atomic.AtomicLong;

public final class MainThread { public static final AtomicLong moved = new AtomicLong();
  static <T> T run(Callable<T> c) { FutureTask<T> f = new FutureTask<>(c); moved.incrementAndGet(); Gdx.app.postRunnable(f); try { return f.get(30, TimeUnit.SECONDS); } catch (ExecutionException e) { throw new RuntimeException(e.getCause()); } catch (Exception e) { throw new RuntimeException("graphics thread did not answer", e); } } }
