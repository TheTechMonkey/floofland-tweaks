package com.techmonkey.flooflandtweaks.grindstone;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.Prediction;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;

/** Server side: moves enchantments from the item in the top grindstone slot onto blank books from the lower slot. */
public final class ExtractionService {
    private static final int SOURCE = 0;
    private static final int BOOKS = 1;

    private ExtractionService() {
    }

    public static void handle(ServerPlayer player, ExtractRequestPayload request) {
        if (!(player.containerMenu instanceof GrindstoneMenu menu) || menu.containerId != request.containerId()) {
            reply(player, ExtractResultPayload.INVALID, 0);
            return;
        }

        ItemStack source = menu.getSlot(SOURCE).getItem();
        if (source.isEmpty() || !hasAnyEnchantments(source)) {
            reply(player, ExtractResultPayload.INVALID, 0);
            return;
        }
        if (!hasBlankBook(menu)) {
            reply(player, ExtractResultPayload.NO_BOOKS, 0);
            return;
        }

        // Enchanted books stack (Smart Stacks): work on one and leave the rest in the slot.
        if (source.getCount() > 1) {
            ItemStack rest = source.copyWithCount(source.getCount() - 1);
            ItemStack single = source.copyWithCount(1);
            menu.getSlot(SOURCE).set(single);
            extract(player, menu, single, request);
            ItemStack worked = menu.getSlot(SOURCE).getItem();
            if (ItemStack.isSameItemSameComponents(worked, rest)) {
                rest.grow(worked.getCount());
                menu.getSlot(SOURCE).set(rest);
            } else {
                ItemStack finished = worked.copy();
                menu.getSlot(SOURCE).set(rest);
                player.getInventory().placeItemBackInInventory(finished, Prediction.SERVER_ONLY);
            }
            menu.broadcastChanges();
            return;
        }
        extract(player, menu, source, request);
    }

    private static void extract(ServerPlayer player, GrindstoneMenu menu, ItemStack source, ExtractRequestPayload request) {
        if (request.mode() == ExtractRequestPayload.MODE_ALL) {
            extractAll(player, menu, source);
            return;
        }
        if (request.mode() != ExtractRequestPayload.MODE_SPLIT && request.mode() != ExtractRequestPayload.MODE_PICK) {
            reply(player, ExtractResultPayload.INVALID, 0);
            return;
        }

        Identifier selectedId = request.mode() == ExtractRequestPayload.MODE_SPLIT ? null : Identifier.tryParse(request.enchantmentId());
        if (request.mode() == ExtractRequestPayload.MODE_PICK && selectedId == null) {
            reply(player, ExtractResultPayload.NOT_FOUND, 0);
            return;
        }

        int extracted = 0;
        int stopStatus = ExtractResultPayload.COMPLETE;
        int maxExtractions = selectedId == null ? countRemovable(source) : 1;
        while (extracted < maxExtractions) {
            Holder<Enchantment> enchantment = selectedId == null ? firstRemovable(source) : findRemovable(source, selectedId);
            if (enchantment == null) {
                stopStatus = extracted == 0 ? ExtractResultPayload.NOT_FOUND : ExtractResultPayload.COMPLETE;
                break;
            }
            if (!hasBlankBook(menu)) {
                stopStatus = ExtractResultPayload.NO_BOOKS;
                break;
            }

            int level = EnchantmentHelper.getEnchantmentsForCrafting(source).getLevel(enchantment);
            ItemStack updatedSource = removeEnchantment(source, enchantment);
            if (EnchantmentHelper.getEnchantmentsForCrafting(updatedSource).getLevel(enchantment) > 0) {
                stopStatus = ExtractResultPayload.INVALID;
                break;
            }
            ItemStack output = makeBook(enchantment, level);
            ItemStack blankBooks = menu.getSlot(BOOKS).getItem();
            blankBooks.shrink(1);
            if (!player.getInventory().add(output)) {
                if (blankBooks.isEmpty()) {
                    menu.getSlot(BOOKS).set(new ItemStack(Items.BOOK));
                } else {
                    blankBooks.grow(1);
                }
                stopStatus = ExtractResultPayload.NO_SPACE;
                break;
            }

            source = updatedSource;
            menu.getSlot(SOURCE).set(source);
            extracted++;

            if (selectedId != null) {
                break;
            }
        }

        player.getInventory().setChanged();
        menu.broadcastChanges();
        if (extracted == 0) {
            if (stopStatus == ExtractResultPayload.COMPLETE) {
                stopStatus = ExtractResultPayload.NONE;
            }
            reply(player, stopStatus, 0);
        } else if (firstRemovable(source) != null && stopStatus == ExtractResultPayload.NO_BOOKS) {
            reply(player, ExtractResultPayload.PARTIAL, extracted);
        } else if (firstRemovable(source) != null && stopStatus == ExtractResultPayload.NO_SPACE) {
            reply(player, ExtractResultPayload.NO_SPACE, extracted);
        } else {
            reply(player, ExtractResultPayload.COMPLETE, extracted);
        }
    }

