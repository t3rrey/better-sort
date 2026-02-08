package dev.lachlan.bettersort.mixin.client;

import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(HandledScreen.class)
public interface HandledScreenAccessor {
	@Accessor("x")
	int betterSort$getX();

	@Accessor("y")
	int betterSort$getY();

	@Accessor("backgroundWidth")
	int betterSort$getBackgroundWidth();
}
