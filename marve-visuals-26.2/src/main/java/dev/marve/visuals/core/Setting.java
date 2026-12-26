package dev.marve.visuals.core;

import dev.marve.visuals.util.Colors;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

public abstract class Setting<T> {
   public final String name;
   protected T value;
   private final T def;
   public boolean hidden;
   public Supplier<Boolean> vis = () -> true;

   protected Setting(String name, T def) {
      this.name = name;
      this.value = def;
      this.def = def;
   }

   public T get() {
      return this.value;
   }

   public void set(T v) {
      this.value = v;
   }

   public void reset() {
      this.set(this.def);
   }

   public boolean visible() {
      return !this.hidden && this.vis.get();
   }

   public boolean persistent() {
      return true;
   }

   public abstract Object save();

   public abstract void load(Object var1);

   public static class Action extends Setting<Boolean> {
      public final Runnable run;

      public Action(String n, Runnable r) {
         super(n, false);
         this.run = r;
      }

      @Override
      public boolean persistent() {
         return false;
      }

      @Override
      public Object save() {
         return null;
      }

      @Override
      public void load(Object o) {
      }
   }

   public static class Bool extends Setting<Boolean> {
      public Bool(String n, boolean d) {
         super(n, d);
      }

      @Override
      public Object save() {
         return this.value;
      }

      @Override
      public void load(Object o) {
         if (o instanceof Boolean b) {
            this.value = b;
         }
      }
   }

   public static class Color extends Setting<Integer> {
      private final float[] hsb = new float[3];

      public Color(String n, int rgb) {
         super(n, rgb & 16777215);
         System.arraycopy(Colors.toHsb(this.value), 0, this.hsb, 0, 3);
      }

      public void set(Integer v) {
         this.value = v & 16777215;
         System.arraycopy(Colors.toHsb(this.value), 0, this.hsb, 0, 3);
      }

      public float[] hsb() {
         return (float[])this.hsb.clone();
      }

      public void setHsb(float h, float s, float v) {
         this.hsb[0] = h;
         this.hsb[1] = s;
         this.hsb[2] = v;
         this.value = Colors.hsb(h, s, v);
      }

      @Override
      public Object save() {
         return (double)this.value.intValue();
      }

      @Override
      public void load(Object o) {
         if (o instanceof Number n) {
            this.set(n.intValue());
         }
      }
   }

   public static class Mode extends Setting<String> {
      public List<String> options;

      public Mode(String n, String d, List<String> o) {
         super(n, d);
         this.options = new ArrayList<>(o);
      }

      public boolean is(String s) {
         return this.value.equals(s);
      }

      public void set(String v) {
         if (this.options.contains(v)) {
            this.value = v;
         }
      }

      public void setOptions(List<String> o) {
         this.options = new ArrayList<>(o);
         if (!this.options.contains(this.value) && !this.options.isEmpty()) {
            this.value = this.options.get(0);
         }
      }

      public void step(int dir) {
         int i = Math.max(0, this.options.indexOf(this.value));
         this.value = this.options.get(Math.floorMod(i + dir, this.options.size()));
      }

      @Override
      public Object save() {
         return this.value;
      }

      @Override
      public void load(Object o) {
         if (o instanceof String s) {
            this.set(s);
         }
      }
   }

   public static class Num extends Setting<Double> {
      public final double min;
      public final double max;
      public final double step;

      public Num(String n, double d, double min, double max, double step) {
         super(n, d);
         this.min = min;
         this.max = max;
         this.step = step;
      }

      public void set(Double v) {
         this.setRaw(v);
      }

      public void setRaw(double v) {
         if (this.step > 0.0) {
            v = Math.round(v / this.step) * this.step;
         }

         this.value = Math.max(this.min, Math.min(this.max, v));
      }

      public float f() {
         return this.value.floatValue();
      }

      public int i() {
         return (int)Math.round(this.value);
      }

      public String display() {
         return this.step >= 1.0 ? String.valueOf(this.i()) : String.format(Locale.ROOT, this.step >= 0.1 ? "%.1f" : "%.2f", this.value);
      }

      @Override
      public Object save() {
         return this.value;
      }

      @Override
      public void load(Object o) {
         if (o instanceof Number n) {
            this.setRaw(n.doubleValue());
         }
      }
   }
}
