package dev.marve.visuals.core;

import dev.marve.visuals.api.Canvas;
import dev.marve.visuals.api.Frame;
import dev.marve.visuals.api.Scene3D;
import dev.marve.visuals.api.TickCtx;
import dev.marve.visuals.util.Anim;
import java.util.ArrayList;
import java.util.List;

public abstract class Module {
   public final Marve ctx;
   public final String name;
   public final String description;
   public final String sub;
   public Category category;
   public final List<Setting<?>> settings = new ArrayList<>();
   private boolean enabled;
   public boolean locked;
   public boolean expanded;
   public boolean broken;
   public boolean guiInit;
   public final Anim.Smooth guiOn = new Anim.Smooth();
   public final Anim.Smooth guiExpand = new Anim.Smooth();

   protected Module(Marve ctx, String name, String description, Category category, String sub) {
      this.ctx = ctx;
      this.name = name;
      this.description = description;
      this.category = category;
      this.sub = sub;
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public void setEnabled(boolean e) {
      if (this.locked) {
         this.enabled = true;
      } else if (e != this.enabled) {
         this.enabled = e;

         try {
            if (e) {
               this.onEnable();
            } else {
               this.onDisable();
            }
         } catch (Throwable var3) {
            this.ctx.platform.log(this.name + ": " + var3);
         }
      }
   }

   public void toggle() {
      this.setEnabled(!this.enabled);
   }

   protected void defaultOn() {
      this.enabled = true;
   }

   protected void lock() {
      this.locked = true;
      this.enabled = true;
   }

   protected <S extends Setting<?>> S add(S s) {
      this.settings.add(s);
      return s;
   }

   protected Setting.Bool bool(String n, boolean d) {
      return this.add(new Setting.Bool(n, d));
   }

   protected Setting.Num num(String n, double d, double min, double max, double step) {
      return this.add(new Setting.Num(n, d, min, max, step));
   }

   protected Setting.Mode mode(String n, String d, String... o) {
      return this.add(new Setting.Mode(n, d, List.of(o)));
   }

   protected Setting.Color color(String n, int rgb) {
      return this.add(new Setting.Color(n, rgb));
   }

   protected Setting.Action action(String n, Runnable r) {
      return this.add(new Setting.Action(n, r));
   }

   public void onEnable() {
   }

   public void onDisable() {
   }

   public void onTick(TickCtx t) {
   }

   public void onHud(Canvas c) {
   }

   public void onWorld(Scene3D s, Frame f) {
   }
}
