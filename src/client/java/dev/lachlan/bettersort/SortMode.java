package dev.lachlan.bettersort;

import net.minecraft.text.Text;

public enum SortMode {
	ITEM_ID("better_sort.mode.item_id"),
	ITEM_COUNT("better_sort.mode.item_count"),
	DISPLAY_NAME("better_sort.mode.display_name"),
	RARITY("better_sort.mode.rarity"),
	NAMESPACE("better_sort.mode.namespace");

	private final String translationKey;

	SortMode(String translationKey) {
		this.translationKey = translationKey;
	}

	public Text label() {
		return Text.translatable(this.translationKey);
	}
}
