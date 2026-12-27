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

import org.objectweb.asm.*; import java.nio.file.*;

public class PatchPeace { public static void main(String[] a) throws Exception { String p = "age/of/civilizations2/jakowski/lukasz/"; ClassReader r = new ClassReader(Files.readAllBytes(Path.of("tmp/cls", p + "AI_Style.class"))); int[] n = {0}, at = {-1}, done = {0, 0};
  r.accept(new ClassVisitor(Opcodes.ASM9) { public MethodVisitor visitMethod(int x, String m, String d, String s, String[] e) { if (!m.equals("respondToMessages")) return null; return new MethodVisitor(Opcodes.ASM9) { boolean load; public void visitVarInsn(int o, int v) { load = o == Opcodes.ILOAD && v == 4; } public void visitJumpInsn(int o, Label l) { if (load && o == Opcodes.IFEQ) n[0]++; load = false; } public void visitLdcInsn(Object v) { load = false; if (("" + v).contains("WE_CAN_SIGN_PEACE -> playerTakesPart") && at[0] < 0) at[0] = n[0]; } }; } }, 0);
  if (at[0] < 1) throw new RuntimeException("place not found"); n[0] = 0; ClassWriter w = new ClassWriter(r, ClassWriter.COMPUTE_MAXS);
  r.accept(new ClassVisitor(Opcodes.ASM9, w) { public MethodVisitor visitMethod(int x, String m, String d, String s, String[] e) { MethodVisitor v = super.visitMethod(x, m, d, s, e); v = new MethodVisitor(Opcodes.ASM9, v) { public void visitMethodInsn(int o, String c, String q, String t, boolean f) { if (q.equals("sendPeaceTreaty")) { c = p + "Holloway"; q = "offer"; done[1]++; } super.visitMethodInsn(o, c, q, t, f); } }; if (!m.equals("respondToMessages")) return v; return new MethodVisitor(Opcodes.ASM9, v) { boolean load; public void visitVarInsn(int o, int q) { super.visitVarInsn(o, q); load = o == Opcodes.ILOAD && q == 4; } public void visitLdcInsn(Object q) { super.visitLdcInsn(q); load = false; } public void visitMethodInsn(int o, String c, String q, String t, boolean f) { load = false; super.visitMethodInsn(o, c, q, t, f); } public void visitJumpInsn(int o, Label l) { if (load && o == Opcodes.IFEQ && ++n[0] == at[0]) { super.visitVarInsn(Opcodes.ILOAD, 3); super.visitMethodInsn(Opcodes.INVOKESTATIC, p + "Holloway", "pointless", "(ZI)Z", false); done[0]++; } load = false; super.visitJumpInsn(o, l); } }; } }, 0);
  if (done[0] != 1) throw new RuntimeException("changed " + done[0]); Files.write(Path.of("patch", p + "AI_Style.class"), w.toByteArray()); System.out.println("peace offers connected, places where the AI offers peace: " + done[1]); } }
