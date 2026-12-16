package com.gojo500m.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class OrangeTechniqueEntity extends TechniqueOrbEntity {
    public OrangeTechniqueEntity(EntityType<? extends OrangeTechniqueEntity> type, Level level) {
        super(type, level);
    }

    public OrangeTechniqueEntity(Level level, LivingEntity owner) {
        super(ModEntities.ORANGE_TECHNIQUE.get(), level, owner);
    }

    @Override
    public Technique getTechnique() {
        return Technique.ORANGE;
    }
}
