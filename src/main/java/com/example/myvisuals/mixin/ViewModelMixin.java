package com.example.myvisuals.mixin;
import com.example.myvisuals.AuraConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.*;
import net.minecraft.util.Arm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(HeldItemRenderer.class)
public class ViewModelMixin {
    @Inject(method = "applyEquipOffset", at = @At("TAIL"))
    private void onOffset(MatrixStack matrices, Arm arm, float equipProgress, CallbackInfo ci) {
        float dir = arm == Arm.RIGHT ? 1.0f : -1.0f;
        matrices.translate(AuraConfig.itemX * dir, AuraConfig.itemY, AuraConfig.itemZ);
        ItemStack stack = MinecraftClient.getInstance().player != null ? MinecraftClient.getInstance().player.getMainHandStack() : ItemStack.EMPTY;
        float sc = stack.getItem() instanceof ShieldItem || stack.isOf(Items.TOTEM_OF_UNDYING) ? AuraConfig.shieldScale : AuraConfig.swordScale;
        matrices.scale(sc, sc, sc);
    }
}
