package com.techmonkey.flooflandtweaks.mobtweaks;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.level.Level;

/**
 * Mob tweaks: monsters burn in sunlight like zombies do, spiders can't climb while wet, and regular skeletons
 * stay out of the Nether.
 * Values come from the Floofland Tweaks settings.
 */
public final class MobTweaks {
    private static volatile boolean sunBurnsMonsters = true;
    private static volatile boolean wetSpidersCantClimb = true;
    private static volatile boolean noNetherSkeletons = true;

    private MobTweaks() {
    }

    public static void apply(boolean sunBurns, boolean wetSpiders, boolean netherSkeletonsOff) {
        sunBurnsMonsters = sunBurns;
        wetSpidersCantClimb = wetSpiders;
        noNetherSkeletons = netherSkeletonsOff;
    }

    /**
     * True for monsters that should burn in daylight on top of the vanilla ones (zombies, skeletons, phantoms).
     * Illagers, ravagers and other raiders are left alone, except witches. The game's own sunburn rules still
     * apply: daytime, open sky, not in water or rain, and a helmet protects (and wears down).
     */
    public static boolean burnsInDaylight(Mob mob) {
        if (!sunBurnsMonsters || mob.fireImmune() || mob.getType().getCategory() != MobCategory.MONSTER) {
            return false;
        }
        return !(mob instanceof Raider) || mob instanceof Witch;
    }

    public static boolean wetSpidersCantClimb() {
        return wetSpidersCantClimb;
    }

    /** Only the plain skeleton: wither skeletons are a different mob and keep spawning. */
    public static boolean keptOutOfNether(EntityType<?> type, Level level) {
        return noNetherSkeletons && type == EntityTypes.SKELETON && level.dimension() == Level.NETHER;
    }
}
