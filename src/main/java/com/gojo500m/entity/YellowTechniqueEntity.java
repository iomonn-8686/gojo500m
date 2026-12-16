package com.gojo500m.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class YellowTechniqueEntity extends TechniqueOrbEntity {
    public YellowTechniqueEntity(EntityType<? extends YellowTechniqueEntity> type, Level level) {
        super(type, level);
    }

    public YellowTechniqueEntity(Level level, LivingEntity owner) {
        super(ModEntities.YELLOW_TECHNIQUE.get(), level, owner);
    }

    @Override
    public Technique getTechnique() {
        return Technique.YELLOW;
    }
}