    private static void extractAll(ServerPlayer player, GrindstoneMenu menu, ItemStack source) {
        ItemEnchantments enchantments = EnchantmentHelper.getEnchantmentsForCrafting(source);
        ItemEnchantments.Mutable extractedBuilder = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        ItemEnchantments.Mutable remainingBuilder = new ItemEnchantments.Mutable(enchantments);
        int extracted = 0;

        for (var entry : enchantments.entrySet()) {
            if (isRemovable(entry.getKey())) {
                extractedBuilder.set(entry.getKey(), entry.getIntValue());
                extracted++;
            }
        }

        if (extracted == 0) {
            reply(player, ExtractResultPayload.NONE, 0);
            return;
        }

        remainingBuilder.removeIf(ExtractionService::isRemovable);
        ItemStack updatedSource = setEnchantments(source, remainingBuilder.toImmutable());
        ItemStack output = makeBook(extractedBuilder.toImmutable());

        ItemStack blankBooks = menu.getSlot(BOOKS).getItem();
        blankBooks.shrink(1);
        if (!player.getInventory().add(output)) {
            if (blankBooks.isEmpty()) {
                menu.getSlot(BOOKS).set(new ItemStack(Items.BOOK));
            } else {
                blankBooks.grow(1);
            }
            reply(player, ExtractResultPayload.NO_SPACE, 0);
            return;
        }

        menu.getSlot(SOURCE).set(updatedSource);
        player.getInventory().setChanged();
        menu.broadcastChanges();
        reply(player, ExtractResultPayload.COMPLETE, extracted);
    }

    private static boolean hasBlankBook(GrindstoneMenu menu) {
        return menu.getSlot(BOOKS).getItem().is(Items.BOOK);
    }

    private static boolean hasAnyEnchantments(ItemStack stack) {
        return !EnchantmentHelper.getEnchantmentsForCrafting(stack).isEmpty();
    }

    private static Holder<Enchantment> firstRemovable(ItemStack stack) {
        for (var entry : EnchantmentHelper.getEnchantmentsForCrafting(stack).entrySet()) {
            if (isRemovable(entry.getKey())) {
                return entry.getKey();
            }
        }
        return null;
    }

    private static int countRemovable(ItemStack stack) {
        int count = 0;
        for (var entry : EnchantmentHelper.getEnchantmentsForCrafting(stack).entrySet()) {
            if (isRemovable(entry.getKey())) {
                count++;
            }
        }
        return count;
    }

    private static Holder<Enchantment> findRemovable(ItemStack stack, Identifier id) {
        for (var entry : EnchantmentHelper.getEnchantmentsForCrafting(stack).entrySet()) {
            if (entry.getKey().is(id) && isRemovable(entry.getKey())) {
                return entry.getKey();
            }
        }
        return null;
    }

    private static boolean isRemovable(Holder<Enchantment> enchantment) {
        return ToolsConfig.allowCurses() || !enchantment.is(EnchantmentTags.CURSE);
    }

    private static ItemStack makeBook(Holder<Enchantment> enchantment, int level) {
        ItemEnchantments.Mutable builder = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        builder.set(enchantment, level);
        return makeBook(builder.toImmutable());
    }

    private static ItemStack makeBook(ItemEnchantments enchantments) {
        ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
        book.set(DataComponents.STORED_ENCHANTMENTS, enchantments);
        return book;
    }

    private static ItemStack removeEnchantment(ItemStack original, Holder<Enchantment> removed) {
        ItemStack remaining = original.copy();
        ItemEnchantments.Mutable builder = new ItemEnchantments.Mutable(EnchantmentHelper.getEnchantmentsForCrafting(remaining));
        builder.removeIf(removed::equals);
        return setEnchantments(remaining, builder.toImmutable());
    }

    private static ItemStack setEnchantments(ItemStack original, ItemEnchantments enchantments) {
        ItemStack remaining = original.copy();
        EnchantmentHelper.setEnchantments(remaining, enchantments);
        if (remaining.is(Items.ENCHANTED_BOOK) && enchantments.isEmpty()) {
            remaining = remaining.transmuteCopy(Items.BOOK, remaining.getCount());
        }
        remaining.remove(DataComponents.REPAIR_COST);
        return remaining;
    }

    private static void reply(ServerPlayer player, int status, int extracted) {
        ServerPlayNetworking.send(player, new ExtractResultPayload(status, extracted));
    }
}
