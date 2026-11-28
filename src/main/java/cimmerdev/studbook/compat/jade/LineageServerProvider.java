package cimmerdev.studbook.compat.jade;

import cimmerdev.studbook.data.EntityTypeInfoListener;
import cimmerdev.studbook.data.LineageManager;
import cimmerdev.studbook.data.LineageRecord;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.AgeableMob;
import mcp.mobius.waila.api.IServerDataProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public enum LineageServerProvider implements IServerDataProvider<Entity> {
    INSTANCE;

    @Override
    public void appendServerData(CompoundTag compoundTag, ServerPlayer serverPlayer, Level level, Entity entity, boolean b) {
        if (entity instanceof AgeableMob mob) {
            LineageManager manager = LineageManager.get((ServerLevel)entity.getLevel());
            LineageRecord targetEntityRecord = manager.getRecord(mob.getUUID());
            if (targetEntityRecord != null) {
                if (manager.isEntityTracked(targetEntityRecord.data.getParentA()))
                {
                    if ((EntityTypeInfoListener.getGenderTagInfo(manager.getRecord(targetEntityRecord.data.getParentA()).data.getEntityType()) == null)) {
                        compoundTag.putString("ParentA", manager.getRecord(targetEntityRecord.data.getParentA()).data.getName());
                    } else {
                        compoundTag.putString("Dam", manager.getRecord(targetEntityRecord.data.getParentA()).data.getName());
                    }
                }
                if (manager.isEntityTracked(targetEntityRecord.data.getParentB()))
                {
                    if ((EntityTypeInfoListener.getGenderTagInfo(manager.getRecord(targetEntityRecord.data.getParentB()).data.getEntityType()) == null)) {
                        compoundTag.putString("ParentB", manager.getRecord(targetEntityRecord.data.getParentB()).data.getName());
                    } else {
                        compoundTag.putString("Sire", manager.getRecord(targetEntityRecord.data.getParentB()).data.getName());
                    }
                }
            }
        }
    }
}
