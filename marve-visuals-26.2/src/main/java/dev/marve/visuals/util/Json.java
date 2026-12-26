package dev.marve.visuals.util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public final class Json {
   private final String s;
   private int i;
   private int depth;

   private Json(String s) {
      this.s = s;
   }

   public static Map<String, Object> obj(Object o) {
      return (Map<String, Object>)(o instanceof Map<?, ?> m ? m : null);
   }

   public static String str(Object o, String d) {
      return o instanceof String x ? x : d;
   }

   public static double num(Object o, double d) {
      return o instanceof Number n ? n.doubleValue() : d;
   }

   public static Object parse(String text) {
      Json p = new Json(text);
      Object v = p.value();
      p.ws();
      if (p.i != text.length()) {
         throw p.err();
      } else {
         return v;
      }
   }

   private IllegalArgumentException err() {
      return new IllegalArgumentException("JSON-Fehler bei Position " + this.i);
   }

   private void ws() {
      while (this.i < this.s.length() && Character.isWhitespace(this.s.charAt(this.i))) {
         this.i++;
      }
   }

   private char peek() {
      this.ws();
      if (this.i >= this.s.length()) {
         throw this.err();
      } else {
         return this.s.charAt(this.i);
      }
   }

   private boolean eat(char c) {
      if (this.peek() != c) {
         return false;
      } else {
         this.i++;
         return true;
      }
   }

   private void need(char c) {
      if (!this.eat(c)) {
         throw this.err();
      }
   }

   private Object value() {
      if (++this.depth > 64) {
         throw this.err();
      } else {
         char c = this.peek();
         Object out;
         if (c == '{') {
            this.i++;
            Map<String, Object> m = new LinkedHashMap<>();
            if (!this.eat('}')) {
               do {
                  String k = this.string();
                  this.need(':');
                  m.put(k, this.value());
               } while (this.eat(','));

               this.need('}');
            }

            out = m;
         } else if (c == '[') {
            this.i++;
            List<Object> l = new ArrayList<>();
            if (!this.eat(']')) {
               do {
                  l.add(this.value());
               } while (this.eat(','));

               this.need(']');
            }

            out = l;
         } else if (c == '"') {
            out = this.string();
         } else if (this.s.startsWith("true", this.i)) {
            this.i += 4;
            out = true;
         } else if (this.s.startsWith("false", this.i)) {
            this.i += 5;
            out = false;
         } else if (this.s.startsWith("null", this.i)) {
            this.i += 4;
            out = null;
         } else {
            int a = this.i;

            while (this.i < this.s.length() && "+-.eE0123456789".indexOf(this.s.charAt(this.i)) >= 0) {
               this.i++;
            }

            if (a == this.i) {
               throw this.err();
            }

            out = Double.parseDouble(this.s.substring(a, this.i));
         }

         this.depth--;
         return out;
      }
   }

   private String string() {
      this.need('"');
      StringBuilder b = new StringBuilder();

      while (this.i < this.s.length()) {
         char c = this.s.charAt(this.i++);
         if (c == '"') {
            return b.toString();
         }

         if (c != '\\') {
            b.append(c);
         } else {
            if (this.i >= this.s.length()) {
               throw this.err();
            }

            char e = this.s.charAt(this.i++);
            switch (e) {
               case 'b':
                  b.append('\b');
                  break;
               case 'c':
               case 'd':
               case 'e':
               case 'g':
               case 'h':
               case 'i':
               case 'j':
               case 'k':
               case 'l':
               case 'm':
               case 'o':
               case 'p':
               case 'q':
               case 's':
               default:
                  b.append(e);
                  break;
               case 'f':
                  b.append('\f');
                  break;
               case 'n':
                  b.append('\n');
                  break;
               case 'r':
                  b.append('\r');
                  break;
               case 't':
                  b.append('\t');
                  break;
               case 'u':
                  if (this.i + 4 > this.s.length()) {
                     throw this.err();
                  }

                  b.append((char)Integer.parseInt(this.s.substring(this.i, this.i + 4), 16));
                  this.i += 4;
            }
         }
      }

      throw this.err();
   }

   public static String write(Object o) {
      StringBuilder b = new StringBuilder();
      write(o, b);
      return b.toString();
   }

   private static void write(Object o, StringBuilder b) {
      if (o instanceof Map<?, ?> m) {
         b.append('{');
         String sep = "";

         for (Entry<?, ?> e : m.entrySet()) {
            b.append(sep);
            write(String.valueOf(e.getKey()), b);
            b.append(':');
            write(e.getValue(), b);
            sep = ",";
         }

         b.append('}');
      } else if (o instanceof List<?> l) {
         b.append('[');
         String sep = "";

         for (Object e : l) {
            b.append(sep);
            write(e, b);
            sep = ",";
         }

         b.append(']');
      } else if (o instanceof String x) {
         b.append('"');

         for (char c : x.toCharArray()) {
            if (c == '"' || c == '\\') {
               b.append('\\').append(c);
            } else if (c < ' ') {
               b.append(String.format("\\u%04x", Integer.valueOf(c)));
            } else {
               b.append(c);
            }
         }

         b.append('"');
      } else {
         b.append(o);
      }
   }
}
