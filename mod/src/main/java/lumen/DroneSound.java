package lumen;

import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.Vec3d;

class DroneSound extends MovingSoundInstance {
    DroneSound(SoundEvent sound, Vec3d p) {
        super(sound, SoundCategory.PLAYERS, SoundInstance.createRandom());
        volume = 4f * (float) Config.scale("volume");
        move(p);
    }
    void move(Vec3d p) { x = p.x; y = p.y; z = p.z; }
    void stop() { setDone(); }
    @Override public void tick() {}
}
