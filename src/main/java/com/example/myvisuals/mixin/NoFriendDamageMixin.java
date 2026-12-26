package com.example.myvisuals.mixin;
import com.example.myvisuals.AuraConfig;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(ClientPlayerInteractionManager.class)
public class NoFriendDamageMixin {
    @Inject(method = "attackEntity", at = @At("HEAD"), cancellable = true)
    private void onAttack(PlayerEntity p, Entity t, CallbackInfo ci) {
        if (AuraConfig.noFriendDamage && t instanceof PlayerEntity tp && AuraConfig.isFriend(tp.getName().getString())) ci.cancel();
    }
}
