package dev.marve.visuals.fabric;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.marve.visuals.api.Scene3D;
import dev.marve.visuals.api.TextCmd;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;

final class WorldScene implements Scene3D {
   private static final String[] FONTS = {"default", "uniform", "alt", "illageralt"};
   private final PoseStack pose;
   private final SubmitNodeCollector out;

   WorldScene(PoseStack pose, SubmitNodeCollector out) {
      this.pose = pose;
      this.out = out;
   }

   static Component styled(String s, int font) {
      Identifier id = Identifier.withDefaultNamespace(FONTS[Math.floorMod(font, FONTS.length)]);
      return Component.literal(s).withStyle(st -> st.withFont(new FontDescription.Resource(id)));
   }

   @Override
   public void triangles(float[] xyz, int[] argb, int vertices, boolean additive) {
      // Kopien: die Module verwenden ihre Puffer weiter, gezeichnet wird spaeter.
      float[] p = java.util.Arrays.copyOf(xyz, vertices * 3);
      int[] c = java.util.Arrays.copyOf(argb, vertices);
      out.submitCustomGeometry(pose, additive ? RenderTypes.lightning() : RenderTypes.debugFilledBox(), (last, buffer) -> {
         for (int t = 0; t + 2 < c.length; t += 3) {
            // Render-Typen erwarten Vierecke: letzten Eckpunkt doppeln
            for (int i : new int[]{t, t + 1, t + 2, t + 2}) {
               buffer.addVertex(last, p[i * 3], p[i * 3 + 1], p[i * 3 + 2]).setColor(c[i]);
            }
         }
      });
   }

   @Override
   public void text(TextCmd t) {
      Font font = Minecraft.getInstance().font;
      Component text = styled(t.text(), t.font());
      pose.pushPose();
      pose.translate(t.x(), t.y(), t.z());
      pose.mulPose(Axis.YP.rotationDegrees(-t.yaw()));
      pose.mulPose(Axis.XP.rotationDegrees(t.pitch()));
      pose.scale(-t.scale(), -t.scale(), t.scale());
      pose.translate(t.dx(), t.dy(), t.dz());
      pose.mulPose(Axis.YP.rotationDegrees(t.rotY()));
      pose.scale(t.wordScale(), t.wordScale(), t.wordScale());
      out.submitText(pose, -font.width(text) / 2.0F, -4.0F, text.getVisualOrderText(), t.shadow(),
         t.seeThrough() ? Font.DisplayMode.SEE_THROUGH : Font.DisplayMode.NORMAL, 15728880, t.argb(), 0, 0);
      pose.popPose();
   }
}
