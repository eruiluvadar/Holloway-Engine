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

public final class SafeGL implements com.badlogic.gdx.graphics.GL20 {
  private final com.badlogic.gdx.graphics.GL20 g; private final Thread main = Thread.currentThread();
  private final ThreadLocal<Integer> mine = new ThreadLocal<Integer>() { @Override protected Integer initialValue() { return 0; } }; private final java.nio.IntBuffer old = com.badlogic.gdx.utils.BufferUtils.newIntBuffer(16);

  private <T> T own(java.util.concurrent.Callable<T> c) { final int t = mine.get(); return MainThread.run(() -> { old.clear(); g.glGetIntegerv(GL_TEXTURE_BINDING_2D, old); int before = old.get(0); if (t != 0) g.glBindTexture(GL_TEXTURE_2D, t); try { return c.call(); } finally { g.glBindTexture(GL_TEXTURE_2D, before); g.glPixelStorei(GL_UNPACK_ALIGNMENT, 4); } }); }
  public SafeGL(com.badlogic.gdx.graphics.GL20 g) { this.g = g; }
  public void glGetFramebufferAttachmentParameteriv(int a0, int a1, int a2, java.nio.IntBuffer a3) { if (Thread.currentThread() == main) { g.glGetFramebufferAttachmentParameteriv(a0, a1, a2, a3); return; } own(() -> { g.glGetFramebufferAttachmentParameteriv(a0, a1, a2, a3); return null; }); }
  public void glBindTexture(int a0, int a1) { if (Thread.currentThread() == main) { g.glBindTexture(a0, a1); return; } mine.set(a1); return; }
  public void glActiveTexture(int a0) { if (Thread.currentThread() == main) { g.glActiveTexture(a0); return; } own(() -> { g.glActiveTexture(a0); return null; }); }
  public void glBlendFunc(int a0, int a1) { if (Thread.currentThread() == main) { g.glBlendFunc(a0, a1); return; } own(() -> { g.glBlendFunc(a0, a1); return null; }); }
  public void glClear(int a0) { if (Thread.currentThread() == main) { g.glClear(a0); return; } own(() -> { g.glClear(a0); return null; }); }
  public void glClearColor(float a0, float a1, float a2, float a3) { if (Thread.currentThread() == main) { g.glClearColor(a0, a1, a2, a3); return; } own(() -> { g.glClearColor(a0, a1, a2, a3); return null; }); }
  public void glClearDepthf(float a0) { if (Thread.currentThread() == main) { g.glClearDepthf(a0); return; } own(() -> { g.glClearDepthf(a0); return null; }); }
  public void glClearStencil(int a0) { if (Thread.currentThread() == main) { g.glClearStencil(a0); return; } own(() -> { g.glClearStencil(a0); return null; }); }
  public void glColorMask(boolean a0, boolean a1, boolean a2, boolean a3) { if (Thread.currentThread() == main) { g.glColorMask(a0, a1, a2, a3); return; } own(() -> { g.glColorMask(a0, a1, a2, a3); return null; }); }
  public void glCopyTexImage2D(int a0, int a1, int a2, int a3, int a4, int a5, int a6, int a7) { if (Thread.currentThread() == main) { g.glCopyTexImage2D(a0, a1, a2, a3, a4, a5, a6, a7); return; } own(() -> { g.glCopyTexImage2D(a0, a1, a2, a3, a4, a5, a6, a7); return null; }); }
  public void glCullFace(int a0) { if (Thread.currentThread() == main) { g.glCullFace(a0); return; } own(() -> { g.glCullFace(a0); return null; }); }
  public void glDeleteTextures(int a0, java.nio.IntBuffer a1) { if (Thread.currentThread() == main) { g.glDeleteTextures(a0, a1); return; } own(() -> { g.glDeleteTextures(a0, a1); return null; }); }
  public void glDeleteTexture(int a0) { if (Thread.currentThread() == main) { g.glDeleteTexture(a0); return; } own(() -> { g.glDeleteTexture(a0); return null; }); }
  public void glDepthFunc(int a0) { if (Thread.currentThread() == main) { g.glDepthFunc(a0); return; } own(() -> { g.glDepthFunc(a0); return null; }); }
  public void glDepthMask(boolean a0) { if (Thread.currentThread() == main) { g.glDepthMask(a0); return; } own(() -> { g.glDepthMask(a0); return null; }); }
  public void glDepthRangef(float a0, float a1) { if (Thread.currentThread() == main) { g.glDepthRangef(a0, a1); return; } own(() -> { g.glDepthRangef(a0, a1); return null; }); }
  public void glDisable(int a0) { if (Thread.currentThread() == main) { g.glDisable(a0); return; } own(() -> { g.glDisable(a0); return null; }); }
  public void glDrawArrays(int a0, int a1, int a2) { if (Thread.currentThread() == main) { g.glDrawArrays(a0, a1, a2); return; } own(() -> { g.glDrawArrays(a0, a1, a2); return null; }); }
  public void glDrawElements(int a0, int a1, int a2, java.nio.Buffer a3) { if (Thread.currentThread() == main) { g.glDrawElements(a0, a1, a2, a3); return; } own(() -> { g.glDrawElements(a0, a1, a2, a3); return null; }); }
  public void glDrawElements(int a0, int a1, int a2, int a3) { if (Thread.currentThread() == main) { g.glDrawElements(a0, a1, a2, a3); return; } own(() -> { g.glDrawElements(a0, a1, a2, a3); return null; }); }
  public void glEnable(int a0) { if (Thread.currentThread() == main) { g.glEnable(a0); return; } own(() -> { g.glEnable(a0); return null; }); }
  public void glFinish() { if (Thread.currentThread() == main) { g.glFinish(); return; } own(() -> { g.glFinish(); return null; }); }
  public void glFlush() { if (Thread.currentThread() == main) { g.glFlush(); return; } own(() -> { g.glFlush(); return null; }); }
  public void glFrontFace(int a0) { if (Thread.currentThread() == main) { g.glFrontFace(a0); return; } own(() -> { g.glFrontFace(a0); return null; }); }
  public void glGenTextures(int a0, java.nio.IntBuffer a1) { if (Thread.currentThread() == main) { g.glGenTextures(a0, a1); return; } own(() -> { g.glGenTextures(a0, a1); return null; }); }
  public int glGenTexture() { if (Thread.currentThread() == main) { return g.glGenTexture(); } return own(() -> g.glGenTexture()); }
  public int glGetError() { if (Thread.currentThread() == main) { return g.glGetError(); } return own(() -> g.glGetError()); }
  public void glGetIntegerv(int a0, java.nio.IntBuffer a1) { if (Thread.currentThread() == main) { g.glGetIntegerv(a0, a1); return; } own(() -> { g.glGetIntegerv(a0, a1); return null; }); }
  public java.lang.String glGetString(int a0) { if (Thread.currentThread() == main) { return g.glGetString(a0); } return own(() -> g.glGetString(a0)); }
  public void glHint(int a0, int a1) { if (Thread.currentThread() == main) { g.glHint(a0, a1); return; } own(() -> { g.glHint(a0, a1); return null; }); }
  public void glLineWidth(float a0) { if (Thread.currentThread() == main) { g.glLineWidth(a0); return; } own(() -> { g.glLineWidth(a0); return null; }); }
  public void glPixelStorei(int a0, int a1) { if (Thread.currentThread() == main) { g.glPixelStorei(a0, a1); return; } own(() -> { g.glPixelStorei(a0, a1); return null; }); }
  public void glPolygonOffset(float a0, float a1) { if (Thread.currentThread() == main) { g.glPolygonOffset(a0, a1); return; } own(() -> { g.glPolygonOffset(a0, a1); return null; }); }
  public void glReadPixels(int a0, int a1, int a2, int a3, int a4, int a5, java.nio.Buffer a6) { if (Thread.currentThread() == main) { g.glReadPixels(a0, a1, a2, a3, a4, a5, a6); return; } own(() -> { g.glReadPixels(a0, a1, a2, a3, a4, a5, a6); return null; }); }
  public void glScissor(int a0, int a1, int a2, int a3) { if (Thread.currentThread() == main) { g.glScissor(a0, a1, a2, a3); return; } own(() -> { g.glScissor(a0, a1, a2, a3); return null; }); }
  public void glStencilFunc(int a0, int a1, int a2) { if (Thread.currentThread() == main) { g.glStencilFunc(a0, a1, a2); return; } own(() -> { g.glStencilFunc(a0, a1, a2); return null; }); }
  public void glStencilMask(int a0) { if (Thread.currentThread() == main) { g.glStencilMask(a0); return; } own(() -> { g.glStencilMask(a0); return null; }); }
  public void glStencilOp(int a0, int a1, int a2) { if (Thread.currentThread() == main) { g.glStencilOp(a0, a1, a2); return; } own(() -> { g.glStencilOp(a0, a1, a2); return null; }); }
  public void glTexImage2D(int a0, int a1, int a2, int a3, int a4, int a5, int a6, int a7, java.nio.Buffer a8) { if (Thread.currentThread() == main) { g.glTexImage2D(a0, a1, a2, a3, a4, a5, a6, a7, a8); return; } own(() -> { g.glTexImage2D(a0, a1, a2, a3, a4, a5, a6, a7, a8); return null; }); }
  public void glTexParameterf(int a0, int a1, float a2) { if (Thread.currentThread() == main) { g.glTexParameterf(a0, a1, a2); return; } own(() -> { g.glTexParameterf(a0, a1, a2); return null; }); }
  public void glTexSubImage2D(int a0, int a1, int a2, int a3, int a4, int a5, int a6, int a7, java.nio.Buffer a8) { if (Thread.currentThread() == main) { g.glTexSubImage2D(a0, a1, a2, a3, a4, a5, a6, a7, a8); return; } own(() -> { g.glTexSubImage2D(a0, a1, a2, a3, a4, a5, a6, a7, a8); return null; }); }
  public void glViewport(int a0, int a1, int a2, int a3) { if (Thread.currentThread() == main) { g.glViewport(a0, a1, a2, a3); return; } own(() -> { g.glViewport(a0, a1, a2, a3); return null; }); }
  public void glAttachShader(int a0, int a1) { if (Thread.currentThread() == main) { g.glAttachShader(a0, a1); return; } own(() -> { g.glAttachShader(a0, a1); return null; }); }
  public void glBindBuffer(int a0, int a1) { if (Thread.currentThread() == main) { g.glBindBuffer(a0, a1); return; } own(() -> { g.glBindBuffer(a0, a1); return null; }); }
  public void glBindFramebuffer(int a0, int a1) { if (Thread.currentThread() == main) { g.glBindFramebuffer(a0, a1); return; } own(() -> { g.glBindFramebuffer(a0, a1); return null; }); }
  public void glBindRenderbuffer(int a0, int a1) { if (Thread.currentThread() == main) { g.glBindRenderbuffer(a0, a1); return; } own(() -> { g.glBindRenderbuffer(a0, a1); return null; }); }
  public void glBlendColor(float a0, float a1, float a2, float a3) { if (Thread.currentThread() == main) { g.glBlendColor(a0, a1, a2, a3); return; } own(() -> { g.glBlendColor(a0, a1, a2, a3); return null; }); }
  public void glBlendEquation(int a0) { if (Thread.currentThread() == main) { g.glBlendEquation(a0); return; } own(() -> { g.glBlendEquation(a0); return null; }); }
  public void glBufferData(int a0, int a1, java.nio.Buffer a2, int a3) { if (Thread.currentThread() == main) { g.glBufferData(a0, a1, a2, a3); return; } own(() -> { g.glBufferData(a0, a1, a2, a3); return null; }); }
  public void glBufferSubData(int a0, int a1, int a2, java.nio.Buffer a3) { if (Thread.currentThread() == main) { g.glBufferSubData(a0, a1, a2, a3); return; } own(() -> { g.glBufferSubData(a0, a1, a2, a3); return null; }); }
  public void glCompileShader(int a0) { if (Thread.currentThread() == main) { g.glCompileShader(a0); return; } own(() -> { g.glCompileShader(a0); return null; }); }
  public int glCreateProgram() { if (Thread.currentThread() == main) { return g.glCreateProgram(); } return own(() -> g.glCreateProgram()); }
  public int glCreateShader(int a0) { if (Thread.currentThread() == main) { return g.glCreateShader(a0); } return own(() -> g.glCreateShader(a0)); }
  public void glDeleteBuffer(int a0) { if (Thread.currentThread() == main) { g.glDeleteBuffer(a0); return; } own(() -> { g.glDeleteBuffer(a0); return null; }); }
  public void glDeleteBuffers(int a0, java.nio.IntBuffer a1) { if (Thread.currentThread() == main) { g.glDeleteBuffers(a0, a1); return; } own(() -> { g.glDeleteBuffers(a0, a1); return null; }); }
  public void glDeleteProgram(int a0) { if (Thread.currentThread() == main) { g.glDeleteProgram(a0); return; } own(() -> { g.glDeleteProgram(a0); return null; }); }
  public void glDeleteShader(int a0) { if (Thread.currentThread() == main) { g.glDeleteShader(a0); return; } own(() -> { g.glDeleteShader(a0); return null; }); }
  public void glDetachShader(int a0, int a1) { if (Thread.currentThread() == main) { g.glDetachShader(a0, a1); return; } own(() -> { g.glDetachShader(a0, a1); return null; }); }
  public int glGenBuffer() { if (Thread.currentThread() == main) { return g.glGenBuffer(); } return own(() -> g.glGenBuffer()); }
  public void glGenBuffers(int a0, java.nio.IntBuffer a1) { if (Thread.currentThread() == main) { g.glGenBuffers(a0, a1); return; } own(() -> { g.glGenBuffers(a0, a1); return null; }); }
  public void glGenerateMipmap(int a0) { if (Thread.currentThread() == main) { g.glGenerateMipmap(a0); return; } own(() -> { g.glGenerateMipmap(a0); return null; }); }
  public int glGenFramebuffer() { if (Thread.currentThread() == main) { return g.glGenFramebuffer(); } return own(() -> g.glGenFramebuffer()); }
  public void glGenFramebuffers(int a0, java.nio.IntBuffer a1) { if (Thread.currentThread() == main) { g.glGenFramebuffers(a0, a1); return; } own(() -> { g.glGenFramebuffers(a0, a1); return null; }); }
  public int glGenRenderbuffer() { if (Thread.currentThread() == main) { return g.glGenRenderbuffer(); } return own(() -> g.glGenRenderbuffer()); }
  public void glGenRenderbuffers(int a0, java.nio.IntBuffer a1) { if (Thread.currentThread() == main) { g.glGenRenderbuffers(a0, a1); return; } own(() -> { g.glGenRenderbuffers(a0, a1); return null; }); }
  public java.lang.String glGetActiveAttrib(int a0, int a1, java.nio.IntBuffer a2, java.nio.IntBuffer a3) { if (Thread.currentThread() == main) { return g.glGetActiveAttrib(a0, a1, a2, a3); } return own(() -> g.glGetActiveAttrib(a0, a1, a2, a3)); }
  public java.lang.String glGetActiveUniform(int a0, int a1, java.nio.IntBuffer a2, java.nio.IntBuffer a3) { if (Thread.currentThread() == main) { return g.glGetActiveUniform(a0, a1, a2, a3); } return own(() -> g.glGetActiveUniform(a0, a1, a2, a3)); }
  public void glGetBooleanv(int a0, java.nio.Buffer a1) { if (Thread.currentThread() == main) { g.glGetBooleanv(a0, a1); return; } own(() -> { g.glGetBooleanv(a0, a1); return null; }); }
  public void glGetFloatv(int a0, java.nio.FloatBuffer a1) { if (Thread.currentThread() == main) { g.glGetFloatv(a0, a1); return; } own(() -> { g.glGetFloatv(a0, a1); return null; }); }
  public void glGetProgramiv(int a0, int a1, java.nio.IntBuffer a2) { if (Thread.currentThread() == main) { g.glGetProgramiv(a0, a1, a2); return; } own(() -> { g.glGetProgramiv(a0, a1, a2); return null; }); }
  public void glGetShaderiv(int a0, int a1, java.nio.IntBuffer a2) { if (Thread.currentThread() == main) { g.glGetShaderiv(a0, a1, a2); return; } own(() -> { g.glGetShaderiv(a0, a1, a2); return null; }); }
  public java.lang.String glGetShaderInfoLog(int a0) { if (Thread.currentThread() == main) { return g.glGetShaderInfoLog(a0); } return own(() -> g.glGetShaderInfoLog(a0)); }
  public void glGetUniformfv(int a0, int a1, java.nio.FloatBuffer a2) { if (Thread.currentThread() == main) { g.glGetUniformfv(a0, a1, a2); return; } own(() -> { g.glGetUniformfv(a0, a1, a2); return null; }); }
  public void glGetUniformiv(int a0, int a1, java.nio.IntBuffer a2) { if (Thread.currentThread() == main) { g.glGetUniformiv(a0, a1, a2); return; } own(() -> { g.glGetUniformiv(a0, a1, a2); return null; }); }
  public boolean glIsBuffer(int a0) { if (Thread.currentThread() == main) { return g.glIsBuffer(a0); } return own(() -> g.glIsBuffer(a0)); }
  public boolean glIsEnabled(int a0) { if (Thread.currentThread() == main) { return g.glIsEnabled(a0); } return own(() -> g.glIsEnabled(a0)); }
  public boolean glIsFramebuffer(int a0) { if (Thread.currentThread() == main) { return g.glIsFramebuffer(a0); } return own(() -> g.glIsFramebuffer(a0)); }
  public boolean glIsProgram(int a0) { if (Thread.currentThread() == main) { return g.glIsProgram(a0); } return own(() -> g.glIsProgram(a0)); }
  public boolean glIsRenderbuffer(int a0) { if (Thread.currentThread() == main) { return g.glIsRenderbuffer(a0); } return own(() -> g.glIsRenderbuffer(a0)); }
  public boolean glIsShader(int a0) { if (Thread.currentThread() == main) { return g.glIsShader(a0); } return own(() -> g.glIsShader(a0)); }
  public boolean glIsTexture(int a0) { if (Thread.currentThread() == main) { return g.glIsTexture(a0); } return own(() -> g.glIsTexture(a0)); }
  public void glLinkProgram(int a0) { if (Thread.currentThread() == main) { g.glLinkProgram(a0); return; } own(() -> { g.glLinkProgram(a0); return null; }); }
  public void glSampleCoverage(float a0, boolean a1) { if (Thread.currentThread() == main) { g.glSampleCoverage(a0, a1); return; } own(() -> { g.glSampleCoverage(a0, a1); return null; }); }
  public void glShaderBinary(int a0, java.nio.IntBuffer a1, int a2, java.nio.Buffer a3, int a4) { if (Thread.currentThread() == main) { g.glShaderBinary(a0, a1, a2, a3, a4); return; } own(() -> { g.glShaderBinary(a0, a1, a2, a3, a4); return null; }); }
  public void glShaderSource(int a0, java.lang.String a1) { if (Thread.currentThread() == main) { g.glShaderSource(a0, a1); return; } own(() -> { g.glShaderSource(a0, a1); return null; }); }
  public void glTexParameterfv(int a0, int a1, java.nio.FloatBuffer a2) { if (Thread.currentThread() == main) { g.glTexParameterfv(a0, a1, a2); return; } own(() -> { g.glTexParameterfv(a0, a1, a2); return null; }); }
  public void glTexParameteri(int a0, int a1, int a2) { if (Thread.currentThread() == main) { g.glTexParameteri(a0, a1, a2); return; } own(() -> { g.glTexParameteri(a0, a1, a2); return null; }); }
  public void glTexParameteriv(int a0, int a1, java.nio.IntBuffer a2) { if (Thread.currentThread() == main) { g.glTexParameteriv(a0, a1, a2); return; } own(() -> { g.glTexParameteriv(a0, a1, a2); return null; }); }
  public void glUniform1f(int a0, float a1) { if (Thread.currentThread() == main) { g.glUniform1f(a0, a1); return; } own(() -> { g.glUniform1f(a0, a1); return null; }); }
  public void glUniform1fv(int a0, int a1, java.nio.FloatBuffer a2) { if (Thread.currentThread() == main) { g.glUniform1fv(a0, a1, a2); return; } own(() -> { g.glUniform1fv(a0, a1, a2); return null; }); }
  public void glUniform1fv(int a0, int a1, float[] a2, int a3) { if (Thread.currentThread() == main) { g.glUniform1fv(a0, a1, a2, a3); return; } own(() -> { g.glUniform1fv(a0, a1, a2, a3); return null; }); }
  public void glUniform1i(int a0, int a1) { if (Thread.currentThread() == main) { g.glUniform1i(a0, a1); return; } own(() -> { g.glUniform1i(a0, a1); return null; }); }
  public void glUniform1iv(int a0, int a1, java.nio.IntBuffer a2) { if (Thread.currentThread() == main) { g.glUniform1iv(a0, a1, a2); return; } own(() -> { g.glUniform1iv(a0, a1, a2); return null; }); }
  public void glUniform1iv(int a0, int a1, int[] a2, int a3) { if (Thread.currentThread() == main) { g.glUniform1iv(a0, a1, a2, a3); return; } own(() -> { g.glUniform1iv(a0, a1, a2, a3); return null; }); }
  public void glUniform2f(int a0, float a1, float a2) { if (Thread.currentThread() == main) { g.glUniform2f(a0, a1, a2); return; } own(() -> { g.glUniform2f(a0, a1, a2); return null; }); }
  public void glUniform2fv(int a0, int a1, java.nio.FloatBuffer a2) { if (Thread.currentThread() == main) { g.glUniform2fv(a0, a1, a2); return; } own(() -> { g.glUniform2fv(a0, a1, a2); return null; }); }
  public void glUniform2fv(int a0, int a1, float[] a2, int a3) { if (Thread.currentThread() == main) { g.glUniform2fv(a0, a1, a2, a3); return; } own(() -> { g.glUniform2fv(a0, a1, a2, a3); return null; }); }
  public void glUniform2i(int a0, int a1, int a2) { if (Thread.currentThread() == main) { g.glUniform2i(a0, a1, a2); return; } own(() -> { g.glUniform2i(a0, a1, a2); return null; }); }
  public void glUniform2iv(int a0, int a1, java.nio.IntBuffer a2) { if (Thread.currentThread() == main) { g.glUniform2iv(a0, a1, a2); return; } own(() -> { g.glUniform2iv(a0, a1, a2); return null; }); }
  public void glUniform2iv(int a0, int a1, int[] a2, int a3) { if (Thread.currentThread() == main) { g.glUniform2iv(a0, a1, a2, a3); return; } own(() -> { g.glUniform2iv(a0, a1, a2, a3); return null; }); }
  public void glUniform3f(int a0, float a1, float a2, float a3) { if (Thread.currentThread() == main) { g.glUniform3f(a0, a1, a2, a3); return; } own(() -> { g.glUniform3f(a0, a1, a2, a3); return null; }); }
  public void glUniform3fv(int a0, int a1, float[] a2, int a3) { if (Thread.currentThread() == main) { g.glUniform3fv(a0, a1, a2, a3); return; } own(() -> { g.glUniform3fv(a0, a1, a2, a3); return null; }); }
  public void glUniform3fv(int a0, int a1, java.nio.FloatBuffer a2) { if (Thread.currentThread() == main) { g.glUniform3fv(a0, a1, a2); return; } own(() -> { g.glUniform3fv(a0, a1, a2); return null; }); }
  public void glUniform3i(int a0, int a1, int a2, int a3) { if (Thread.currentThread() == main) { g.glUniform3i(a0, a1, a2, a3); return; } own(() -> { g.glUniform3i(a0, a1, a2, a3); return null; }); }
  public void glUniform3iv(int a0, int a1, int[] a2, int a3) { if (Thread.currentThread() == main) { g.glUniform3iv(a0, a1, a2, a3); return; } own(() -> { g.glUniform3iv(a0, a1, a2, a3); return null; }); }
  public void glUniform3iv(int a0, int a1, java.nio.IntBuffer a2) { if (Thread.currentThread() == main) { g.glUniform3iv(a0, a1, a2); return; } own(() -> { g.glUniform3iv(a0, a1, a2); return null; }); }
  public void glUniform4f(int a0, float a1, float a2, float a3, float a4) { if (Thread.currentThread() == main) { g.glUniform4f(a0, a1, a2, a3, a4); return; } own(() -> { g.glUniform4f(a0, a1, a2, a3, a4); return null; }); }
  public void glUniform4fv(int a0, int a1, float[] a2, int a3) { if (Thread.currentThread() == main) { g.glUniform4fv(a0, a1, a2, a3); return; } own(() -> { g.glUniform4fv(a0, a1, a2, a3); return null; }); }
  public void glUniform4fv(int a0, int a1, java.nio.FloatBuffer a2) { if (Thread.currentThread() == main) { g.glUniform4fv(a0, a1, a2); return; } own(() -> { g.glUniform4fv(a0, a1, a2); return null; }); }
  public void glUniform4i(int a0, int a1, int a2, int a3, int a4) { if (Thread.currentThread() == main) { g.glUniform4i(a0, a1, a2, a3, a4); return; } own(() -> { g.glUniform4i(a0, a1, a2, a3, a4); return null; }); }
  public void glUniform4iv(int a0, int a1, int[] a2, int a3) { if (Thread.currentThread() == main) { g.glUniform4iv(a0, a1, a2, a3); return; } own(() -> { g.glUniform4iv(a0, a1, a2, a3); return null; }); }
  public void glUniform4iv(int a0, int a1, java.nio.IntBuffer a2) { if (Thread.currentThread() == main) { g.glUniform4iv(a0, a1, a2); return; } own(() -> { g.glUniform4iv(a0, a1, a2); return null; }); }
  public void glUniformMatrix2fv(int a0, int a1, boolean a2, float[] a3, int a4) { if (Thread.currentThread() == main) { g.glUniformMatrix2fv(a0, a1, a2, a3, a4); return; } own(() -> { g.glUniformMatrix2fv(a0, a1, a2, a3, a4); return null; }); }
  public void glUniformMatrix2fv(int a0, int a1, boolean a2, java.nio.FloatBuffer a3) { if (Thread.currentThread() == main) { g.glUniformMatrix2fv(a0, a1, a2, a3); return; } own(() -> { g.glUniformMatrix2fv(a0, a1, a2, a3); return null; }); }
  public void glUniformMatrix3fv(int a0, int a1, boolean a2, java.nio.FloatBuffer a3) { if (Thread.currentThread() == main) { g.glUniformMatrix3fv(a0, a1, a2, a3); return; } own(() -> { g.glUniformMatrix3fv(a0, a1, a2, a3); return null; }); }
  public void glUniformMatrix3fv(int a0, int a1, boolean a2, float[] a3, int a4) { if (Thread.currentThread() == main) { g.glUniformMatrix3fv(a0, a1, a2, a3, a4); return; } own(() -> { g.glUniformMatrix3fv(a0, a1, a2, a3, a4); return null; }); }
  public void glUniformMatrix4fv(int a0, int a1, boolean a2, java.nio.FloatBuffer a3) { if (Thread.currentThread() == main) { g.glUniformMatrix4fv(a0, a1, a2, a3); return; } own(() -> { g.glUniformMatrix4fv(a0, a1, a2, a3); return null; }); }
  public void glUniformMatrix4fv(int a0, int a1, boolean a2, float[] a3, int a4) { if (Thread.currentThread() == main) { g.glUniformMatrix4fv(a0, a1, a2, a3, a4); return; } own(() -> { g.glUniformMatrix4fv(a0, a1, a2, a3, a4); return null; }); }
  public void glUseProgram(int a0) { if (Thread.currentThread() == main) { g.glUseProgram(a0); return; } own(() -> { g.glUseProgram(a0); return null; }); }
  public void glValidateProgram(int a0) { if (Thread.currentThread() == main) { g.glValidateProgram(a0); return; } own(() -> { g.glValidateProgram(a0); return null; }); }
  public void glVertexAttrib1f(int a0, float a1) { if (Thread.currentThread() == main) { g.glVertexAttrib1f(a0, a1); return; } own(() -> { g.glVertexAttrib1f(a0, a1); return null; }); }
  public void glVertexAttrib1fv(int a0, java.nio.FloatBuffer a1) { if (Thread.currentThread() == main) { g.glVertexAttrib1fv(a0, a1); return; } own(() -> { g.glVertexAttrib1fv(a0, a1); return null; }); }
  public void glVertexAttrib2f(int a0, float a1, float a2) { if (Thread.currentThread() == main) { g.glVertexAttrib2f(a0, a1, a2); return; } own(() -> { g.glVertexAttrib2f(a0, a1, a2); return null; }); }
  public void glVertexAttrib2fv(int a0, java.nio.FloatBuffer a1) { if (Thread.currentThread() == main) { g.glVertexAttrib2fv(a0, a1); return; } own(() -> { g.glVertexAttrib2fv(a0, a1); return null; }); }
  public void glVertexAttrib3f(int a0, float a1, float a2, float a3) { if (Thread.currentThread() == main) { g.glVertexAttrib3f(a0, a1, a2, a3); return; } own(() -> { g.glVertexAttrib3f(a0, a1, a2, a3); return null; }); }
  public void glVertexAttrib3fv(int a0, java.nio.FloatBuffer a1) { if (Thread.currentThread() == main) { g.glVertexAttrib3fv(a0, a1); return; } own(() -> { g.glVertexAttrib3fv(a0, a1); return null; }); }
  public void glVertexAttrib4f(int a0, float a1, float a2, float a3, float a4) { if (Thread.currentThread() == main) { g.glVertexAttrib4f(a0, a1, a2, a3, a4); return; } own(() -> { g.glVertexAttrib4f(a0, a1, a2, a3, a4); return null; }); }
  public void glVertexAttrib4fv(int a0, java.nio.FloatBuffer a1) { if (Thread.currentThread() == main) { g.glVertexAttrib4fv(a0, a1); return; } own(() -> { g.glVertexAttrib4fv(a0, a1); return null; }); }
  public void glCompressedTexImage2D(int a0, int a1, int a2, int a3, int a4, int a5, int a6, java.nio.Buffer a7) { if (Thread.currentThread() == main) { g.glCompressedTexImage2D(a0, a1, a2, a3, a4, a5, a6, a7); return; } own(() -> { g.glCompressedTexImage2D(a0, a1, a2, a3, a4, a5, a6, a7); return null; }); }
  public void glCompressedTexSubImage2D(int a0, int a1, int a2, int a3, int a4, int a5, int a6, int a7, java.nio.Buffer a8) { if (Thread.currentThread() == main) { g.glCompressedTexSubImage2D(a0, a1, a2, a3, a4, a5, a6, a7, a8); return; } own(() -> { g.glCompressedTexSubImage2D(a0, a1, a2, a3, a4, a5, a6, a7, a8); return null; }); }
  public void glCopyTexSubImage2D(int a0, int a1, int a2, int a3, int a4, int a5, int a6, int a7) { if (Thread.currentThread() == main) { g.glCopyTexSubImage2D(a0, a1, a2, a3, a4, a5, a6, a7); return; } own(() -> { g.glCopyTexSubImage2D(a0, a1, a2, a3, a4, a5, a6, a7); return null; }); }
  public void glBindAttribLocation(int a0, int a1, java.lang.String a2) { if (Thread.currentThread() == main) { g.glBindAttribLocation(a0, a1, a2); return; } own(() -> { g.glBindAttribLocation(a0, a1, a2); return null; }); }
  public void glBlendEquationSeparate(int a0, int a1) { if (Thread.currentThread() == main) { g.glBlendEquationSeparate(a0, a1); return; } own(() -> { g.glBlendEquationSeparate(a0, a1); return null; }); }
  public void glBlendFuncSeparate(int a0, int a1, int a2, int a3) { if (Thread.currentThread() == main) { g.glBlendFuncSeparate(a0, a1, a2, a3); return; } own(() -> { g.glBlendFuncSeparate(a0, a1, a2, a3); return null; }); }
  public int glCheckFramebufferStatus(int a0) { if (Thread.currentThread() == main) { return g.glCheckFramebufferStatus(a0); } return own(() -> g.glCheckFramebufferStatus(a0)); }
  public void glDeleteFramebuffer(int a0) { if (Thread.currentThread() == main) { g.glDeleteFramebuffer(a0); return; } own(() -> { g.glDeleteFramebuffer(a0); return null; }); }
  public void glDeleteFramebuffers(int a0, java.nio.IntBuffer a1) { if (Thread.currentThread() == main) { g.glDeleteFramebuffers(a0, a1); return; } own(() -> { g.glDeleteFramebuffers(a0, a1); return null; }); }
  public void glDeleteRenderbuffer(int a0) { if (Thread.currentThread() == main) { g.glDeleteRenderbuffer(a0); return; } own(() -> { g.glDeleteRenderbuffer(a0); return null; }); }
  public void glDeleteRenderbuffers(int a0, java.nio.IntBuffer a1) { if (Thread.currentThread() == main) { g.glDeleteRenderbuffers(a0, a1); return; } own(() -> { g.glDeleteRenderbuffers(a0, a1); return null; }); }
  public void glDisableVertexAttribArray(int a0) { if (Thread.currentThread() == main) { g.glDisableVertexAttribArray(a0); return; } own(() -> { g.glDisableVertexAttribArray(a0); return null; }); }
  public void glEnableVertexAttribArray(int a0) { if (Thread.currentThread() == main) { g.glEnableVertexAttribArray(a0); return; } own(() -> { g.glEnableVertexAttribArray(a0); return null; }); }
  public void glFramebufferRenderbuffer(int a0, int a1, int a2, int a3) { if (Thread.currentThread() == main) { g.glFramebufferRenderbuffer(a0, a1, a2, a3); return; } own(() -> { g.glFramebufferRenderbuffer(a0, a1, a2, a3); return null; }); }
  public void glFramebufferTexture2D(int a0, int a1, int a2, int a3, int a4) { if (Thread.currentThread() == main) { g.glFramebufferTexture2D(a0, a1, a2, a3, a4); return; } own(() -> { g.glFramebufferTexture2D(a0, a1, a2, a3, a4); return null; }); }
  public void glGetAttachedShaders(int a0, int a1, java.nio.Buffer a2, java.nio.IntBuffer a3) { if (Thread.currentThread() == main) { g.glGetAttachedShaders(a0, a1, a2, a3); return; } own(() -> { g.glGetAttachedShaders(a0, a1, a2, a3); return null; }); }
  public int glGetAttribLocation(int a0, java.lang.String a1) { if (Thread.currentThread() == main) { return g.glGetAttribLocation(a0, a1); } return own(() -> g.glGetAttribLocation(a0, a1)); }
  public void glGetBufferParameteriv(int a0, int a1, java.nio.IntBuffer a2) { if (Thread.currentThread() == main) { g.glGetBufferParameteriv(a0, a1, a2); return; } own(() -> { g.glGetBufferParameteriv(a0, a1, a2); return null; }); }
  public java.lang.String glGetProgramInfoLog(int a0) { if (Thread.currentThread() == main) { return g.glGetProgramInfoLog(a0); } return own(() -> g.glGetProgramInfoLog(a0)); }
  public void glGetRenderbufferParameteriv(int a0, int a1, java.nio.IntBuffer a2) { if (Thread.currentThread() == main) { g.glGetRenderbufferParameteriv(a0, a1, a2); return; } own(() -> { g.glGetRenderbufferParameteriv(a0, a1, a2); return null; }); }
  public void glGetShaderPrecisionFormat(int a0, int a1, java.nio.IntBuffer a2, java.nio.IntBuffer a3) { if (Thread.currentThread() == main) { g.glGetShaderPrecisionFormat(a0, a1, a2, a3); return; } own(() -> { g.glGetShaderPrecisionFormat(a0, a1, a2, a3); return null; }); }
  public void glGetTexParameterfv(int a0, int a1, java.nio.FloatBuffer a2) { if (Thread.currentThread() == main) { g.glGetTexParameterfv(a0, a1, a2); return; } own(() -> { g.glGetTexParameterfv(a0, a1, a2); return null; }); }
  public void glGetTexParameteriv(int a0, int a1, java.nio.IntBuffer a2) { if (Thread.currentThread() == main) { g.glGetTexParameteriv(a0, a1, a2); return; } own(() -> { g.glGetTexParameteriv(a0, a1, a2); return null; }); }
  public int glGetUniformLocation(int a0, java.lang.String a1) { if (Thread.currentThread() == main) { return g.glGetUniformLocation(a0, a1); } return own(() -> g.glGetUniformLocation(a0, a1)); }
  public void glGetVertexAttribfv(int a0, int a1, java.nio.FloatBuffer a2) { if (Thread.currentThread() == main) { g.glGetVertexAttribfv(a0, a1, a2); return; } own(() -> { g.glGetVertexAttribfv(a0, a1, a2); return null; }); }
  public void glGetVertexAttribiv(int a0, int a1, java.nio.IntBuffer a2) { if (Thread.currentThread() == main) { g.glGetVertexAttribiv(a0, a1, a2); return; } own(() -> { g.glGetVertexAttribiv(a0, a1, a2); return null; }); }
  public void glGetVertexAttribPointerv(int a0, int a1, java.nio.Buffer a2) { if (Thread.currentThread() == main) { g.glGetVertexAttribPointerv(a0, a1, a2); return; } own(() -> { g.glGetVertexAttribPointerv(a0, a1, a2); return null; }); }
  public void glReleaseShaderCompiler() { if (Thread.currentThread() == main) { g.glReleaseShaderCompiler(); return; } own(() -> { g.glReleaseShaderCompiler(); return null; }); }
  public void glRenderbufferStorage(int a0, int a1, int a2, int a3) { if (Thread.currentThread() == main) { g.glRenderbufferStorage(a0, a1, a2, a3); return; } own(() -> { g.glRenderbufferStorage(a0, a1, a2, a3); return null; }); }
  public void glStencilFuncSeparate(int a0, int a1, int a2, int a3) { if (Thread.currentThread() == main) { g.glStencilFuncSeparate(a0, a1, a2, a3); return; } own(() -> { g.glStencilFuncSeparate(a0, a1, a2, a3); return null; }); }
  public void glStencilMaskSeparate(int a0, int a1) { if (Thread.currentThread() == main) { g.glStencilMaskSeparate(a0, a1); return; } own(() -> { g.glStencilMaskSeparate(a0, a1); return null; }); }
  public void glStencilOpSeparate(int a0, int a1, int a2, int a3) { if (Thread.currentThread() == main) { g.glStencilOpSeparate(a0, a1, a2, a3); return; } own(() -> { g.glStencilOpSeparate(a0, a1, a2, a3); return null; }); }
  public void glVertexAttribPointer(int a0, int a1, int a2, boolean a3, int a4, java.nio.Buffer a5) { if (Thread.currentThread() == main) { g.glVertexAttribPointer(a0, a1, a2, a3, a4, a5); return; } own(() -> { g.glVertexAttribPointer(a0, a1, a2, a3, a4, a5); return null; }); }
  public void glVertexAttribPointer(int a0, int a1, int a2, boolean a3, int a4, int a5) { if (Thread.currentThread() == main) { g.glVertexAttribPointer(a0, a1, a2, a3, a4, a5); return; } own(() -> { g.glVertexAttribPointer(a0, a1, a2, a3, a4, a5); return null; }); }
}
