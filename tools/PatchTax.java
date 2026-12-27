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

public class PatchTax { static int k = 0; public static void main(String[] a) throws Exception { String p = "age/of/civilizations2/jakowski/lukasz/", n = p + "Game_NextTurnUpdate"; ClassReader r = new ClassReader(Files.readAllBytes(Path.of("tmp/cls", n + ".class"))); ClassWriter w = new ClassWriter(r, ClassWriter.COMPUTE_MAXS); r.accept(new ClassVisitor(Opcodes.ASM9, w) { public MethodVisitor visitMethod(int x, String m, String d, String s, String[] e) { MethodVisitor v = super.visitMethod(x, m, d, s, e); if (m.equals("getBalance") && d.equals("(I)I") || m.equals("getMilitaryUpkeep") && d.equals("(III)F")) { boolean bal = m.equals("getBalance"); System.out.println("patched " + m + d); return new MethodVisitor(Opcodes.ASM9, v) { public void visitInsn(int o) { if (o == Opcodes.IRETURN && bal) { super.visitVarInsn(Opcodes.ILOAD, 1); super.visitInsn(Opcodes.SWAP); super.visitMethodInsn(Opcodes.INVOKESTATIC, p + "Holloway", "balance", "(II)I", false); } if (o == Opcodes.FRETURN && !bal) { super.visitVarInsn(Opcodes.ILOAD, 1); super.visitVarInsn(Opcodes.ILOAD, 2); super.visitVarInsn(Opcodes.ILOAD, 3); super.visitMethodInsn(Opcodes.INVOKESTATIC, p + "Holloway", "upkeep", "(FIII)F", false); } super.visitInsn(o); } }; } boolean hit = m.equals("getProvinceIncome_Taxation") && d.equals("(IIF)F") || m.equals("getProvinceAdministration") && d.equals("(II)F"); if (hit) System.out.println("patched " + m + d); return !hit ? v : new MethodVisitor(Opcodes.ASM9, v) { public void visitInsn(int o) { if (o == Opcodes.FRETURN) { super.visitVarInsn(Opcodes.ILOAD, 1); super.visitInsn(Opcodes.SWAP); super.visitMethodInsn(Opcodes.INVOKESTATIC, p + "Holloway", m.equals("getProvinceAdministration") ? "cost" : "tax", "(IF)F", false); k++; } super.visitInsn(o); } }; } }, 0); Files.write(Path.of("patch", n + ".class"), w.toByteArray()); if (k == 0) System.exit(1); } }
