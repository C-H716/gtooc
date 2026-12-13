package com.gtooc.compat.ftbquests;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class FTBQuestsChapterMigration {
    private static final Set<String> QUEST_FIELDS = Set.of(
            "id", "title", "description", "icon", "tasks", "dependencies", "x", "y");
    private static final String OBSOLETE_SETUP_TITLE = "【自适配仓】配置自适配仓";
    private static final String TERMINAL_TITLE = "【自适配仓】自适配仓终端";
    private static final String OBSOLETE_ELEVATOR_TITLE = "【太空电梯】运行太空电梯模块";
    private static final String ELEVATOR_TITLE = "太空电梯";
    private static final String ENERGY_TITLE = "能源";
    private static final Map<String, String> OBSOLETE_TESLA_QUESTS = Map.of(
            "【能源与自动化】特斯拉基座机械方块（LV）", "gtooc:tesla_base_casing",
            "【能源与自动化】特斯拉线圈机械方块（LV）", "gtooc:tesla_toroid_casing",
            "【能源与自动化】特斯拉次级绕组（MV）", "gtooc:tesla_secondary_windings",
            "【能源与自动化】特斯拉初级绕组（IV）", "gtooc:tesla_primary_windings_iv");
    private static final Set<String> PREVIOUS_MANAGED_IMAGES = Set.of(
            imageKey("gtocore:item/circuit/suprachronal_uxv", 0.35, 14.4),
            imageKey("gtocore:item/circuit/suprachronal_zpm", 3.35, 14.4),
            imageKey("gtocore:item/circuit/suprachronal_max", 6.35, 3.4),
            imageKey("gtocore:item/circuit/suprachronal_uv", 6.35, 5.4),
            imageKey("gtocore:item/circuit/suprachronal_uiv", 0.35, 23.4),
            imageKey("gtocore:item/circuit/suprachronal_max", 3.35, 23.4),
            imageKey("gtocore:item/circuit/suprachronal_lv", -2.65, 25.4),
            imageKey("gtocore:item/circuit/suprachronal_lv", 0.35, 25.4),
            imageKey("gtocore:item/circuit/suprachronal_mv", 3.35, 25.4),
            imageKey("gtocore:item/circuit/suprachronal_iv", 6.35, 25.4));

    private FTBQuestsChapterMigration() {}

    static void validate(String text) throws IOException {
        try {
            Class<?> snbt = Class.forName("dev.ftb.mods.ftblibrary.snbt.SNBT");
            CompoundTag chapter = (CompoundTag) snbt.getMethod("readLines", List.class)
                    .invoke(null, text.lines().toList());
            validateIds(chapter);
        } catch (ReflectiveOperationException | RuntimeException exception) {
            Throwable cause = exception instanceof InvocationTargetException invocation ? invocation.getCause() : exception;
            throw new IOException("Cannot parse the bundled FTB Quests chapter", cause);
        }
    }

    static String migrate(String previousText, String bundledText) throws IOException {
        try {
            Class<?> snbt = Class.forName("dev.ftb.mods.ftblibrary.snbt.SNBT");
            Method read = snbt.getMethod("readLines", List.class);
            Method write = snbt.getMethod("writeLines", CompoundTag.class);
            CompoundTag previous = (CompoundTag) read.invoke(null, previousText.lines().toList());
            CompoundTag bundled = (CompoundTag) read.invoke(null, bundledText.lines().toList());
            if (previous == null || bundled == null) throw new IOException("A chapter could not be parsed");
            merge(previous, bundled);
            @SuppressWarnings("unchecked")
            List<String> lines = (List<String>) write.invoke(null, bundled);
            return String.join("\n", lines) + "\n";
        } catch (ReflectiveOperationException | RuntimeException exception) {
            Throwable cause = exception instanceof InvocationTargetException invocation ? invocation.getCause() : exception;
            throw new IOException("Cannot migrate the existing FTB Quests chapter", cause);
        }
    }

    private static void merge(CompoundTag previous, CompoundTag bundled) throws IOException {
        ListTag previousQuests = previous.getList("quests", Tag.TAG_COMPOUND);
        ListTag newQuests = bundled.getList("quests", Tag.TAG_COMPOUND);
        if (previousQuests.isEmpty() || newQuests.isEmpty()) {
            throw new IOException("The existing or bundled quest list is empty");
        }

        Map<String, CompoundTag> oldTitles = new HashMap<>();
        Map<String, CompoundTag> oldTasks = new HashMap<>();
        Map<String, CompoundTag> oldQuestsById = new HashMap<>();
        Map<String, CompoundTag> oldTasksById = new HashMap<>();
        Map<CompoundTag, CompoundTag> taskOwners = new IdentityHashMap<>();
        Set<String> ambiguousTitles = new HashSet<>();
        Set<String> ambiguousTasks = new HashSet<>();
        Set<String> ambiguousQuestIds = new HashSet<>();
        Set<String> ambiguousTaskIds = new HashSet<>();
        Set<String> newQuestIds = new HashSet<>();
        Set<String> newTaskIds = new HashSet<>();
        Set<String> newTitles = new HashSet<>();
        for (int i = 0; i < newQuests.size(); i++) {
            CompoundTag quest = newQuests.getCompound(i);
            newQuestIds.add(quest.getString("id"));
            newTitles.add(quest.getString("title"));
            ListTag tasks = quest.getList("tasks", Tag.TAG_COMPOUND);
            for (int j = 0; j < tasks.size(); j++) newTaskIds.add(tasks.getCompound(j).getString("id"));
        }
        for (int i = 0; i < previousQuests.size(); i++) {
            CompoundTag quest = previousQuests.getCompound(i);
            addUnique(oldTitles, ambiguousTitles, quest.getString("title"), quest);
            addUnique(oldQuestsById, ambiguousQuestIds, quest.getString("id"), quest);
            ListTag tasks = quest.getList("tasks", Tag.TAG_COMPOUND);
            for (int j = 0; j < tasks.size(); j++) {
                CompoundTag task = tasks.getCompound(j);
                addUnique(oldTasksById, ambiguousTaskIds, task.getString("id"), task);
                taskOwners.put(task, quest);
                String key = taskKey(task);
                if (!key.isEmpty()) {
                    addUnique(oldTasks, ambiguousTasks, key, task);
                }
            }
        }

        Map<String, String> remapped = new HashMap<>();
        Map<String, String> removedQuestTargets = new HashMap<>();
        Set<CompoundTag> claimedQuests = Collections.newSetFromMap(new IdentityHashMap<>());
        Set<CompoundTag> claimedTasks = Collections.newSetFromMap(new IdentityHashMap<>());
        Map<CompoundTag, CompoundTag> matchedQuests = new IdentityHashMap<>();
        CompoundTag terminal = null;
        CompoundTag elevator = null;
        CompoundTag energy = null;
        preserveId(previous, bundled, remapped);
        for (int i = 0; i < newQuests.size(); i++) {
            CompoundTag quest = newQuests.getCompound(i);
            String title = quest.getString("title");
            if (TERMINAL_TITLE.equals(title)) terminal = quest;
            if (ELEVATOR_TITLE.equals(title)) elevator = quest;
            if (ENERGY_TITLE.equals(title)) energy = quest;
            String questId = quest.getString("id");
            if (ambiguousQuestIds.contains(questId)) throw new IOException("Ambiguous quest ID: " + questId);
            CompoundTag oldQuest = oldQuestsById.get(questId);
            if (oldQuest == null) {
                if (ambiguousTitles.contains(title)) throw new IOException("Ambiguous quest title: " + title);
                oldQuest = oldTitles.get(title);
                if (oldQuest != null && newQuestIds.contains(oldQuest.getString("id"))) oldQuest = null;
            }
            ListTag tasks = quest.getList("tasks", Tag.TAG_COMPOUND);
            for (int j = 0; j < tasks.size(); j++) {
                CompoundTag task = tasks.getCompound(j);
                String key = taskKey(task);
                String taskId = task.getString("id");
                if (ambiguousTaskIds.contains(taskId)) throw new IOException("Ambiguous task ID: " + taskId);
                CompoundTag oldTask = oldTasksById.get(taskId);
                if (oldTask == null) {
                    if (ambiguousTasks.contains(key)) throw new IOException("Ambiguous task: " + key);
                    oldTask = oldTasks.get(key);
                    if (oldTask != null && newTaskIds.contains(oldTask.getString("id"))) oldTask = null;
                    if (oldTask != null && oldQuest == null
                            && newTitles.contains(taskOwners.get(oldTask).getString("title"))) oldTask = null;
                }
                if (oldTask != null) {
                    if (oldQuest != null && taskOwners.get(oldTask) != oldQuest) {
                        throw new IOException("Task belongs to a different quest: " + key);
                    }
                    if (!claimedTasks.add(oldTask)) throw new IOException("Task matched more than once: " + key);
                    preserveId(oldTask, task, remapped);
                    for (String field : oldTask.getAllKeys()) {
                        if (!task.contains(field)) task.put(field, oldTask.get(field).copy());
                    }
                    if (oldQuest == null) oldQuest = taskOwners.get(oldTask);
                }
            }
            if (oldQuest != null && (questId.equals(oldQuest.getString("id"))
                    || !newQuestIds.contains(oldQuest.getString("id"))) && claimedQuests.add(oldQuest)) {
                preserveId(oldQuest, quest, remapped);
                matchedQuests.put(oldQuest, quest);
                for (String key : oldQuest.getAllKeys()) {
                    if (!QUEST_FIELDS.contains(key) && !quest.contains(key)) {
                        quest.put(key, oldQuest.get(key).copy());
                    }
                }
            }
        }

        for (Map.Entry<String, String> entry : OBSOLETE_TESLA_QUESTS.entrySet()) {
            String title = entry.getKey();
            if (ambiguousTitles.contains(title)) continue;
            CompoundTag oldQuest = oldTitles.get(title);
            if (oldQuest == null) continue;
            ListTag tasks = oldQuest.getList("tasks", Tag.TAG_COMPOUND);
            if (energy == null || tasks.size() != 1 || !"item".equals(tasks.getCompound(0).getString("type"))
                    || !entry.getValue().equals(tasks.getCompound(0).getString("item"))
                    || !oldQuest.getList("rewards", Tag.TAG_COMPOUND).isEmpty()) continue;
            String target = energy.getString("id");
            remapped.put(oldQuest.getString("id"), target);
            removedQuestTargets.put(oldQuest.getString("id"), target);
            claimedQuests.add(oldQuest);
        }

        CompoundTag obsolete = oldTitles.get(OBSOLETE_SETUP_TITLE);
        if (ambiguousTitles.contains(OBSOLETE_SETUP_TITLE)) {
            throw new IOException("Ambiguous obsolete adaptive hatch setup quest");
        }
        if (obsolete != null) {
            ListTag tasks = obsolete.getList("tasks", Tag.TAG_COMPOUND);
            if (terminal == null || tasks.size() != 1 || !"checkmark".equals(tasks.getCompound(0).getString("type"))
                    || !"配置自适配仓".equals(tasks.getCompound(0).getString("title"))
                    || !obsolete.getList("rewards", Tag.TAG_COMPOUND).isEmpty()) {
                throw new IOException("Cannot safely remove the customized adaptive hatch setup quest");
            }
            remapped.put(obsolete.getString("id"), terminal.getString("id"));
            removedQuestTargets.put(obsolete.getString("id"), terminal.getString("id"));
            claimedQuests.add(obsolete);
        }
        CompoundTag obsoleteElevator = oldTitles.get(OBSOLETE_ELEVATOR_TITLE);
        if (ambiguousTitles.contains(OBSOLETE_ELEVATOR_TITLE)) {
            throw new IOException("Ambiguous obsolete space elevator operation quest");
        }
        if (obsoleteElevator != null) {
            ListTag tasks = obsoleteElevator.getList("tasks", Tag.TAG_COMPOUND);
            if (elevator == null || tasks.size() != 1 || !"checkmark".equals(tasks.getCompound(0).getString("type"))
                    || !"运行太空电梯模块".equals(tasks.getCompound(0).getString("title"))
                    || !obsoleteElevator.getList("rewards", Tag.TAG_COMPOUND).isEmpty()) {
                throw new IOException("Cannot safely remove the customized space elevator operation quest");
            }
            remapped.put(obsoleteElevator.getString("id"), elevator.getString("id"));
            removedQuestTargets.put(obsoleteElevator.getString("id"), elevator.getString("id"));
            claimedQuests.add(obsoleteElevator);
        }

        for (int i = 0; i < newQuests.size(); i++) {
            CompoundTag quest = newQuests.getCompound(i);
            ListTag dependencies = quest.getList("dependencies", Tag.TAG_STRING);
            for (int j = 0; j < dependencies.size(); j++) {
                String oldId = dependencies.getString(j);
                dependencies.set(j, StringTag.valueOf(remapped.getOrDefault(oldId, oldId)));
            }
        }
        for (int i = 0; i < previousQuests.size(); i++) {
            CompoundTag oldQuest = previousQuests.getCompound(i);
            CompoundTag newQuest = matchedQuests.get(oldQuest);
            if (newQuest == null) {
                if (!claimedQuests.contains(oldQuest)) newQuests.add(oldQuest.copy());
                continue;
            }
            ListTag oldQuestTasks = oldQuest.getList("tasks", Tag.TAG_COMPOUND);
            ListTag newQuestTasks = newQuest.getList("tasks", Tag.TAG_COMPOUND);
            for (int j = 0; j < oldQuestTasks.size(); j++) {
                CompoundTag task = oldQuestTasks.getCompound(j);
                if (!claimedTasks.contains(task)) newQuestTasks.add(task.copy());
            }
        }
        for (String key : previous.getAllKeys()) {
            if (!bundled.contains(key)) bundled.put(key, previous.get(key).copy());
        }
        for (String key : List.of("group", "order_index")) {
            if (previous.contains(key)) bundled.put(key, previous.get(key).copy());
        }
        if (previous.contains("quest_links")) bundled.put("quest_links", previous.get("quest_links").copy());
        ListTag links = bundled.getList("quest_links", Tag.TAG_COMPOUND);
        for (int i = 0; i < links.size(); i++) {
            CompoundTag link = links.getCompound(i);
            String target = link.getString("linked_quest");
            if (remapped.containsKey(target)) link.putString("linked_quest", remapped.get(target));
        }
        if (!removedQuestTargets.isEmpty()) {
            for (int i = 0; i < newQuests.size(); i++) {
                ListTag dependencies = newQuests.getCompound(i).getList("dependencies", Tag.TAG_STRING);
                for (int j = 0; j < dependencies.size(); j++) {
                    String target = removedQuestTargets.get(dependencies.getString(j));
                    if (target != null) dependencies.set(j, StringTag.valueOf(target));
                }
            }
        }
        ListTag previousImages = previous.getList("images", Tag.TAG_COMPOUND);
        ListTag images = bundled.getList("images", Tag.TAG_COMPOUND);
        for (int i = 0; i < previousImages.size(); i++) {
            CompoundTag image = previousImages.getCompound(i);
            if (!isPreviousManagedImage(image, images)) images.add(image.copy());
        }
        validateIds(bundled);
    }

    private static boolean isPreviousManagedImage(CompoundTag image, ListTag bundledImages) {
        if (!Set.of("image", "x", "y", "height", "width", "rotation").containsAll(image.getAllKeys())
                || image.getDouble("height") != 0.8 || image.getDouble("width") != 0.8
                || image.getDouble("rotation") != 0.0) return false;
        String texture = image.getString("image");
        double x = image.getDouble("x");
        double y = image.getDouble("y");
        if (texture.startsWith("gtocore:item/circuit/suprachronal_")
                && hasBundledTexture(texture, bundledImages)) return true;
        if (PREVIOUS_MANAGED_IMAGES.contains(imageKey(texture, x, y))) return true;
        for (int i = 0; i < bundledImages.size(); i++) {
            CompoundTag current = bundledImages.getCompound(i);
            if (texture.equals(current.getString("image"))
                    && x == current.getDouble("x") && y == current.getDouble("y")) return true;
        }
        if (texture.equals("gtocore:item/circuit/suprachronal_iv") && x == 1.35) {
            return y == 3.4 || y == 5.4;
        }
        if (texture.equals("gtocore:item/circuit/suprachronal_uv") && x == 4.35) {
            return y == 3.4 || y == 5.4 || y == 7.4;
        }
        return texture.equals("gtocore:item/circuit/suprachronal_max") && x == 7.35 && y == 3.4;
    }

    private static String imageKey(String texture, double x, double y) {
        return texture + '@' + x + '@' + y;
    }

    private static boolean hasBundledTexture(String texture, ListTag bundledImages) {
        for (int i = 0; i < bundledImages.size(); i++) {
            if (texture.equals(bundledImages.getCompound(i).getString("image"))) return true;
        }
        return false;
    }

    private static void addUnique(Map<String, CompoundTag> values, Set<String> ambiguous,
                                  String key, CompoundTag value) {
        if (key.isEmpty()) return;
        if (values.putIfAbsent(key, value) != null) ambiguous.add(key);
    }

    private static String taskKey(CompoundTag task) {
        String type = task.getString("type");
        Tag item = task.get("item");
        if (item != null) return type + ":" + item;
        String title = task.getString("title");
        return title.isEmpty() ? "" : type + ":" + title;
    }

    private static void preserveId(CompoundTag previous, CompoundTag replacement,
                                   Map<String, String> remapped) {
        String oldId = previous.getString("id");
        if (!isValidId(oldId)) return;
        String newId = replacement.getString("id");
        replacement.putString("id", oldId);
        remapped.put(newId, oldId);
    }

    private static boolean isValidId(String id) {
        try {
            return !id.isEmpty() && Long.parseLong(id, 16) > 1;
        } catch (NumberFormatException exception) {
            return false;
        }
    }

    private static void validateIds(CompoundTag chapter) throws IOException {
        if (chapter == null) throw new IOException("The chapter could not be parsed");
        Set<Long> ids = new HashSet<>();
        List<CompoundTag> objects = new ArrayList<>();
        objects.add(chapter);
        ListTag links = chapter.getList("quest_links", Tag.TAG_COMPOUND);
        for (int i = 0; i < links.size(); i++) objects.add(links.getCompound(i));
        ListTag quests = chapter.getList("quests", Tag.TAG_COMPOUND);
        if (quests.isEmpty()) throw new IOException("The chapter has no quests");
        for (int i = 0; i < quests.size(); i++) {
            CompoundTag quest = quests.getCompound(i);
            objects.add(quest);
            for (String field : List.of("tasks", "rewards")) {
                ListTag children = quest.getList(field, Tag.TAG_COMPOUND);
                for (int j = 0; j < children.size(); j++) objects.add(children.getCompound(j));
            }
        }
        for (CompoundTag object : objects) {
            String id = object.getString("id");
            if (!isValidId(id) || !ids.add(Long.parseLong(id, 16))) {
                throw new IOException("Invalid or duplicate chapter object ID: " + id);
            }
        }
    }
}
