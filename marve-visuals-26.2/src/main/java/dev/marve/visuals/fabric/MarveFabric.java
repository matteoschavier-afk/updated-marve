package dev.marve.visuals.fabric;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.arguments.StringArgumentType;
import dev.marve.visuals.api.*;
import dev.marve.visuals.core.Marve;
import dev.marve.visuals.gui.ClickGui;
import dev.marve.visuals.gui.HudEditor;
import dev.marve.visuals.modules.KillEffectsModule;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Camera;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class MarveFabric implements ClientModInitializer, Platform {
   public static Marve marve;
   private final Minecraft mc = Minecraft.getInstance();
   private ClickGui gui;
   private LivingEntity target;
   private long targetAt;

   @Override
   public void onInitializeClient() {
      KeyMapping.Category cat = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("marve", "main"));
      KeyMapping menu = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.marve.menu", InputConstants.Type.KEYSYM, 295, cat));
      KeyMapping hud = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.marve.hud", InputConstants.Type.KEYSYM, 72, cat));
      ClientLifecycleEvents.CLIENT_STARTED.register(client -> marve = new Marve(this));
      ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
         if (marve != null) marve.shutdown();
      });
      ClientTickEvents.END_CLIENT_TICK.register(client -> {
         if (marve == null) return;
         while (menu.consumeClick()) {
            if (gui == null) gui = new ClickGui(marve);
            client.gui.setScreen(new MenuScreen(gui));
         }
         while (hud.consumeClick()) client.gui.setScreen(new HudScreen(new HudEditor(marve)));
         checkKill(client);
         if (!client.isPaused()) {
            marve.tick(new TickCtx(client.player == null ? null : view(client.player, true, 1.0F)));
         }
      });
      HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("marve", "hud"), (g, delta) -> {
         if (marve != null) marve.hud(new GuiCanvas(g, false));
      });
      LevelRenderEvents.COLLECT_SUBMITS.register(ctx -> {
         if (marve == null || mc.level == null) return;
         float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);
         Camera cam = mc.gameRenderer.mainCamera();
         Vec3 pos = ctx.levelState().cameraRenderState.pos;
         List<PlayerView> players = new ArrayList<>();
         for (Player p : mc.level.players()) players.add(view(p, p == mc.player, partial));
         marve.world(new WorldScene(ctx.poseStack(), ctx.submitNodeCollector()),
            new Frame(pos.x, pos.y, pos.z, cam.yRot(), cam.xRot(), partial, cam.isDetached(), players));
      });
      AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
         if (world.isClientSide()) {
            if (entity instanceof LivingEntity living) {
               target = living;
               targetAt = System.currentTimeMillis();
            }
            if (marve != null) marve.attack(entity.getX(), entity.getY(), entity.getZ(), entity.getBbHeight());
         }
         return InteractionResult.PASS;
      });
      ClientCommandRegistrationCallback.EVENT.register((d, access) -> d.register(
         ClientCommands.literal("marve")
            .executes(c -> {
               if (marve != null) marve.command(new String[0]);
               return 1;
            })
            .then(ClientCommands.argument("args", StringArgumentType.greedyString()).executes(c -> {
               if (marve != null) marve.command(StringArgumentType.getString(c, "args").trim().split("\\s+"));
               return 1;
            }))));
   }

   private void checkKill(Minecraft client) {
      if (target == null) return;
      if (client.level == null || target.level() != client.level || System.currentTimeMillis() - targetAt > 5000L) {
         target = null;
      } else if (target.isDeadOrDying()) {
         KillEffectsModule k = marve.modules.get(KillEffectsModule.class);
         if (k.isEnabled()) k.burst(target.getX(), target.getY(), target.getZ());
         target = null;
      }
   }

   private static PlayerView view(Player p, boolean self, float partial) {
      Vec3 v = p.getPosition(partial);
      return new PlayerView(self, p.isInvisible(), v.x, v.y, v.z, p.getBbHeight());
   }

   @Override
   public int[] targetBlock() {
      if (mc.level != null && mc.hitResult instanceof BlockHitResult h && h.getType() == HitResult.Type.BLOCK) {
         BlockPos p = h.getBlockPos();
         return new int[]{p.getX(), p.getY(), p.getZ()};
      }
      return null;
   }

   @Override
   public void log(String m) { System.out.println("[Marve] " + m); }

   @Override
   public void chat(String m) {
      mc.execute(() -> {
         if (mc.player != null) mc.player.sendSystemMessage(Component.literal(m));
      });
   }

   @Override
   public Path configDir() { return FabricLoader.getInstance().getConfigDir(); }

   @Override
   public void openUrl(String url) { Util.getPlatform().openUri(url); }

   @Override
   public int textWidth(String s, int font) { return mc.font.width(WorldScene.styled(s, font)); }

   @Override
   public int fps() { return mc.getFps(); }

   @Override
   public Input input() {
      Options o = mc.options;
      return new Input() {
         public boolean forward() { return o.keyUp.isDown(); }
         public boolean left() { return o.keyLeft.isDown(); }
         public boolean back() { return o.keyDown.isDown(); }
         public boolean right() { return o.keyRight.isDown(); }
         public boolean attack() { return o.keyAttack.isDown(); }
         public boolean use() { return o.keyUse.isDown(); }
         public boolean jump() { return o.keyJump.isDown(); }
      };
   }
}
