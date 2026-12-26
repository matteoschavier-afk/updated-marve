package dev.marve.visuals.util;

import java.util.function.LongSupplier;

public final class Clock {
   public static LongSupplier source = System::nanoTime;

   private Clock() {
   }

   public static long nanos() {
      return source.getAsLong();
   }
}
