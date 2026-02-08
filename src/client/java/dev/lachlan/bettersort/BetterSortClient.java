package dev.lachlan.bettersort;

import dev.lachlan.bettersort.mixin.client.HandledScreenAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.text.Text;

public class BetterSortClient implements ClientModInitializer {
	private static final int BUTTON_WIDTH = 64;
	private static final int BUTTON_HEIGHT = 20;
	private static final int BUTTON_GAP = 2;

	@Override
	public void onInitializeClient() {
		ScreenEvents.AFTER_INIT.register(this::onScreenInit);
	}

	private void onScreenInit(net.minecraft.client.MinecraftClient client, Screen screen, int scaledWidth, int scaledHeight) {
		if (!(screen instanceof HandledScreen<?> handledScreen)) {
			return;
		}

		ScreenHandler handler = handledScreen.getScreenHandler();
		if (!ContainerSorter.canSort(handler)) {
			return;
		}

		HandledScreenAccessor accessor = (HandledScreenAccessor) handledScreen;
		int x = accessor.betterSort$getX() + accessor.betterSort$getBackgroundWidth() + 4;
		int y = accessor.betterSort$getY() + 4;

		addSortButton(screen, x, y, SortMode.ITEM_ID, handler);
		addSortButton(screen, x, y + (BUTTON_HEIGHT + BUTTON_GAP), SortMode.ITEM_COUNT, handler);
		addSortButton(screen, x, y + (BUTTON_HEIGHT + BUTTON_GAP) * 2, SortMode.DISPLAY_NAME, handler);
		addSortButton(screen, x, y + (BUTTON_HEIGHT + BUTTON_GAP) * 3, SortMode.RARITY, handler);
		addSortButton(screen, x, y + (BUTTON_HEIGHT + BUTTON_GAP) * 4, SortMode.NAMESPACE, handler);
	}

	private void addSortButton(Screen screen, int x, int y, SortMode mode, ScreenHandler handler) {
		Text text = Text.translatable("better_sort.button", mode.label());
		ButtonWidget widget = ButtonWidget.builder(text, button -> ContainerSorter.sort(handler, mode))
			.position(x, y)
			.size(BUTTON_WIDTH, BUTTON_HEIGHT)
			.build();
		Screens.getButtons(screen).add(widget);
	}
}
