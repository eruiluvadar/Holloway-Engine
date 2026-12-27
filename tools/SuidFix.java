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

import org.objectweb.asm.*;
import java.io.*; import java.lang.reflect.*; import java.net.*; import java.nio.file.*; import java.util.*; import java.util.zip.*;

public class SuidFix {
  public static void main(String[] a) throws Exception {
    URLClassLoader cl = new URLClassLoader(new URL[]{ new File(a[2]).toURI().toURL() }, null);
    int patched = 0, total = 0;
    try (ZipInputStream in = new ZipInputStream(new FileInputStream(a[0]));
         ZipOutputStream out = new ZipOutputStream(new FileOutputStream(a[1]))) {
      ZipEntry e;
      while ((e = in.getNextEntry()) != null) {
        byte[] b = in.readAllBytes();
        String n = e.getName();
        if (n.endsWith(".class") && n.startsWith("age/")) {
          String cn = n.substring(0, n.length() - 6).replace('/', '.');
          try {
            Class<?> c = Class.forName(cn, false, cl);
            if (Serializable.class.isAssignableFrom(c) && !c.isInterface() && !c.isEnum() && !hasSuid(c)) {
              total++;
              long suid = ObjectStreamClass.lookup(c).getSerialVersionUID();
              ClassReader cr = new ClassReader(b);
              ClassWriter cw = new ClassWriter(0);
              cr.accept(new ClassVisitor(Opcodes.ASM9, cw) {
                @Override public void visitEnd() {
                  cv.visitField(Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC | Opcodes.ACC_FINAL,
                      "serialVersionUID", "J", null, suid).visitEnd();
                  super.visitEnd();
                }
              }, 0);
              b = cw.toByteArray();
              patched++;
            }
          } catch (Throwable t) { System.err.println("skip " + cn + ": " + t); }
        }
        out.putNextEntry(new ZipEntry(n)); out.write(b); out.closeEntry();
      }
    }
    System.out.println("SuidFix: added serialVersionUID to " + patched + " of " + total + " classes");
  }
  static boolean hasSuid(Class<?> c) {
    try { Field f = c.getDeclaredField("serialVersionUID"); return Modifier.isStatic(f.getModifiers()); }
    catch (NoSuchFieldException x) { return false; }
  }
}
