package com.gojo500m.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class BlueTechniqueEntity extends TechniqueOrbEntity {
    public BlueTechniqueEntity(EntityType<? extends BlueTechniqueEntity> type, Level level) {
        super(type, level);
    }

    public BlueTechniqueEntity(Level level, LivingEntity owner) {
        super(ModEntities.BLUE_TECHNIQUE.get(), level, owner);
    }

    @Override
    public Technique getTechnique() {
        return Technique.BLUE;
    }
}
