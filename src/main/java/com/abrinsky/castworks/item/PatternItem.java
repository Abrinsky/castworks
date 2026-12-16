package com.abrinsky.castworks.item;

import com.abrinsky.castworks.foundry.PatternType;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Reusable wooden/metal foundry pattern stamped into a Green Sand-filled Sand Flask.
 */
public class PatternItem extends Item {
    private final PatternType patternType;

    public PatternItem(PatternType patternType, Properties properties) {
        super(properties.stacksTo(1));
        this.patternType = patternType;
    }

    public PatternType patternType() {
        return patternType;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Reusable Pattern (not consumed)").withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.literal("Pour cost: " + patternType.requiredMb() + " mB").withStyle(ChatFormatting.GRAY));
        if (patternType.savingsPercent() > 0.5) {
            tooltip.add(Component.literal(String.format("Saves %.0f%% metal vs vanilla crafting", patternType.savingsPercent()))
                    .withStyle(ChatFormatting.GREEN));
        }
    }
}
