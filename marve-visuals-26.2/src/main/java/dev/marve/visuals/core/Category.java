package dev.marve.visuals.core;

public enum Category {
   SKY("Sky", "Himmel & Aurora", 0x38BDF8),
   COMBAT("Hit Particles", "Treffer & Kills", 0xF43F5E),
   COSMETICS("Cosmetics", "Hut, Flügel, Trails", 0xC084FC),
   WORLD("World", "Atmosphäre", 0x34D399),
   HUD("HUD", "Anzeigen", 0xFBBF24),
   CLIENT("Client", "Theme & Presets", 0x818CF8);

   public final String label;
   public final String hint;
   public final int color;

   private Category(String label, String hint, int color) {
      this.label = label;
      this.hint = hint;
      this.color = color;
   }
}
