package com.gtooc.common.item.pattern;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;

/** 仅供客户端菜单使用，服务端数据包无法指定文件路径。 */
public final class PatternGeneratorPresets {
    private PatternGeneratorPresets() {}
    public static Path directory() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("config/gtooc/pattern-generator-presets");
    }
    public static PatternGeneratorPresetFiles.Listing list() throws IOException {
        return PatternGeneratorPresetFiles.list(directory());
    }
    public static void save(PatternGeneratorPresetFiles.Preset preset) throws IOException {
        PatternGeneratorPresetFiles.save(directory(), preset);
    }
    public static void openDirectory() throws IOException {
        Files.createDirectories(directory());
        Util.getPlatform().openFile(directory().toFile());
    }
}
