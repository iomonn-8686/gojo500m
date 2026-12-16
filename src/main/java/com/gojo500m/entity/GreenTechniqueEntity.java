package com.gojo500m.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class GreenTechniqueEntity extends TechniqueOrbEntity {
    public GreenTechniqueEntity(EntityType<? extends GreenTechniqueEntity> type, Level level) {
        super(type, level);
    }

    public GreenTechniqueEntity(Level level, LivingEntity owner) {
        super(ModEntities.GREEN_TECHNIQUE.get(), level, owner);
    }

    @Override
    public Technique getTechnique() {
        return Technique.GREEN;
    }
}
