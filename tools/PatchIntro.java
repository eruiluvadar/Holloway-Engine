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

public class PatchIntro { public static void main(String[] a) throws Exception { String p = "age/of/civilizations2/jakowski/lukasz/"; for (String n : new String[]{"InitGame", "Menu_Main"}) { int[] k = new int[2]; ClassReader r = new ClassReader(Files.readAllBytes(Path.of("tmp/cls", p + n + ".class"))); ClassWriter w = new ClassWriter(0); r.accept(new ClassVisitor(Opcodes.ASM9, w) { public MethodVisitor visitMethod(int x, String m, String d, String s, String[] e) { return new MethodVisitor(Opcodes.ASM9, super.visitMethod(x, m, d, s, e)) { public void visitMethodInsn(int o, String c, String q, String t, boolean i) { if (q.equals("getLukaszJakowskiGames")) { c = p + "Holloway"; q = "presenter"; k[0]++; } super.visitMethodInsn(o, c, q, t, i); } public void visitLdcInsn(Object v) { if ("Age of Civilizations II".equals(v)) { v = "The Holloway"; k[1]++; } super.visitLdcInsn(v); } }; } }, 0); Files.write(Path.of("patch", p + n + ".class"), w.toByteArray()); System.out.println(n + " presenter " + k[0] + " title " + k[1]); } } }
