package com.abrinsky.castworks.item;

import com.abrinsky.castworks.foundry.MetalType;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Pouring ladle used to scoop molten metal out of a Brick Crucible and pour it into a stamped Sand Flask.
 */
public class CastingLadleItem extends Item {
    public static final int CAPACITY_MB = 360; // 4 ingots (enough for any Wave 1 pattern in one scoop)

    public CastingLadleItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static LadleContents getContents(ItemStack stack) {
        LadleContents contents = stack.get(ModDataComponents.LADLE_CONTENTS.get());
        return contents != null ? contents : LadleContents.EMPTY;
    }

    public static void setContents(ItemStack stack, LadleContents contents) {
        if (contents == null || contents.isEmpty()) {
            stack.remove(ModDataComponents.LADLE_CONTENTS.get());
        } else {
            stack.set(ModDataComponents.LADLE_CONTENTS.get(), contents);
        }
    }

    public static boolean isFilled(ItemStack stack) {
        return !getContents(stack).isEmpty();
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return isFilled(stack);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        int amount = getContents(stack).amountMb();
        return Math.round(13.0f * Math.min(CAPACITY_MB, amount) / CAPACITY_MB);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return getContents(stack).metal()
                .map(MetalType::moltenColorRgb)
                .orElse(0xFF7B29);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        LadleContents contents = getContents(stack);
        if (contents.isEmpty()) {
            tooltip.add(Component.literal("Empty (0 / " + CAPACITY_MB + " mB)").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.literal("Right-click a Brick Crucible to scoop molten metal.").withStyle(ChatFormatting.DARK_GRAY));
        } else {
            MetalType metal = contents.metal().orElseThrow();
            tooltip.add(Component.literal("Molten " + metal.displayName() + ": " + MetalType.formatAmount(contents.amountMb()))
                    .withStyle(ChatFormatting.GOLD));
            tooltip.add(Component.literal("Right-click a stamped Sand Flask to pour.").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.literal("Sneak + Right-click Crucible to return metal.").withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
