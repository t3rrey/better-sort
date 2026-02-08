package dev.lachlan.bettersort;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.screen.Generic3x3ContainerScreenHandler;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.HopperScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ShulkerBoxScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public final class ContainerSorter {
	private ContainerSorter() {
	}

	public static boolean canSort(ScreenHandler handler) {
		return !getSortableSlotIds(handler).isEmpty();
	}

	public static void sort(ScreenHandler handler, SortMode mode) {
		MinecraftClient client = MinecraftClient.getInstance();
		ClientPlayerEntity player = client.player;
		ClientPlayerInteractionManager interactionManager = client.interactionManager;

		if (player == null || interactionManager == null) {
			return;
		}

		if (!handler.getCursorStack().isEmpty()) {
			return;
		}

		List<Integer> slotIds = getSortableSlotIds(handler);
		if (slotIds.size() < 2) {
			return;
		}

		List<StackToken> working = new ArrayList<>(slotIds.size());
		for (int i = 0; i < slotIds.size(); i++) {
			ItemStack stack = handler.getSlot(slotIds.get(i)).getStack().copy();
			working.add(new StackToken(i, stack));
		}

		List<StackToken> target = new ArrayList<>(working);
		target.sort(sortComparator(mode).thenComparingInt(StackToken::tokenId));

		int hotbarSlot = player.getInventory().getSelectedSlot();
		for (int i = 0; i < working.size(); i++) {
			StackToken desired = target.get(i);
			if (working.get(i).tokenId() == desired.tokenId()) {
				continue;
			}

			int swapIndex = findTokenIndex(working, desired.tokenId(), i + 1);
			if (swapIndex < 0) {
				continue;
			}

			swapSlots(handler, slotIds.get(i), slotIds.get(swapIndex), hotbarSlot, player, interactionManager);
			Collections.swap(working, i, swapIndex);
		}
	}

	private static Comparator<StackToken> sortComparator(SortMode mode) {
		Comparator<StackToken> nonEmptyFirst = Comparator.comparing((StackToken token) -> token.stack().isEmpty());
		Comparator<StackToken> byId = Comparator.comparing(token -> itemId(token.stack()).toString());
		Comparator<StackToken> byName = Comparator.comparing(token -> token.stack().getName().getString(), String.CASE_INSENSITIVE_ORDER);
		Comparator<StackToken> byCount = Comparator.comparingInt((StackToken token) -> token.stack().getCount()).reversed();
		Comparator<StackToken> byRarity = Comparator.comparingInt((StackToken token) -> token.stack().getRarity().ordinal()).reversed();
		Comparator<StackToken> byNamespace = Comparator.comparing(token -> itemId(token.stack()).getNamespace());
		Comparator<StackToken> byPath = Comparator.comparing(token -> itemId(token.stack()).getPath());

		return switch (mode) {
			case ITEM_ID -> nonEmptyFirst.thenComparing(byId).thenComparing(byCount);
			case ITEM_COUNT -> nonEmptyFirst.thenComparing(byCount).thenComparing(byId);
			case DISPLAY_NAME -> nonEmptyFirst.thenComparing(byName).thenComparing(byId);
			case RARITY -> nonEmptyFirst.thenComparing(byRarity).thenComparing(byName).thenComparing(byId);
			case NAMESPACE -> nonEmptyFirst.thenComparing(byNamespace).thenComparing(byPath).thenComparing(byCount);
		};
	}

	private static Identifier itemId(ItemStack stack) {
		return Registries.ITEM.getId(stack.getItem());
	}

	private static int findTokenIndex(List<StackToken> tokens, int tokenId, int start) {
		for (int i = start; i < tokens.size(); i++) {
			if (tokens.get(i).tokenId() == tokenId) {
				return i;
			}
		}

		return -1;
	}

	private static void swapSlots(ScreenHandler handler, int firstSlotId, int secondSlotId, int hotbarSlot,
			ClientPlayerEntity player, ClientPlayerInteractionManager interactionManager) {
		interactionManager.clickSlot(handler.syncId, firstSlotId, hotbarSlot, SlotActionType.SWAP, player);
		interactionManager.clickSlot(handler.syncId, secondSlotId, hotbarSlot, SlotActionType.SWAP, player);
		interactionManager.clickSlot(handler.syncId, firstSlotId, hotbarSlot, SlotActionType.SWAP, player);
	}

	private static List<Integer> getSortableSlotIds(ScreenHandler handler) {
		int slotCount;
		if (handler instanceof GenericContainerScreenHandler generic) {
			slotCount = generic.getRows() * 9;
		} else if (handler instanceof ShulkerBoxScreenHandler) {
			slotCount = 27;
		} else if (handler instanceof Generic3x3ContainerScreenHandler) {
			slotCount = 9;
		} else if (handler instanceof HopperScreenHandler) {
			slotCount = 5;
		} else {
			return List.of();
		}

		List<Integer> slots = new ArrayList<>(slotCount);
		for (int i = 0; i < slotCount; i++) {
			slots.add(i);
		}

		return slots;
	}

	private record StackToken(int tokenId, ItemStack stack) {
	}
}
