package dev.marve.visuals.api;

public interface Input {
   boolean forward();

   boolean left();

   boolean back();

   boolean right();

   boolean attack();

   boolean use();

   boolean jump();
}
