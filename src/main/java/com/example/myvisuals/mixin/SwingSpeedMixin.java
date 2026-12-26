package com.example.myvisuals.mixin;
import com.example.myvisuals.AuraConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(LivingEntity.class)
public class SwingSpeedMixin {
    @Inject(method = "getHandSwingDuration", at = @At("RETURN"), cancellable = true)
    private void onSwingSpeed(CallbackInfoReturnable<Integer> cir) {
        if ((Object)this == MinecraftClient.getInstance().player) cir.setReturnValue(AuraConfig.getModifiedSwingDuration(cir.getReturnValue()));
    }
}
