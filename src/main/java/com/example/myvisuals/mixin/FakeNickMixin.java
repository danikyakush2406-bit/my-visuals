package com.example.myvisuals.mixin;
import com.example.myvisuals.AuraConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(TextRenderer.class)
public class FakeNickMixin {
    @ModifyVariable(method = "drawInternal(Ljava/lang/String;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/render/VertexConsumerProvider;Lnet/minecraft/client/font/TextRenderer$TextLayerType;IIZ)I", at = @At("HEAD"), argsOnly = true)
    private String replaceNick(String text) {
        if (!AuraConfig.fakeNickEnabled || text == null || MinecraftClient.getInstance().getSession() == null) return text;
        String real = MinecraftClient.getInstance().getSession().getUsername();
        return text.contains(real) ? text.replace(real, AuraConfig.fakeNick) : text;
    }
}
