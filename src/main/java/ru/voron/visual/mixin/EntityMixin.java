package ru.voron.visual.mixin;

import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.voron.visual.Theme;
import ru.voron.visual.VoronVisual;
import ru.voron.visual.modules.EspModule;

@Mixin(Entity.class)
public abstract class EntityMixin {

    @Inject(method = "isGlowing", at = @At("HEAD"), cancellable = true, require = 0)
    private void voron$glow(CallbackInfoReturnable<Boolean> cir) {
        if (VoronVisual.modules == null) return;
        EspModule esp = VoronVisual.modules.get(EspModule.class);
        if (esp != null && esp.shouldGlow((Entity) (Object) this)) cir.setReturnValue(true);
    }

    @Inject(method = "getTeamColorValue", at = @At("HEAD"), cancellable = true, require = 0)
    private void voron$color(CallbackInfoReturnable<Integer> cir) {
        if (VoronVisual.modules == null) return;
        EspModule esp = VoronVisual.modules.get(EspModule.class);
        if (esp != null && esp.shouldGlow((Entity) (Object) this)) cir.setReturnValue(Theme.accent(0) & 0xFFFFFF);
    }
}
