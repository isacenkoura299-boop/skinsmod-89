package dev.dazex.skinsmod.mixin;

import dev.dazex.skinsmod.client.SkinLibraryManager;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

@Mixin(TextureManager.class)
public class TextureManagerMixin {
    @Inject(method = "registerTexture(Lnet/minecraft/util/Identifier;Lnet/minecraft/client/texture/AbstractTexture;)V", at = @At("HEAD"), cancellable = true)
    private void skinsmod$overrideTexture(Identifier id, Object texture, CallbackInfo ci) {
        Path active = SkinLibraryManager.getActivePackDir();
        if (active == null) return;

        Path candidate = active.resolve("assets")
                .resolve(id.getNamespace())
                .resolve("textures")
                .resolve(id.getPath());

        if (!Files.isRegularFile(candidate)) return;

        try (InputStream in = Files.newInputStream(candidate)) {
            NativeImage img = NativeImage.read(in);
            TextureManager self = (TextureManager) (Object) this;
            self.registerTexture(id, new NativeImageBackedTexture(() -> id.toString(), img));
            ci.cancel();
        } catch (Exception ignored) {
        }
    }
}
