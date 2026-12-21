package com.techmonkey.flooflandtweaks.tosstofeed;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.pathfinder.Path;

/**
 * Lets adult animals that are ready to breed notice their breeding food lying on the ground,
 * walk to it, eat one item and go into love mode. Runs on the server only.
 */
public final class FoodSeeker {
    /** How far (blocks, sideways) an animal looks for dropped food. Floofland Tweaks' synced settings can change it. */
    private static volatile double searchRange = 10.0;
    private static final double SEARCH_HEIGHT = 4.0;
    /** Each animal looks for food once a second, spread across ticks by entity id. */
    private static final int SEARCH_INTERVAL = 20;
    /** Give up on a food item after 10 seconds and ignore it for 15. */
    private static final int GIVE_UP_TICKS = 200;
    private static final int IGNORE_TICKS = 300;
    private static final double EAT_DISTANCE_SQR = 1.6 * 1.6;
    private static final double WALK_SPEED = 1.1;

    private record Target(ItemEntity item, int giveUpAt) {
    }

    private static final Map<Animal, Target> TARGETS = new WeakHashMap<>();
    private static final Map<Animal, Map<ItemEntity, Integer>> IGNORED = new WeakHashMap<>();

    private FoodSeeker() {
    }

    public static double searchRange() {
        return searchRange;
    }

    public static void setSearchRange(double range) {
        searchRange = Math.max(1.0, Math.min(32.0, range));
    }

    public static void tick(Animal animal, ServerLevel level) {
        if (!isHungryForLove(animal)) {
            if (TARGETS.remove(animal) != null) {
                animal.getNavigation().stop();
            }
            return;
        }
        Target target = TARGETS.get(animal);
        if (target != null) {
            followTarget(animal, level, target);
            return;
        }
        if ((animal.tickCount + animal.getId()) % SEARCH_INTERVAL == 0) {
            findFood(animal, level);
        }
    }

    private static boolean isHungryForLove(Animal animal) {
        return animal.isAlive()
                && !animal.isBaby()
                && animal.getAge() == 0
                && animal.canFallInLove()
                && !animal.isInLove()
                && !animal.isPassenger()
                && !animal.isVehicle();
    }

    private static boolean isEdible(Animal animal, ItemEntity item) {
        ItemStack stack = item.getItem();
        return item.isAlive() && !stack.isEmpty() && animal.isFood(stack);
    }

    private static void findFood(Animal animal, ServerLevel level) {
        Map<ItemEntity, Integer> ignored = IGNORED.get(animal);
        if (ignored != null) {
            ignored.values().removeIf(until -> until < animal.tickCount);
        }
        List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class,
                animal.getBoundingBox().inflate(searchRange, SEARCH_HEIGHT, searchRange),
                item -> isEdible(animal, item) && (ignored == null || !ignored.containsKey(item)));
        if (items.isEmpty()) {
            return;
        }
        items.sort(Comparator.comparingDouble(animal::distanceToSqr));
        for (ItemEntity item : items) {
            if (animal.distanceToSqr(item) <= EAT_DISTANCE_SQR) {
                eat(animal, level, item);
                return;
            }
            Path path = animal.getNavigation().createPath(item, 0);
            if (path != null && path.canReach()) {
                animal.getNavigation().moveTo(path, WALK_SPEED);
                TARGETS.put(animal, new Target(item, animal.tickCount + GIVE_UP_TICKS));
                return;
            }
            // Blocked off: look elsewhere and leave this one alone for a while.
            ignore(animal, item);
        }
    }

    private static void followTarget(Animal animal, ServerLevel level, Target target) {
        ItemEntity item = target.item();
        if (!isEdible(animal, item)) {
            TARGETS.remove(animal);
            animal.getNavigation().stop();
            return;
        }
        if (animal.tickCount > target.giveUpAt()) {
            TARGETS.remove(animal);
            animal.getNavigation().stop();
            ignore(animal, item);
            return;
        }
        animal.getLookControl().setLookAt(item, 30.0F, 30.0F);
        if (animal.distanceToSqr(item) <= EAT_DISTANCE_SQR) {
            TARGETS.remove(animal);
            animal.getNavigation().stop();
            eat(animal, level, item);
            return;
        }
        if (animal.getNavigation().isDone() && (animal.tickCount + animal.getId()) % 10 == 0) {
            if (!animal.getNavigation().moveTo(item, WALK_SPEED)) {
                TARGETS.remove(animal);
                ignore(animal, item);
            }
        }
    }

    private static void eat(Animal animal, ServerLevel level, ItemEntity item) {
        ItemStack stack = item.getItem().copy();
        ItemStack eaten = stack.copyWithCount(1);
        stack.shrink(1);
        if (stack.isEmpty()) {
            item.discard();
        } else {
            item.setItem(stack);
        }
        level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, eaten.getItem()), item.getX(), item.getY() + 0.2, item.getZ(), 6, 0.1, 0.1, 0.1, 0.05);
        level.playSound(null, animal.getX(), animal.getY(), animal.getZ(), SoundEvents.GENERIC_EAT, animal.getSoundSource(), 0.6F, 1.0F);
        animal.setInLove(null);
    }

    private static void ignore(Animal animal, ItemEntity item) {
        IGNORED.computeIfAbsent(animal, key -> new WeakHashMap<>()).put(item, animal.tickCount + IGNORE_TICKS);
    }
}
