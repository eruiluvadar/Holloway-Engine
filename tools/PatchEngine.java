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

import org.objectweb.asm.*; import java.nio.file.*; import java.util.function.*;

public class PatchEngine { static final String P = "age/of/civilizations2/jakowski/lukasz/"; static int total;
  static void add(String cls, String m, String d, Consumer<MethodVisitor> head) throws Exception {
    Path out = Path.of("patch", P + cls + ".class"), in = Files.exists(out) ? out : Path.of("tmp/cls", P + cls + ".class"); int[] k = {0};
    ClassReader r = new ClassReader(Files.readAllBytes(in)); ClassWriter w = new ClassWriter(r, ClassWriter.COMPUTE_MAXS);
    r.accept(new ClassVisitor(Opcodes.ASM9, w) { public MethodVisitor visitMethod(int ac, String n, String de, String s, String[] e) { MethodVisitor v = super.visitMethod(ac, n, de, s, e); if (!n.equals(m) || !de.equals(d)) return v; k[0]++;
      return new MethodVisitor(Opcodes.ASM9, v) { public void visitCode() { super.visitCode(); head.accept(mv); } }; } }, 0);
    if (k[0] != 1) throw new RuntimeException(cls + "." + m + d + " found " + k[0]); Files.createDirectories(out.getParent()); Files.write(out, w.toByteArray()); total++; }
  static void call(MethodVisitor v, String m, String d) { v.visitMethodInsn(Opcodes.INVOKESTATIC, P + "Holloway", m, d, false); }
  static void stop(MethodVisitor v) { Label l = new Label(); v.visitJumpInsn(Opcodes.IFEQ, l); v.visitInsn(Opcodes.RETURN); v.visitLabel(l); v.visitFrame(Opcodes.F_SAME, 0, null, 0, null); }
  static void ends(String cls, String m, String d, int op, Consumer<MethodVisitor> tail) throws Exception {
    Path out = Path.of("patch", P + cls + ".class"), in = Files.exists(out) ? out : Path.of("tmp/cls", P + cls + ".class"); int[] k = {0}; ClassReader r = new ClassReader(Files.readAllBytes(in)); ClassWriter w = new ClassWriter(r, ClassWriter.COMPUTE_MAXS);
    r.accept(new ClassVisitor(Opcodes.ASM9, w) { public MethodVisitor visitMethod(int ac, String n, String de, String s, String[] e) { MethodVisitor v = super.visitMethod(ac, n, de, s, e); if (!n.equals(m) || !de.equals(d)) return v;
      return new MethodVisitor(Opcodes.ASM9, v) { public void visitInsn(int o) { if (o == op) { k[0]++; tail.accept(mv); } super.visitInsn(o); } }; } }, 0); if (k[0] < 1) throw new RuntimeException(cls + "." + m + " has no end"); Files.createDirectories(out.getParent()); Files.write(out, w.toByteArray()); total++; }
  public static void main(String[] a) throws Exception {
    add("SoundsManager", "loadNextMusic", "()V", v -> { v.visitVarInsn(Opcodes.ALOAD, 0); call(v, "song", "(L" + P + "SoundsManager;)V"); });
    add("Game", "build_Leaders", "()V", v -> { v.visitVarInsn(Opcodes.ALOAD, 0); call(v, "ruled", "(L" + P + "Game;)Z"); stop(v); });
    add("DiplomacyManager", "sendPeaceTreaty", "(ZIL" + P + "PeaceTreaty_GameData;)V", v -> { v.visitVarInsn(Opcodes.ALOAD, 2); call(v, "tooSoon", "(L" + P + "PeaceTreaty_GameData;)Z"); stop(v); });
    add("Game", "declareWar", "(IIZ)V", v -> { v.visitVarInsn(Opcodes.ILOAD, 1); v.visitVarInsn(Opcodes.ILOAD, 2); call(v, "allies", "(II)Z"); stop(v); v.visitVarInsn(Opcodes.ILOAD, 1); v.visitVarInsn(Opcodes.ILOAD, 2); call(v, "news", "(II)V"); });
    add("EventsManager", "checkEvents", "()V", v -> { v.visitVarInsn(Opcodes.ALOAD, 0); call(v, "events", "(L" + P + "EventsManager;)Z"); stop(v); });
    add("Civilization", "runNextEvent", "()V", v -> { v.visitVarInsn(Opcodes.ALOAD, 0); call(v, "answer", "(L" + P + "Civilization;)Z"); stop(v); });
    add("Game_Calendar", "getMonthName", "(I)Ljava/lang/String;", v -> { v.visitVarInsn(Opcodes.ILOAD, 0); call(v, "month", "(I)Ljava/lang/String;"); v.visitInsn(Opcodes.ARETURN); });
    add("Game_Action", "turnMoves_MoveCurrentArmy", "()V", v -> { v.visitVarInsn(Opcodes.ALOAD, 0); call(v, "marching", "(L" + P + "Game_Action;)V"); }); ends("Game_Action", "turnMoves_MoveCurrentArmy", "()V", Opcodes.RETURN, v -> call(v, "arrived", "()V"));
    for (String m : new String[]{"AttackBonus", "DefenseBonus"}) ends("Civilization", "getModifier_" + m, "()F", Opcodes.FRETURN, v -> { v.visitVarInsn(Opcodes.ALOAD, 0); call(v, "fight", "(FL" + P + "Civilization;)F"); });
    add("Commands", "execute", "(Ljava/lang/String;)V", v -> { v.visitVarInsn(Opcodes.ALOAD, 0); call(v, "console", "(Ljava/lang/String;)Z"); stop(v); });
    for (String m : new String[]{"IncomeTaxation", "IncomeProduction", "EconomyGrowth", "PopGrowth", "MilitaryUpkeep", "Administation"}) ends("Civilization", "getModifier_" + m, "()F", Opcodes.FRETURN, v -> call(v, "bonus", "(F)F"));
    add("Game_Action", "moveArmy", "(IIIIZZ)Z", v -> { v.visitVarInsn(Opcodes.ILOAD, 1); v.visitVarInsn(Opcodes.ILOAD, 2); v.visitVarInsn(Opcodes.ILOAD, 4); call(v, "beyond", "(III)Z"); Label l = new Label(); v.visitJumpInsn(Opcodes.IFEQ, l); v.visitInsn(Opcodes.ICONST_0); v.visitInsn(Opcodes.IRETURN); v.visitLabel(l); v.visitFrame(Opcodes.F_SAME, 0, null, 0, null); });
    for (String m : new String[]{"recruitArmy", "recruitArmyInstantly"}) { add("Game_Action", m, "(III)V", v -> { v.visitVarInsn(Opcodes.ILOAD, 1); v.visitVarInsn(Opcodes.ILOAD, 2); v.visitVarInsn(Opcodes.ILOAD, 3); call(v, "hiring", "(III)V"); }); ends("Game_Action", m, "(III)V", Opcodes.RETURN, v -> call(v, "hired", "()V")); }
    add("Event_Outcome_AddArmy", "outcomeAction", "()V", v -> { v.visitVarInsn(Opcodes.ALOAD, 0); v.visitMethodInsn(Opcodes.INVOKEVIRTUAL, P + "Event_Outcome_AddArmy", "getCivID", "()I", false); call(v, "gift", "(I)V"); v.visitVarInsn(Opcodes.ALOAD, 0); call(v, "supply", "(L" + P + "Event_Outcome_AddArmy;)Z"); stop(v); });
    ends("Game_Calendar", "getColonizationOfWastelandIsEnabled", "()Z", Opcodes.IRETURN, v -> call(v, "settle", "(Z)Z")); ends("Game_Calendar", "getCanColonize_TechLevel", "(I)Z", Opcodes.IRETURN, v -> call(v, "settle", "(Z)Z")); ends("Event_Outcome_AddArmy", "outcomeAction", "()V", Opcodes.RETURN, v -> call(v, "given", "()V"));
    add("Event_Outcome_ChangeOwner", "outcomeAction", "()V", v -> { v.visitVarInsn(Opcodes.ALOAD, 0); call(v, "sparedLand", "(L" + P + "Event_Outcome_ChangeOwner;)Z"); stop(v); });
    add("Event_Outcome_Occupy", "outcomeAction", "()V", v -> { v.visitVarInsn(Opcodes.ALOAD, 0); call(v, "spared", "(L" + P + "Event_Outcome_Occupy;)Z"); stop(v); }); add("Map_BG", "drawMinimapTexture_Generate", "(Lcom/badlogic/gdx/graphics/g2d/SpriteBatch;)V", v -> { call(v, "later", "()Z"); stop(v); });
    ends("ConfigINI", "readConfig", "()V", Opcodes.RETURN, v -> call(v, "size", "()V"));
    ends("AoCGame", "getIOSSafeAreaInsets_LeftRight", "()Lcom/badlogic/gdx/math/Vector2;", Opcodes.ARETURN, v -> call(v, "safe", "(Lcom/badlogic/gdx/math/Vector2;)Lcom/badlogic/gdx/math/Vector2;"));
    add("AI_Style", "relocateLostCapital", "(I)V", v -> { v.visitVarInsn(Opcodes.ILOAD, 1); call(v, "landless", "(I)Z"); stop(v); });
    System.out.println("engine methods connected " + total); } }
