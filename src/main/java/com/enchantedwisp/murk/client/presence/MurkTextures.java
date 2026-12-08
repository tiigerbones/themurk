package com.enchantedwisp.murk.client.presence;

import com.enchantedwisp.murk.TheMurk;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.GsonHelper;

import java.io.InputStream;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

// Texture ids for the Dread HUD art, plus the frame layout of the animated vein textures.
@Environment(EnvType.CLIENT)
public final class MurkTextures {
    public static final int EYE_FRAMES = 8;
    public static final int EYE_SIZE = 16;
    public static final int VEIN_STAGES = 4;

    private static final Identifier[] EYE_SPRITES = new Identifier[EYE_FRAMES];
    private static final Identifier[] VEIN_TEXTURES = new Identifier[VEIN_STAGES];

    private static final long RECHECK_MS = 5000L;
    private static final Map<Identifier, Animation> ANIMATIONS = new HashMap<>();
    private static long lastCheck;

    static {
        for (int i = 0; i < EYE_FRAMES; i++) {
            EYE_SPRITES[i] = Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "hud/dread_eye_" + i);
        }
        for (int i = 0; i < VEIN_STAGES; i++) {
            VEIN_TEXTURES[i] = Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "textures/misc/dread_veins_" + (i + 1) + ".png");
        }
    }

    private MurkTextures() {}

    // Sprite id for blitSprite; the file lives at textures/gui/sprites/hud/dread_eye_<frame>.png.
    public static Identifier eyeSprite(int frame) {
        return EYE_SPRITES[Math.clamp(frame, 0, EYE_FRAMES - 1)];
    }

    // stage is 1-based.
    public static Identifier veinTexture(int stage) {
        return VEIN_TEXTURES[Math.clamp(stage, 1, VEIN_STAGES) - 1];
    }

    /**
     * Frame layout of a vein texture. Frames are stacked top to bottom in one PNG, each with a 2:1
     * width:height ratio unless the .png.mcmeta gives "height". A plain 512x256 PNG is one frame.
     * Optional dread_veins_N.png.mcmeta:
     * <pre>{ "animation": { "frametime": 3, "interpolate": true, "height": 256 } }</pre>
     */
    public record Animation(int textureWidth, int textureHeight, int frameHeight, int frames, int frametime, boolean interpolate) {
        static final Animation MISSING = new Animation(1, 1, 1, 1, 1, false);
    }

    public static Animation veinAnimation(int stage) {
        Identifier id = veinTexture(stage);
        // Re-read every few seconds so a resource pack reload (F3+T) picks up changed art.
        long now = System.currentTimeMillis();
        if (now - lastCheck > RECHECK_MS) {
            ANIMATIONS.clear();
            lastCheck = now;
        }
        return ANIMATIONS.computeIfAbsent(id, MurkTextures::loadAnimation);
    }

    private static Animation loadAnimation(Identifier id) {
        ResourceManager manager = Minecraft.getInstance().getResourceManager();
        Optional<Resource> png = manager.getResource(id);
        if (png.isEmpty()) return Animation.MISSING;

        int width;
        int height;
        try (InputStream in = png.get().open()) {
            // PNG header: 8-byte signature, IHDR length + type, then width and height as big-endian ints.
            byte[] header = in.readNBytes(24);
            if (header.length < 24) return Animation.MISSING;
            width = readInt(header, 16);
            height = readInt(header, 20);
        } catch (Exception e) {
            TheMurk.LOGGER.warn("Could not read size of {}", id, e);
            return Animation.MISSING;
        }

        int frameHeight = Math.max(1, width / 2);
        int frametime = 2;
        boolean interpolate = false;

        Identifier metaId = id.withPath(id.getPath() + ".mcmeta");
        Optional<Resource> meta = manager.getResource(metaId);
        if (meta.isPresent()) {
            try (Reader reader = meta.get().openAsReader()) {
                JsonElement json = JsonParser.parseReader(reader);
                if (json.isJsonObject() && json.getAsJsonObject().has("animation")) {
                    JsonObject animation = GsonHelper.getAsJsonObject(json.getAsJsonObject(), "animation");
                    frametime = Math.max(1, GsonHelper.getAsInt(animation, "frametime", frametime));
                    interpolate = GsonHelper.getAsBoolean(animation, "interpolate", false);
                    frameHeight = Math.max(1, GsonHelper.getAsInt(animation, "height", frameHeight));
                }
            } catch (Exception e) {
                TheMurk.LOGGER.warn("Could not read {}", metaId, e);
            }
        }

        frameHeight = Math.min(frameHeight, height);
        int frames = Math.max(1, height / frameHeight);
        return new Animation(width, height, frameHeight, frames, frametime, interpolate);
    }

    private static int readInt(byte[] bytes, int offset) {
        return ((bytes[offset] & 0xFF) << 24) | ((bytes[offset + 1] & 0xFF) << 16)
                | ((bytes[offset + 2] & 0xFF) << 8) | (bytes[offset + 3] & 0xFF);
    }
}
