package com.gtooc.compat.ftbquests;

import com.gtooc.GtoocMod;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;

public final class FTBQuestsChapterInstaller {
    private static final String CHAPTER_FILE_NAME = "gtooc_expansions.snbt";
    private static final String[] SPLIT_CHAPTER_FILE_NAMES = {
            "gtooc_patterns.snbt",
            "gtooc_adaptive_hatches.snbt",
            "gtooc_space_elevator.snbt"
    };

    private FTBQuestsChapterInstaller() {}

    public static void installBundledChapter() {
        if (!ModList.get().isLoaded("ftbquests")) return;

        Path chapterDirectory = FMLPaths.CONFIGDIR.get()
                .resolve("ftbquests")
                .resolve("quests")
                .resolve("chapters");
        for (String chapterFileName : SPLIT_CHAPTER_FILE_NAMES) {
            if (Files.exists(chapterDirectory.resolve(chapterFileName))) {
                GtoocMod.LOGGER.warn("Cannot automatically merge an existing split GTOOC chapter: {}", chapterFileName);
                return;
            }
        }
        if (!installMergedChapter(chapterDirectory)) return;
    }

    private static boolean installMergedChapter(Path chapterDirectory) {
        Path chapterFile = chapterDirectory.resolve(CHAPTER_FILE_NAME);
        String resourcePath = "/ftbquests/chapters/" + CHAPTER_FILE_NAME;
        try (InputStream source = FTBQuestsChapterInstaller.class.getResourceAsStream(resourcePath)) {
            if (source == null) {
                throw new IOException("Bundled FTB Quests chapter is missing: " + resourcePath);
            }

            String bundledChapter = new String(source.readAllBytes(), StandardCharsets.UTF_8);
            FTBQuestsChapterMigration.validate(bundledChapter);
            if (Files.exists(chapterFile)
                    && Files.readString(chapterFile, StandardCharsets.UTF_8)
                    .contains("按制造电压分列展示环境控制、武德之眼、矩阵超净间、稀土精炼、矿物浮选、宇宙模拟、超净水与生物数据模拟。")) return true;

            if (Files.exists(chapterFile)) {
                bundledChapter = FTBQuestsChapterMigration.migrate(
                        Files.readString(chapterFile, StandardCharsets.UTF_8), bundledChapter);
            }
            Files.createDirectories(chapterDirectory);
            Path archiveDirectory = FMLPaths.CONFIGDIR.get().resolve("ftbquests").resolve("legacy_chapters");
            Files.createDirectories(archiveDirectory);
            Path prepared = Files.createTempFile(archiveDirectory, "gtooc-chapter-", ".snbt");
            Files.writeString(prepared, bundledChapter, StandardCharsets.UTF_8);
            Path archived = archiveChapter(chapterFile);
            try {
                Files.move(prepared, chapterFile);
            } catch (IOException exception) {
                if (archived != null && !Files.exists(chapterFile)) {
                    try {
                        Files.move(archived, chapterFile);
                    } catch (IOException restoreException) {
                        exception.addSuppressed(restoreException);
                    }
                }
                throw exception;
            }
            GtoocMod.LOGGER.info("Installed the GTOOC FTB Quests chapter at {}", chapterFile);
            return true;
        } catch (IOException exception) {
            GtoocMod.LOGGER.error("Failed to install the GTOOC FTB Quests chapter", exception);
            return false;
        }
    }

    private static Path archiveChapter(Path chapterFile) throws IOException {
        if (!Files.exists(chapterFile)) return null;

        Path archiveDirectory = FMLPaths.CONFIGDIR.get()
                .resolve("ftbquests")
                .resolve("legacy_chapters");
        String fileName = chapterFile.getFileName().toString();
        Path archiveFile = archiveDirectory.resolve(fileName);
        int suffix = 1;
        while (Files.exists(archiveFile)) {
            String baseName = fileName.substring(0, fileName.length() - ".snbt".length());
            archiveFile = archiveDirectory.resolve(baseName + "-legacy-" + suffix++ + ".snbt");
        }

        Files.createDirectories(archiveDirectory);
        Files.move(chapterFile, archiveFile);
        GtoocMod.LOGGER.info("Archived the previous GTOOC FTB Quests chapter at {}", archiveFile);
        return archiveFile;
    }
}
