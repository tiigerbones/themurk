package com.enchantedwisp.murk.client.presence;

//? if >=1.21 {
import com.enchantedwisp.murk.TheMurk;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;

import java.io.InputStream;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

// Texture ids for the Dread HUD art, plus the frame layout of the animated vein textures.
public final class MurkTextures {
    public static final int EYE_FRAMES = 8;
    public static final int EYE_SIZE = 16;
    public static final int VEIN_STAGES = 4;

    private static final Identifier[] EYE_SPRITES = new ResourceLocation[EYE_FRAMES];
    private static final Identifier[] VEIN_TEXTURES = new ResourceLocation[VEIN_STAGES];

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
//?} else {
/*import com.enchantedwisp.murk.TheMurk;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;

import java.io.InputStream;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class MurkTextures {
    public static final int EYE_FRAMES = 8;
    public static final int EYE_SIZE = 16;
    public static final int VEIN_STAGES = 4;

    private static final Identifier[] EYE_TEXTURES = new ResourceLocation[EYE_FRAMES];
    private static final Identifier[] VEIN_TEXTURES = new ResourceLocation[VEIN_STAGES];

    private static final long RECHECK_MS = 5000L;
    private static final Map<Identifier, Animation> ANIMATIONS = new HashMap<>();
    private static long lastCheck;

    static {
        for (int i = 0; i < EYE_FRAMES; i++) {
            EYE_TEXTURES[i] = Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "textures/gui/sprites/hud/dread_eye_" + i + ".png");
        }
        for (int i = 0; i < VEIN_STAGES; i++) {
            VEIN_TEXTURES[i] = Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "textures/misc/dread_veins_" + (i + 1) + ".png");
        }
    }

    private MurkTextures() {}

    // Texture of one eye openness frame: textures/gui/sprites/hud/dread_eye_<frame>.png.
    public static Identifier eyeTexture(int frame) {
        return EYE_TEXTURES[Math.clamp(frame, 0, EYE_FRAMES - 1)];
    }

    // stage is 1-based.
    public static Identifier veinTexture(int stage) {
        return VEIN_TEXTURES[Math.clamp(stage, 1, VEIN_STAGES) - 1];
    }

    /^*
     * Frame layout of an animated texture. Frames are stacked top to bottom in one PNG. Frame height
     * defaults to width * defaultRatio unless the .png.mcmeta gives "height". Optional mcmeta:
     * <pre>{ "animation": { "frametime": 3, "interpolate": true, "height": 256, "frames": [0, 1, {"index": 2, "time": 4}] } }</pre>
     * order lists the frame indices to play and their times, in ticks.
     ^/
    public record Animation(int textureWidth, int textureHeight, int frameHeight, int frames,
                            int[] order, int[] times, int totalTime, boolean interpolate) {
        static final Animation MISSING = new Animation(1, 1, 1, 1, new int[]{0}, new int[]{1}, 1, false);

        // Frame index to show at this time, and the next one plus how far along (0-1) for interpolation.
        public int frameAt(float time) {
            return order[slotAt(time)];
        }

        public int nextFrameAt(float time) {
            return order[(slotAt(time) + 1) % order.length];
        }

        public float blendAt(float time) {
            float t = wrap(time);
            int slot = 0;
            float start = 0.0f;
            while (slot < order.length - 1 && t >= start + times[slot]) {
                start += times[slot];
                slot++;
            }
            return Math.clamp((t - start) / times[slot], 0.0f, 1.0f);
        }

        private int slotAt(float time) {
            float t = wrap(time);
            int slot = 0;
            float start = 0.0f;
            while (slot < order.length - 1 && t >= start + times[slot]) {
                start += times[slot];
                slot++;
            }
            return slot;
        }

        private float wrap(float time) {
            float t = time % totalTime;
            return t < 0 ? t + totalTime : t;
        }
    }

    public static Animation veinAnimation(int stage) {
        return animation(veinTexture(stage), 0.5f);
    }

    public static Animation eyeAnimation(int frame) {
        return animation(eyeTexture(frame), 1.0f);
    }

    private static Animation animation(Identifier id, float defaultRatio) {
        // Re-read every few seconds so a resource pack reload (F3+T) picks up changed art.
        long now = System.currentTimeMillis();
        if (now - lastCheck > RECHECK_MS) {
            ANIMATIONS.clear();
            lastCheck = now;
        }
        return ANIMATIONS.computeIfAbsent(id, key -> loadAnimation(key, defaultRatio));
    }

    private static Animation loadAnimation(Identifier id, float defaultRatio) {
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

        int frameHeight = Math.max(1, Math.round(width * defaultRatio));
        int frametime = 2;
        boolean interpolate = false;
        JsonArray frameList = null;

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
                    if (animation.has("frames") && animation.get("frames").isJsonArray()) {
                        frameList = animation.getAsJsonArray("frames");
                    }
                }
            } catch (Exception e) {
                TheMurk.LOGGER.warn("Could not read {}", metaId, e);
            }
        }

        frameHeight = Math.min(frameHeight, height);
        int frames = Math.max(1, height / frameHeight);

        List<int[]> entries = new ArrayList<>();
        if (frameList != null) {
            for (JsonElement entry : frameList) {
                if (entry.isJsonPrimitive()) {
                    entries.add(new int[]{entry.getAsInt(), frametime});
                } else if (entry.isJsonObject()) {
                    JsonObject obj = entry.getAsJsonObject();
                    entries.add(new int[]{GsonHelper.getAsInt(obj, "index", 0), Math.max(1, GsonHelper.getAsInt(obj, "time", frametime))});
                }
            }
        }
        if (entries.isEmpty()) {
            for (int i = 0; i < frames; i++) {
                entries.add(new int[]{i, frametime});
            }
        }

        int[] order = new int[entries.size()];
        int[] times = new int[entries.size()];
        int total = 0;
        for (int i = 0; i < entries.size(); i++) {
            order[i] = Math.clamp(entries.get(i)[0], 0, frames - 1);
            times[i] = entries.get(i)[1];
            total += times[i];
        }
        return new Animation(width, height, frameHeight, frames, order, times, Math.max(1, total), interpolate);
    }

    private static int readInt(byte[] bytes, int offset) {
        return ((bytes[offset] & 0xFF) << 24) | ((bytes[offset + 1] & 0xFF) << 16)
                | ((bytes[offset + 2] & 0xFF) << 8) | (bytes[offset + 3] & 0xFF);
    }
}
*///?}
