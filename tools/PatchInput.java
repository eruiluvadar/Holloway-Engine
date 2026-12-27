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

public class PatchInput { public static void main(String[] a) throws Exception { String n = "age/of/civilizations2/jakowski/lukasz/AoCGame"; Path in = Files.exists(Path.of("patch", n + ".class")) ? Path.of("patch", n + ".class") : Path.of("tmp/cls", n + ".class"); ClassReader r = new ClassReader(Files.readAllBytes(in)); ClassWriter w = new ClassWriter(r, ClassWriter.COMPUTE_MAXS); boolean[] has = new boolean[1]; r.accept(new ClassVisitor(Opcodes.ASM9, w) { public MethodVisitor visitMethod(int x, String m, String d, String s, String[] e) { if (m.equals("scrolled") && d.equals("(FF)Z")) has[0] = true; return super.visitMethod(x, m, d, s, e); } }, 0); if (has[0]) { System.out.println("already there"); return; }
  MethodVisitor v = w.visitMethod(Opcodes.ACC_PUBLIC, "scrolled", "(FF)Z", null, null); v.visitCode(); v.visitVarInsn(Opcodes.ALOAD, 0); v.visitVarInsn(Opcodes.FLOAD, 2); v.visitMethodInsn(Opcodes.INVOKESTATIC, "java/lang/Math", "signum", "(F)F", false); v.visitInsn(Opcodes.F2I); v.visitMethodInsn(Opcodes.INVOKEVIRTUAL, n, "scrolled", "(I)Z", false); v.visitInsn(Opcodes.IRETURN); v.visitMaxs(0, 0); v.visitEnd();
  v = w.visitMethod(Opcodes.ACC_PUBLIC, "touchCancelled", "(IIII)Z", null, null); v.visitCode(); v.visitVarInsn(Opcodes.ALOAD, 0); for (int i = 1; i < 5; i++) v.visitVarInsn(Opcodes.ILOAD, i); v.visitMethodInsn(Opcodes.INVOKEVIRTUAL, n, "touchUp", "(IIII)Z", false); v.visitInsn(Opcodes.IRETURN); v.visitMaxs(0, 0); v.visitEnd(); Files.write(Path.of("patch", n + ".class"), w.toByteArray()); System.out.println("scroll and touch calls added"); } }
