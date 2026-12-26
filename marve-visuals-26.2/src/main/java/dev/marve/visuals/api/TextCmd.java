package dev.marve.visuals.api;

public record TextCmd(
   String text,
   int font,
   float x,
   float y,
   float z,
   float yaw,
   float pitch,
   float scale,
   float dx,
   float dy,
   float dz,
   float rotY,
   float wordScale,
   int argb,
   boolean shadow,
   boolean seeThrough
) {
}
