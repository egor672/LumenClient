package lumen.mixin;

import net.minecraft.client.option.SimpleOption;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

// яркость выше обычного предела, без эффекта ночного зрения
@Mixin(SimpleOption.class)
public interface OptionAccessor {
    @Accessor("value")
    void lumen$setValue(Object value);
}
