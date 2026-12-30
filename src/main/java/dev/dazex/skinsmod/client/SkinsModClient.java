package dev.dazex.skinsmod.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.nio.file.Path;
import java.util.List;

public class SkinsModClient implements ClientModInitializer {
    private static KeyBinding cycleKey;
    private static int index = -1;

    @Override
    public void onInitializeClient() {
        cycleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.skinsmod.cycle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_K,
                "category.skinsmod"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (cycleKey.wasPressed()) {
                List<String> cats = SkinLibraryManager.listCategories();
                if (cats.isEmpty()) {
                    if (client.player != null) {
                        client.player.sendMessage(Text.literal("[SkinsMod] skins_library пуст"), false);
                    }
                    continue;
                }
                index = (index + 1) % cats.size();
                String chosen = cats.get(index);
                Path chosenPath = SkinLibraryManager.getLibraryRoot().resolve(chosen);
                SkinLibraryManager.setActivePackDir(chosenPath);

                if (client.player != null) {
                    client.player.sendMessage(Text.literal("[SkinsMod] Выбрано: " + chosen), false);
                }
            }
        });
    }
}
