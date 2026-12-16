package com.gojo500m.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class RedTechniqueEntity extends TechniqueOrbEntity {
    public RedTechniqueEntity(EntityType<? extends RedTechniqueEntity> type, Level level) {
        super(type, level);
    }

    public RedTechniqueEntity(Level level, LivingEntity owner) {
        super(ModEntities.RED_TECHNIQUE.get(), level, owner);
    }

    @Override
    public Technique getTechnique() {
        return Technique.RED;
    }
}
