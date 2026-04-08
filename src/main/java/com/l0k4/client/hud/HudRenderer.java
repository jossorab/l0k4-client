package com.l0k4.client.hud;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
public class HudRenderer {

    private static final int COLOR_WHITE   = 0xFFFFFFFF;
    private static final int COLOR_YELLOW  = 0xFFFFD700;
    private static final int COLOR_RED     = 0xFFFF4444;
    private static final int COLOR_GREEN   = 0xFF44FF88;
    private static final int COLOR_CYAN    = 0xFF44DDFF;
    private static final int COLOR_GRAY    = 0xFFAAAAAA;
    private static final int SHADOW        = 0x88000000;

    public void render(DrawContext ctx, float tickDelta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;
        if (mc.options.debugEnabled) return; // Ne pas afficher si F3 est ouvert

        ClientPlayerEntity player = mc.player;
        int screenW = mc.getWindow().getScaledWidth();

        renderCoords(ctx, mc, player, 4, 4);
        renderFpsPing(ctx, mc, screenW, 4);
        renderArmorDurability(ctx, mc, player, 4, 70);
    }

    // ─── Coordonnées ───────────────────────────────────────────────────────────
    private void renderCoords(DrawContext ctx, MinecraftClient mc,
                              ClientPlayerEntity player, int x, int y) {
        double px = player.getX();
        double py = player.getY();
        double pz = player.getZ();

        String coordText = String.format("§7XYZ: §f%.1f §7/ §f%.1f §7/ §f%.1f", px, py, pz);
        drawString(ctx, mc, coordText, x, y);

        // Chunk coords
        int cx = (int) Math.floor(px) >> 4;
        int cz = (int) Math.floor(pz) >> 4;
        String chunkText = String.format("§7Chunk: §f%d, %d", cx, cz);
        drawString(ctx, mc, chunkText, x, y + 11);

        // Direction
        String dir = getFacingDirection(player.getYaw());
        drawString(ctx, mc, "§7Face: §f" + dir, x, y + 22);

        // Biome
        mc.world.getBiome(player.getBlockPos()).getKey().ifPresent(key -> {
            String biomeName = key.getValue().getPath().replace("_", " ");
            biomeName = Character.toUpperCase(biomeName.charAt(0)) + biomeName.substring(1);
            drawString(ctx, mc, "§7Biome: §f" + biomeName, x, y + 33);
        });
    }

    // ─── FPS + Ping ────────────────────────────────────────────────────────────
    private void renderFpsPing(DrawContext ctx, MinecraftClient mc, int screenW, int y) {
        int fps = mc.getCurrentFps();
        int ping = 0;
        if (mc.getNetworkHandler() != null && mc.player != null) {
            var entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null) ping = entry.getLatency();
        }

        int fpsColor = fps >= 60 ? COLOR_GREEN : fps >= 30 ? COLOR_YELLOW : COLOR_RED;
        int pingColor = ping <= 80 ? COLOR_GREEN : ping <= 150 ? COLOR_YELLOW : COLOR_RED;

        String fpsStr = fps + " FPS";
        String pingStr = ping + " ms";
        int fpsW = mc.textRenderer.getWidth(fpsStr);
        int pingW = mc.textRenderer.getWidth(pingStr);

        ctx.drawText(mc.textRenderer, fpsStr, screenW - fpsW - 4, y, fpsColor, true);
        ctx.drawText(mc.textRenderer, pingStr, screenW - pingW - 4, y + 11, pingColor, true);
    }

    // ─── Armor + Item Durability ───────────────────────────────────────────────
    private void renderArmorDurability(DrawContext ctx, MinecraftClient mc,
                                       ClientPlayerEntity player, int x, int startY) {
        PlayerInventory inv = player.getInventory();

        drawString(ctx, mc, "§7━ Durabilité ━", x, startY);
        int y = startY + 11;

        // Armure (helmet, chest, legs, boots)
        String[] armorNames = {"§6Casque", "§6Plastron", "§6Jambières", "§6Bottes"};
        int[] armorSlots = {39, 38, 37, 36};
        for (int i = 0; i < 4; i++) {
            ItemStack stack = inv.getStack(armorSlots[i]);
            if (!stack.isEmpty() && stack.isDamageable()) {
                int dmg = stack.getDamage();
                int max = stack.getMaxDamage();
                int remaining = max - dmg;
                float pct = (float) remaining / max;
                int color = pct > 0.5f ? COLOR_GREEN : pct > 0.25f ? COLOR_YELLOW : COLOR_RED;
                String text = armorNames[i] + "§7: " + colorize(pct) + remaining + "§7/" + max;
                drawString(ctx, mc, text, x, y);
                y += 11;
            }
        }

        // Item en main
        ItemStack held = player.getMainHandStack();
        if (!held.isEmpty() && held.isDamageable()) {
            int dmg = held.getDamage();
            int max = held.getMaxDamage();
            int remaining = max - dmg;
            float pct = (float) remaining / max;
            String text = "§bMain§7: " + colorize(pct) + remaining + "§7/" + max;
            drawString(ctx, mc, text, x, y);
        }
    }

    // ─── Helpers ───────────────────────────────────────────────────────────────
    private void drawString(DrawContext ctx, MinecraftClient mc, String text, int x, int y) {
        ctx.drawText(mc.textRenderer, text, x, y, COLOR_WHITE, true);
    }

    private String colorize(float pct) {
        if (pct > 0.5f) return "§a";
        if (pct > 0.25f) return "§e";
        return "§c";
    }

    private String getFacingDirection(float yaw) {
        yaw = yaw % 360;
        if (yaw < 0) yaw += 360;
        if (yaw < 22.5 || yaw >= 337.5) return "Sud (Z+)";
        if (yaw < 67.5)  return "Sud-Ouest";
        if (yaw < 112.5) return "Ouest (X-)";
        if (yaw < 157.5) return "Nord-Ouest";
        if (yaw < 202.5) return "Nord (Z-)";
        if (yaw < 247.5) return "Nord-Est";
        if (yaw < 292.5) return "Est (X+)";
        return "Sud-Est";
    }
}
