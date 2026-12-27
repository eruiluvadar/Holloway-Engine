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

public class PatchPresents { public static void main(String[] a) throws Exception { String p = "age/of/civilizations2/jakowski/lukasz/"; int[] k = {0}; ClassReader r = new ClassReader(Files.readAllBytes(Path.of("tmp/cls", p + "CFG.class"))); ClassWriter w = new ClassWriter(0);
  r.accept(new ClassVisitor(Opcodes.ASM9, w) { public MethodVisitor visitMethod(int x, String m, String d, String s, String[] e) { MethodVisitor v = super.visitMethod(x, m, d, s, e); if (!m.startsWith("drawJakowskiGames") && !m.equals("drawLoading")) return v; return new MethodVisitor(Opcodes.ASM9, v) { public void visitMethodInsn(int o, String c, String q, String t, boolean i) { if (q.equals("getLukaszJakowskiGames")) { c = p + "Holloway"; q = "presenter"; k[0]++; } super.visitMethodInsn(o, c, q, t, i); } }; } }, 0);
  if (k[0] == 0) throw new RuntimeException("nothing found"); Files.write(Path.of("patch", p + "CFG.class"), w.toByteArray()); System.out.println("loading screens changed " + k[0]); } }
