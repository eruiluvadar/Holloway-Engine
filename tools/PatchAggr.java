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

public class PatchAggr { static int k = 0; public static void main(String[] a) throws Exception { String n = "age/of/civilizations2/jakowski/lukasz/Menu_Games"; ClassReader r = new ClassReader(Files.readAllBytes(Path.of("tmp/cls", n + ".class"))); ClassWriter w = new ClassWriter(0);
  r.accept(new ClassVisitor(Opcodes.ASM9, w) { public MethodVisitor visitMethod(int x, String m, String d, String s, String[] e) { return new MethodVisitor(Opcodes.ASM9, super.visitMethod(x, m, d, s, e)) { Object held; void flush() { if (held != null) { super.visitLdcInsn(held); held = null; } }
    public void visitLdcInsn(Object v) { flush(); if (v instanceof Float f && f == 1.25f) held = v; else super.visitLdcInsn(v); }
    public void visitFieldInsn(int o, String c, String f, String t) { if (held != null && f.equals("AI_AGGRESSIVNESS")) { held = null; super.visitInsn(Opcodes.FCONST_0); k++; } flush(); super.visitFieldInsn(o, c, f, t); }
    public void visitInsn(int o) { flush(); super.visitInsn(o); } public void visitVarInsn(int o, int v) { flush(); super.visitVarInsn(o, v); } public void visitMethodInsn(int o, String c, String m, String t, boolean i) { flush(); super.visitMethodInsn(o, c, m, t, i); } public void visitTypeInsn(int o, String t) { flush(); super.visitTypeInsn(o, t); } public void visitIntInsn(int o, int v) { flush(); super.visitIntInsn(o, v); } public void visitJumpInsn(int o, Label l) { flush(); super.visitJumpInsn(o, l); } public void visitLabel(Label l) { flush(); super.visitLabel(l); } }; } }, 0);
  Path o = Path.of("patch", n + ".class"); Files.createDirectories(o.getParent()); Files.write(o, w.toByteArray()); System.out.println("aggressiveness default patched in " + k + " place"); if (k != 1) System.exit(1); } }
