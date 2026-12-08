package com.goldpanning;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import java.util.Random;

/**
 * The panning mini-game. A marker slides back and forth along a bar.
 * Click (or press SPACE) when it is inside the green zone: gold center = PERFECT.
 * Each round the zone gets smaller and the marker gets faster.
 */
public class GuiPanning extends GuiScreen {

    private static final String[] MISS_TEXT = {"Splash!", "Whoops!", "Too slow!", "Sloshed it!", "Oof!"};

    private final int tx, ty, tz;
    private final Random rand = new Random();

    private int round, perfect, good, miss;
    private float marker, speed, zoneStart, zoneWidth;
    private int dir = 1;

    /** 0 = swishing, 1 = showing the result of one swish, 2 = finished */
    private int phase;
    private long lastTime = -1L, phaseEnd;

    private float swishAnim;
    private int swishSide = 1;

    private String feedback = "";
    private int feedbackColor = 0xFFFFFF;

    // decorations inside the pan
    private final int[] speckX = new int[44], speckY = new int[44], speckColor = new int[44];
    private final int[] goldX = new int[14], goldY = new int[14];

    public GuiPanning(int x, int y, int z) {
        this.tx = x;
        this.ty = y;
        this.tz = z;

        for (int i = 0; i < speckX.length; i++) {
            int[] p = randomInDisc(26);
            speckX[i] = p[0];
            speckY[i] = p[1];
            int g = 90 + rand.nextInt(80);
            speckColor[i] = 0xFF000000 | (g << 16) | ((g - 4) << 8) | (g - 10 + rand.nextInt(10));
        }
        for (int i = 0; i < goldX.length; i++) {
            int[] p = randomInDisc(24);
            goldX[i] = p[0];
            goldY[i] = p[1];
        }
        newRound();
    }

    private int[] randomInDisc(int radius) {
        while (true) {
            int a = rand.nextInt(radius * 2 + 1) - radius;
            int b = rand.nextInt(radius * 2 + 1) - radius;
            if (a * a + b * b <= radius * radius) return new int[]{a, b};
        }
    }

    private void newRound() {
        zoneWidth = 0.26F - round * 0.035F;
        zoneStart = 0.08F + rand.nextFloat() * (0.84F - zoneWidth);
        speed = 0.85F + round * 0.25F;
        marker = 0.0F;
        dir = 1;
    }

    // ------------------------------------------------------------------ input

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        swish();
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        if (keyCode == Keyboard.KEY_SPACE) {
            swish();
        } else {
            super.keyTyped(typedChar, keyCode); // ESC closes the screen, nothing is consumed
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    private void swish() {
        if (phase != 0) return;

        float center = zoneStart + zoneWidth / 2.0F;
        float perfectHalf = zoneWidth * 0.2F;
        String sound;
        float pitch = 1.0F;

        if (Math.abs(marker - center) <= perfectHalf) {
            perfect++;
            feedback = "PERFECT!";
            feedbackColor = 0xFFD700;
            sound = "random.orb";
        } else if (marker >= zoneStart && marker <= zoneStart + zoneWidth) {
            good++;
            feedback = "Nice swish!";
            feedbackColor = 0x66FF66;
            sound = "random.splash";
            pitch = 1.4F;
        } else {
            miss++;
            feedback = MISS_TEXT[rand.nextInt(MISS_TEXT.length)];
            feedbackColor = 0xFF5555;
            sound = "mob.villager.no";
            pitch = 1.3F;
        }

        playSound(sound, pitch);
        swishAnim = 1.0F;
        swishSide = -swishSide;
        phase = 1;
        phaseEnd = Minecraft.getSystemTime() + 450L;
    }

    private void playSound(String name, float pitch) {
        if (mc != null && mc.theWorld != null && mc.thePlayer != null) {
            mc.theWorld.playSound(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, name, 0.6F, pitch, false);
        }
    }

    // ------------------------------------------------------------------ logic

    private void update(long now, float dt) {
        if (phase == 0) {
            marker += dir * speed * dt;
            if (marker >= 1.0F) {
                marker = 1.0F;
                dir = -1;
            } else if (marker <= 0.0F) {
                marker = 0.0F;
                dir = 1;
            }
        } else if (phase == 1 && now >= phaseEnd) {
            round++;
            if (round >= GoldPanning.ROUNDS) {
                finish(now);
            } else {
                newRound();
                phase = 0;
            }
        } else if (phase == 2 && now >= phaseEnd) {
            mc.displayGuiScreen(null);
        }
        swishAnim = Math.max(0.0F, swishAnim - dt * 2.2F);
    }

    private void finish(long now) {
        phase = 2;
        phaseEnd = now + 1500L;
        GoldPanning.network.sendToServer(new PanResultPacket(tx, ty, tz, perfect, good, miss));

        float q = (perfect * 2.0F + good) / (GoldPanning.ROUNDS * 2.0F);
        if (q >= 0.9F) {
            feedback = "Gold Rush Legend!";
            feedbackColor = 0xFFD700;
        } else if (q >= 0.6F) {
            feedback = "Seasoned Prospector";
            feedbackColor = 0x66FF66;
        } else if (q >= 0.3F) {
            feedback = "Greenhorn";
            feedbackColor = 0xFFFFFF;
        } else {
            feedback = "Sloppy Splasher";
            feedbackColor = 0xFF5555;
        }
    }

    // ------------------------------------------------------------------ drawing

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        long now = Minecraft.getSystemTime();
        float dt = lastTime < 0L ? 0.0F : Math.min((now - lastTime) / 1000.0F, 0.05F);
        lastTime = now;
        update(now, dt);
        if (mc.currentScreen != this) return; // closed during update

        drawDefaultBackground();
        int cx = width / 2;
        int cy = height / 2;

        drawCenteredString(fontRendererObj, "Gold Panning", cx, cy - 104, 0xFFD700);
        String top = phase == 2 ? "Done!" : "Swish " + Math.min(round + 1, GoldPanning.ROUNDS) + " / " + GoldPanning.ROUNDS;
        drawCenteredString(fontRendererObj, top, cx, cy - 92, 0xCCCCCC);

        drawPan(cx, cy - 46, now);
        drawBar(cx, cy + 28);

        // big feedback text
        if (phase != 0) {
            GL11.glPushMatrix();
            GL11.glScalef(2.0F, 2.0F, 1.0F);
            drawCenteredString(fontRendererObj, feedback, cx / 2, (cy + 2) / 2, feedbackColor);
            GL11.glPopMatrix();
        }

        drawCenteredString(fontRendererObj, "Click or press SPACE when the marker is in the green zone",
                cx, cy + 62, 0xAAAAAA);
        drawCenteredString(fontRendererObj, "ESC to stop (nothing is used up)", cx, cy + 74, 0x777777);
        drawCenteredString(fontRendererObj,
                "Perfect: " + perfect + "   Good: " + good + "   Miss: " + miss, cx, cy + 90, 0xDDDDDD);
    }

