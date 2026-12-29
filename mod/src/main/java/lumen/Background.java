package lumen;

import java.io.DataInputStream;
import java.nio.ByteBuffer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

/** Живой фон меню: кадры из видео по кругу, без звука. */
final class Background {
    static final int W = 1280, H = 720;
    static final Identifier ID = Identifier.of("lumen", "live_bg");
    private static NativeImageBackedTexture texture;
    private static byte[][] frames;
    private static int loaded = -1, shown = -1;

    /** true, если кадр готов и его можно рисовать под ID. */
    static boolean frame(int video) {
        try {
            if (loaded != video) load(video);
            if (frames == null) return false;
            int index = (int) (System.currentTimeMillis() / 83 % frames.length);
            if (index != shown) {
                decode(frames[index]);
                shown = index;
            }
            return true;
        } catch (Exception e) {
            frames = null;
            return false;
        }
    }

    private static void load(int video) throws java.io.IOException {
        loaded = video;
        shown = -1;
        frames = null;
        var res = MinecraftClient.getInstance().getResourceManager().getResource(Identifier.of("lumen", "bg/" + video + ".bin"));
        if (res.isEmpty()) return;
        try (var in = new DataInputStream(res.get().getInputStream())) {
            byte[][] all = new byte[in.readInt()][];
            for (int i = 0; i < all.length; i++) {
                all[i] = new byte[in.readInt()];
                in.readFully(all[i]);
            }
            frames = all;
        }
    }

    private static void decode(byte[] jpg) {
        ByteBuffer data = MemoryUtil.memAlloc(jpg.length);
        try (MemoryStack stack = MemoryStack.stackPush()) {
            data.put(jpg).flip();
            var w = stack.mallocInt(1);
            var h = stack.mallocInt(1);
            var channels = stack.mallocInt(1);
            ByteBuffer pixels = STBImage.stbi_load_from_memory(data, w, h, channels, 4);
            if (pixels == null) return;
            if (texture == null) {
                texture = new NativeImageBackedTexture(() -> "lumen_bg", new NativeImage(W, H, false));
                MinecraftClient.getInstance().getTextureManager().registerTexture(ID, texture);
                texture.setFilter(true, false); // сглаживание при растягивании
            }
            NativeImage image = texture.getImage();
            for (int y = 0; y < H; y++)
                for (int x = 0; x < W; x++) {
                    int i = (y * W + x) * 4;
                    image.setColorArgb(x, y, 0xFF000000 | (pixels.get(i) & 255) << 16
                            | (pixels.get(i + 1) & 255) << 8 | (pixels.get(i + 2) & 255));
                }
            STBImage.stbi_image_free(pixels);
            texture.upload();
        } finally {
            MemoryUtil.memFree(data);
        }
    }
}
