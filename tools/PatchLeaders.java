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

public class PatchLeaders { static int k = 0; public static void main(String[] a) throws Exception { String p = "age/of/civilizations2/jakowski/lukasz/", n = p + "Game"; ClassReader r = new ClassReader(Files.readAllBytes(Path.of("tmp/cls", n + ".class"))); ClassWriter w = new ClassWriter(0); r.accept(new ClassVisitor(Opcodes.ASM9, w) { public MethodVisitor visitMethod(int x, String m, String d, String s, String[] e) { MethodVisitor v = super.visitMethod(x, m, d, s, e); return !m.equals("build_Leaders") ? v : new MethodVisitor(Opcodes.ASM9, v) { public void visitInsn(int o) { if (o == Opcodes.RETURN) { super.visitVarInsn(Opcodes.ALOAD, 0); super.visitMethodInsn(Opcodes.INVOKESTATIC, p + "Holloway", "leaders", "(L" + p + "Game;)V", false); k++; } super.visitInsn(o); } }; } }, 0); Files.write(Path.of("patch", n + ".class"), w.toByteArray()); System.out.println("leader hook added at " + k + " exit"); } }
