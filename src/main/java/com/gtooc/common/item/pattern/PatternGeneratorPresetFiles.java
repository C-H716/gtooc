package com.gtooc.common.item.pattern;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

/** 可分享的本地 JSON 文件，仅包含配置与配方 ID，排除库存和运行中的任务。 */
public final class PatternGeneratorPresetFiles {
    public static final int MAX_BYTES = 524288, MAX_RECIPES = 16384;
    private static final String FORMAT = "gtooc:pattern_generator";
    private static final Set<String> IMPORT_FORMATS = Set.of(FORMAT, "gtoxht:pattern_generator", "gtl_enhancedcore:pattern_generator");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Pattern RECIPE_ID = Pattern.compile("[a-z0-9_.-]+:(?:[a-z0-9_./-]+/[a-z0-9_.-]+:)?[a-z0-9_./-]+");
    public record Preset(String name, String author, String authorId, String savedAt, String configuration, List<String> recipes) {
        public Preset {
            if (name == null || name.isBlank() || name.length() > 48 || author == null || author.length() > 64
                    || authorId == null || authorId.length() > 64 || savedAt == null || savedAt.length() > 64
                    || configuration == null || configuration.length() > 65536 || recipes == null || recipes.size() > MAX_RECIPES)
                throw new IllegalArgumentException("Invalid pattern preset");
            recipes = List.copyOf(recipes);
            if (recipes.stream().anyMatch(id -> !validRecipeId(id)))
                throw new IllegalArgumentException("Invalid recipe ID in pattern preset");
        }
    }
    public record Listing(List<Preset> presets, int unreadable) {}
    private PatternGeneratorPresetFiles() {}

    static boolean validRecipeId(String id) {
        // GTOLib 的复合 ID 可在类型路径后保留原始配方的命名空间。
        return id != null && id.length() <= 256
                && RECIPE_ID.matcher(id).matches();
    }

    public static Listing list(Path directory) throws IOException {
        Files.createDirectories(directory);
        var presets = new ArrayList<Preset>();
        int unreadable = 0;
        try (var stream = Files.list(directory)) {
            for (Path file : stream.filter(path -> path.getFileName().toString().endsWith(".json"))
                    .sorted().limit(512).toList()) {
                try {
                    if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS) || Files.size(file) > MAX_BYTES)
                        throw new IOException("Invalid preset file size/type");
                    presets.add(decode(Files.readString(file, StandardCharsets.UTF_8)));
                } catch (IOException | RuntimeException invalid) { unreadable++; }
            }
        }
        presets.sort(Comparator.comparing(Preset::name, String.CASE_INSENSITIVE_ORDER).thenComparing(Preset::author));
        return new Listing(List.copyOf(presets), unreadable);
    }

    public static String encode(Preset preset) {
        JsonObject json = GSON.toJsonTree(preset).getAsJsonObject();
        json.addProperty("format", FORMAT);
        json.addProperty("version", 1);
        return GSON.toJson(json) + "\n";
    }

    public static Preset decode(String text) {
        if (text.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES) throw new IllegalArgumentException("Preset too large");
        var json = JsonParser.parseString(text).getAsJsonObject();
        String format = json.has("format") ? json.get("format").getAsString() : "";
        if (!IMPORT_FORMATS.contains(format)
                || !json.has("version") || json.get("version").getAsInt() != 1) {
            throw new IllegalArgumentException("Unsupported preset format");
        }
        return GSON.fromJson(json, Preset.class);
    }

    public static Path save(Path directory, Preset preset) throws IOException {
        Files.createDirectories(directory);
        byte[] bytes = encode(preset).getBytes(StandardCharsets.UTF_8);
        if (bytes.length > MAX_BYTES) throw new IOException("Preset too large");
        // 文件名独立生成，预设显示名及导入文件中的路径分隔符不参与路径解析。
        String filename = "preset-" + UUID.randomUUID();
        Path temporary = directory.resolve(filename + ".tmp");
        Path destination = directory.resolve(filename + ".json");
        Files.write(temporary, bytes);
        try { Files.move(temporary, destination, StandardCopyOption.ATOMIC_MOVE); }
        catch (AtomicMoveNotSupportedException ignored) { Files.move(temporary, destination); }
        return destination;
    }

    public static Preset create(String name, String author, String authorId, String configuration, List<String> recipes) {
        return new Preset(name.strip(), author, authorId, Instant.now().toString(), configuration, recipes);
    }
}
