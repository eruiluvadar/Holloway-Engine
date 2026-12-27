/*******************************************************************************
 * Copyright 2011 See AUTHORS file.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 ******************************************************************************/

package com.badlogic.gdx.utils;

import java.nio.Buffer;
import java.nio.ByteBuffer;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Pixmap.Blending;
import com.badlogic.gdx.graphics.Pixmap.Format;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;

public final class ScreenUtils {

	public static void clear (Color color) {
		clear(color.r, color.g, color.b, color.a, false);
	}

	public static void clear (float r, float g, float b, float a) {
		clear(r, g, b, a, false);
	}

	public static void clear (Color color, boolean clearDepth) {
		clear(color.r, color.g, color.b, color.a, clearDepth);
	}

	public static void clear (float r, float g, float b, float a, boolean clearDepth) {
		clear(r, g, b, a, clearDepth, false);
	}

	public static void clear (float r, float g, float b, float a, boolean clearDepth, boolean applyAntialiasing) {
		Gdx.gl.glClearColor(r, g, b, a);
		int mask = GL20.GL_COLOR_BUFFER_BIT;
		if (clearDepth) mask = mask | GL20.GL_DEPTH_BUFFER_BIT;
		if (applyAntialiasing && Gdx.graphics.getBufferFormat().coverageSampling) mask = mask | GL20.GL_COVERAGE_BUFFER_BIT_NV;
		Gdx.gl.glClear(mask);
	}

	public static TextureRegion getFrameBufferTexture () {
		final int w = Gdx.graphics.getBackBufferWidth();
		final int h = Gdx.graphics.getBackBufferHeight();
		return getFrameBufferTexture(0, 0, w, h);
	}

	public static TextureRegion getFrameBufferTexture (int x, int y, int w, int h) {
		final int potW = MathUtils.nextPowerOfTwo(w);
		final int potH = MathUtils.nextPowerOfTwo(h);

		final Pixmap pixmap = Pixmap.createFromFrameBuffer(x, y, w, h);
		final Pixmap potPixmap = new Pixmap(potW, potH, Format.RGBA8888);
		potPixmap.setBlending(Blending.None);
		potPixmap.drawPixmap(pixmap, 0, 0);
		Texture texture = new Texture(potPixmap);
		TextureRegion textureRegion = new TextureRegion(texture, 0, h, w, -h);
		potPixmap.dispose();
		pixmap.dispose();

		return textureRegion;
	}

	@Deprecated
	public static Pixmap getFrameBufferPixmap (int x, int y, int w, int h) {
		float k = Gdx.graphics.getBackBufferWidth() / (float)Math.max(1, Gdx.graphics.getWidth());
		if (k <= 1.01f) return Pixmap.createFromFrameBuffer(x, y, w, h);
		Pixmap big = Pixmap.createFromFrameBuffer(Math.round(x * k), Math.round(y * k), Math.round(w * k), Math.round(h * k)), small = new Pixmap(w, h, big.getFormat());
		small.setBlending(Pixmap.Blending.None); small.setFilter(Pixmap.Filter.BiLinear); small.drawPixmap(big, 0, 0, big.getWidth(), big.getHeight(), 0, 0, w, h); big.dispose(); return small;
	}

	public static byte[] getFrameBufferPixels (boolean flipY) {
		final int w = Gdx.graphics.getBackBufferWidth();
		final int h = Gdx.graphics.getBackBufferHeight();
		return getFrameBufferPixels(0, 0, w, h, flipY);
	}

	public static byte[] getFrameBufferPixels (int x, int y, int w, int h, boolean flipY) {
		Gdx.gl.glPixelStorei(GL20.GL_PACK_ALIGNMENT, 1);
		final ByteBuffer pixels = BufferUtils.newByteBuffer(w * h * 4);
		Gdx.gl.glReadPixels(x, y, w, h, GL20.GL_RGBA, GL20.GL_UNSIGNED_BYTE, pixels);
		final int numBytes = w * h * 4;
		byte[] lines = new byte[numBytes];
		if (flipY) {
			final int numBytesPerLine = w * 4;
			for (int i = 0; i < h; i++) {
				((Buffer)pixels).position((h - i - 1) * numBytesPerLine);
				pixels.get(lines, i * numBytesPerLine, numBytesPerLine);
			}
		} else {
			((Buffer)pixels).clear();
			pixels.get(lines);
		}
		return lines;

	}
}
