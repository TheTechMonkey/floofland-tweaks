package com.techmonkey.smartstacks.selftest;

import com.techmonkey.smartstacks.SmartStacks;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Mth;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;
import org.apache.commons.lang3.math.Fraction;

/** Dev-only checks, run once when the dev server starts. Not part of the released mod. */
public final class SmartStacksSelfTest implements ModInitializer {
    private final List<String> failures = new ArrayList<>();

    @Override
    public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            try {
                runChecks(server);
            } catch (Throwable unexpected) {
                failures.add("unexpected exception: " + unexpected);
                SmartStacks.LOGGER.error("SELFTEST exception", unexpected);
            }
            SmartStacks.LOGGER.info(failures.isEmpty() ? "SELFTEST PASS" : "SELFTEST FAIL " + failures);
            server.halt(false);
        });
    }

    private void check(String name, BooleanSupplier condition) {
        boolean passed = condition.getAsBoolean();
        SmartStacks.LOGGER.info("SELFTEST {} {}", passed ? "ok  " : "FAIL", name);
        if (!passed) {
            failures.add(name);
        }
    }

    private void runChecks(MinecraftServer server) {
        int big = SmartStacks.BIG_STACK_SIZE;
        check("cobblestone stacks big", () -> new ItemStack(Items.COBBLESTONE).getMaxStackSize() == big);
        check("ender pearl (16) stacks big", () -> new ItemStack(Items.ENDER_PEARL).getMaxStackSize() == big);
        check("empty bucket (16) stacks big", () -> new ItemStack(Items.BUCKET).getMaxStackSize() == big);
        check("diamond sword stays 1", () -> new ItemStack(Items.DIAMOND_SWORD).getMaxStackSize() == 1);
        check("potion stays 1", () -> new ItemStack(Items.POTION).getMaxStackSize() == 1);
        check("water bucket stays 1", () -> new ItemStack(Items.WATER_BUCKET).getMaxStackSize() == 1);
        check("totem stays 1", () -> new ItemStack(Items.TOTEM_OF_UNDYING).getMaxStackSize() == 1);
        check("cake stays 1", () -> new ItemStack(Items.CAKE).getMaxStackSize() == 1);

        SimpleContainer chest = new SimpleContainer(27);
        chest.addItem(new ItemStack(Items.COBBLESTONE, 5000));
        chest.addItem(new ItemStack(Items.COBBLESTONE, 5000));
        chest.addItem(new ItemStack(Items.ENDER_PEARL, 100));
        check("10000 cobblestone merge into one slot", () -> chest.getItem(0).getCount() == 10000 && chest.getItem(1).is(Items.ENDER_PEARL));
        check("100 ender pearls in one slot", () -> chest.getItem(1).getCount() == 100 && chest.getItem(2).isEmpty());

        RegistryOps<Tag> nbtOps = server.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        ItemStack millionCobble = new ItemStack(Items.COBBLESTONE, 1_000_000);
        ItemStack savedAndLoaded = ItemStack.CODEC.parse(nbtOps, ItemStack.CODEC.encodeStart(nbtOps, millionCobble).getOrThrow()).getOrThrow();
        check("1,000,000 stack survives save/load", () -> savedAndLoaded.getCount() == 1_000_000 && savedAndLoaded.is(Items.COBBLESTONE));

        ItemContainerContents shulkerContents = ItemContainerContents.fromItems(List.of(millionCobble.copy()));
        ItemContainerContents shulkerLoaded = ItemContainerContents.CODEC.parse(nbtOps, ItemContainerContents.CODEC.encodeStart(nbtOps, shulkerContents).getOrThrow()).getOrThrow();
        check("big stack inside a shulker box survives save/load", () -> shulkerLoaded.nonEmptyItemCopyStream().findFirst().map(ItemStack::getCount).orElse(0) == 1_000_000);

        RegistryFriendlyByteBuf packetBuffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), server.registryAccess());
        ItemStack.OPTIONAL_STREAM_CODEC.encode(packetBuffer, millionCobble);
        ItemStack sentOverNetwork = ItemStack.OPTIONAL_STREAM_CODEC.decode(packetBuffer);
        check("big stack survives the network codec", () -> sentOverNetwork.getCount() == 1_000_000);

        BundleContents fullBundle = new BundleContents(List.of(new ItemStackTemplate(Items.COBBLESTONE, 64)));
        check("64 cobblestone fill a bundle (vanilla weight)", () -> fullBundle.weight().getOrThrow().equals(Fraction.ONE));
        BundleContents pearlBundle = new BundleContents(List.of(new ItemStackTemplate(Items.ENDER_PEARL, 16)));
        check("16 ender pearls fill a bundle (vanilla weight)", () -> pearlBundle.weight().getOrThrow().equals(Fraction.ONE));

        SimpleContainer comparatorChest = new SimpleContainer(27);
        comparatorChest.setItem(0, new ItemStack(Items.COBBLESTONE, 64));
        int vanillaOneStackSignal = Mth.lerpDiscrete(1.0f / 27.0f, 0, 15);
        check("comparator: one 64 stack reads like vanilla", () -> AbstractContainerMenu.getRedstoneSignalFromContainer(comparatorChest) == vanillaOneStackSignal);
        comparatorChest.setItem(0, new ItemStack(Items.COBBLESTONE, 1_000_000));
        check("comparator: a huge stack counts as one full slot", () -> AbstractContainerMenu.getRedstoneSignalFromContainer(comparatorChest) == vanillaOneStackSignal);
        for (int slot = 0; slot < 27; slot++) {
            comparatorChest.setItem(slot, new ItemStack(Items.COBBLESTONE, 64));
        }
        check("comparator: a full chest reads 15", () -> AbstractContainerMenu.getRedstoneSignalFromContainer(comparatorChest) == 15);

        check("/give 64 redstone works", () -> giveCount(server, Items.REDSTONE, 64) == 64);
        check("/give 1000 cobblestone works", () -> giveCount(server, Items.COBBLESTONE, 1000) == 1000);
        check("/give 1 diamond sword still works", () -> giveCount(server, Items.DIAMOND_SWORD, 1) == 1);
    }

    /** Runs /give's own code for a fake player and returns how many of the item ended up in its inventory. */
    private int giveCount(MinecraftServer server, net.minecraft.world.item.Item item, int count) {
        try {
            var player = net.fabricmc.fabric.api.entity.FakePlayer.get(server.overworld());
            player.getInventory().clearContent();
            var giveItem = net.minecraft.server.commands.GiveCommand.class.getDeclaredMethod("giveItem",
                    net.minecraft.commands.CommandSourceStack.class, net.minecraft.commands.arguments.item.ItemInput.class, java.util.Collection.class, int.class);
            giveItem.setAccessible(true);
            giveItem.invoke(null, server.createCommandSourceStack(),
                    new net.minecraft.commands.arguments.item.ItemInput(item.builtInRegistryHolder(), net.minecraft.core.component.DataComponentPatch.EMPTY),
                    List.of(player), count);
            int total = 0;
            for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
                ItemStack stack = player.getInventory().getItem(slot);
                if (stack.is(item)) total += stack.getCount();
            }
            return total;
        } catch (Throwable failure) {
            Throwable cause = failure instanceof java.lang.reflect.InvocationTargetException ite ? ite.getCause() : failure;
            SmartStacks.LOGGER.info("SELFTEST give failed: {}", cause.toString());
            return -1;
        }
    }
}