    private void drawBar(int cx, int y) {
        int barW = 200, barH = 16;
        int x = cx - barW / 2;

        drawRect(x - 2, y - 2, x + barW + 2, y + barH + 2, 0xFF000000);
        drawRect(x, y, x + barW, y + barH, 0xFF3C3C3C);

        int z1 = x + (int) (zoneStart * barW);
        int z2 = z1 + (int) (zoneWidth * barW);
        drawRect(z1, y, z2, y + barH, 0xFF2E9E3A);

        float center = zoneStart + zoneWidth / 2.0F;
        float ph = zoneWidth * 0.2F;
        int p1 = x + (int) ((center - ph) * barW);
        int p2 = x + (int) ((center + ph) * barW);
        drawRect(p1, y, p2, y + barH, 0xFFE8C020);

        if (phase != 2) {
            int mx = x + (int) (marker * barW);
            drawRect(mx - 2, y - 5, mx + 2, y + barH + 5, 0xFFFFFFFF);
        }
    }

    private void drawPan(int cx, int cy, long now) {
        int rock = (int) (Math.sin(now / 200.0D) * 3.0D + swishAnim * swishSide * 16.0F);
        int px = cx + rock;
        int slosh = (int) (swishAnim * swishSide * -6.0F);

        // handle
        drawRect(px + 34, cy - 3, px + 78, cy + 3, 0xFF7A5230);
        drawRect(px + 34, cy + 1, px + 78, cy + 3, 0xFF5E3F22);

        // pan body
        disc(px, cy, 38, 0xFF2E2E2E);
        disc(px, cy, 35, 0xFF8C8C94);
        disc(px, cy, 31, 0xFF3D4A5C);
        disc(px, cy, 31, 0x884F86C6); // water

        // gravel
        for (int i = 0; i < speckX.length; i++) {
            int sx = px + speckX[i] + slosh;
            int sy = cy + speckY[i];
            drawRect(sx, sy, sx + 2, sy + 2, speckColor[i]);
        }

        // gold flecks appear as you swish well
        int flecks = Math.min(goldX.length, 1 + perfect * 3 + good);
        for (int i = 0; i < flecks; i++) {
            int gx = px + goldX[i] + slosh;
            int gy = cy + goldY[i];
            drawRect(gx, gy, gx + 2, gy + 2, 0xFFF2C91E);
        }
    }

    private void disc(int cx, int cy, int r, int color) {
        for (int dy = -r; dy <= r; dy++) {
            int hw = (int) Math.sqrt(r * r - dy * dy);
            drawRect(cx - hw, cy + dy, cx + hw, cy + dy + 1, color);
        }
    }
}
