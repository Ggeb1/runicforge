package com.runicforge;

import com.runicforge.component.ModComponents;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class RunicForgeClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> {
            String rune = stack.get(ModComponents.RUNE_TYPE);
            if (rune == null || rune.isEmpty()) return;

            switch (rune) {
                case "flame" -> {
                    lines.add(Text.translatable("tooltip.runicforge.rune.flame").formatted(Formatting.GOLD));
                    lines.add(Text.translatable("tooltip.runicforge.rune.flame.desc").formatted(Formatting.GRAY));
                }
                case "storm" -> {
                    lines.add(Text.translatable("tooltip.runicforge.rune.storm").formatted(Formatting.AQUA));
                    lines.add(Text.translatable("tooltip.runicforge.rune.storm.desc").formatted(Formatting.GRAY));
                }
                case "void" -> {
                    lines.add(Text.translatable("tooltip.runicforge.rune.void").formatted(Formatting.DARK_PURPLE));
                    lines.add(Text.translatable("tooltip.runicforge.rune.void.desc").formatted(Formatting.GRAY));
                }
                case "blood" -> {
                    lines.add(Text.translatable("tooltip.runicforge.rune.blood").formatted(Formatting.RED));
                    lines.add(Text.translatable("tooltip.runicforge.rune.blood.desc").formatted(Formatting.GRAY));
                }
                case "frost" -> {
                    lines.add(Text.translatable("tooltip.runicforge.rune.frost").formatted(Formatting.BLUE));
                    lines.add(Text.translatable("tooltip.runicforge.rune.frost.desc").formatted(Formatting.GRAY));
                }
            }
        });
    }
}
