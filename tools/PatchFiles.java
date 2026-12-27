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

public class PatchFiles { static int k; public static void main(String[] a) throws Exception { String n = "com/badlogic/gdx/backends/lwjgl3/Lwjgl3Files"; ClassReader r = new ClassReader(Files.readAllBytes(Path.of(a[0], n + ".class"))); ClassWriter w = new ClassWriter(r, ClassWriter.COMPUTE_MAXS); r.accept(new ClassVisitor(Opcodes.ASM9, w) { public MethodVisitor visitMethod(int x, String m, String d, String s, String[] e) { MethodVisitor v = super.visitMethod(x, m, d, s, e); return !m.equals("<clinit>") ? v : new MethodVisitor(Opcodes.ASM9, v) { public void visitMethodInsn(int o, String c, String q, String t, boolean i) { if (q.equals("getAbsolutePath")) { super.visitInsn(Opcodes.POP); super.visitMethodInsn(Opcodes.INVOKESTATIC, "age/of/civilizations2/jakowski/lukasz/Boot", "dir", "()Ljava/lang/String;", false); k++; } else super.visitMethodInsn(o, c, q, t, i); } }; } }, 0); Path o = Path.of("engine/shim", n + ".class"); Files.createDirectories(o.getParent()); Files.write(o, w.toByteArray()); System.out.println("game folder calls moved " + k); if (k != 1) System.exit(1); } }
