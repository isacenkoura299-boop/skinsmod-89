package dev.dazex.skinsmod.client;

import net.minecraft.client.MinecraftClient;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SkinLibraryManager {
    private static Path activePackDir;

    public static Path getLibraryRoot() {
        Path runDir = MinecraftClient.getInstance().runDirectory.toPath();
        return runDir.resolve("skins_library");
    }

    public static List<String> listCategories() {
        Path root = getLibraryRoot();
        if (!Files.isDirectory(root)) return Collections.emptyList();
        try (Stream<Path> s = Files.list(root)) {
            return s.filter(Files::isDirectory)
                    .map(p -> p.getFileName().toString())
                    .sorted()
                    .collect(Collectors.toList());
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public static Path getActivePackDir() {
        return activePackDir;
    }

    public static void setActivePackDir(Path dir) {
        activePackDir = dir;
    }
}
