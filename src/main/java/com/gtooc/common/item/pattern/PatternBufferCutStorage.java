package com.gtooc.common.item.pattern;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

final class PatternBufferCutStorage extends SavedData {
    static final String PAYLOAD_ID = "payloadId";
    private static final String DATA_NAME = "gtooc_pattern_buffer_cuts";
    private final CompoundTag payloads;

    private PatternBufferCutStorage(CompoundTag payloads) {
        this.payloads = payloads;
    }

    static PatternBufferCutStorage get(ServerLevel level) {
        // 主世界保存完整剪切内容，使工具在同一存档的各维度中使用同一份记录。
        return level.getServer().overworld().getDataStorage().computeIfAbsent(
                tag -> new PatternBufferCutStorage(tag.getCompound("payloads")),
                () -> new PatternBufferCutStorage(new CompoundTag()), DATA_NAME);
    }

    UUID store(CompoundTag payload) {
        UUID id = UUID.randomUUID();
        payloads.put(id.toString(), payload);
        setDirty();
        return id;
    }

    CompoundTag find(UUID id) {
        return payloads.get(id.toString()) instanceof CompoundTag payload ? payload : null;
    }

    void remove(UUID id) {
        payloads.remove(id.toString());
        setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.put("payloads", payloads);
        return tag;
    }
}
