package net.fireofpower.firesenderexpansion.items.curios;

import io.redspace.ironsspellbooks.compat.Curios;
import io.redspace.ironsspellbooks.item.curios.SimpleDescriptiveCurio;
import io.redspace.ironsspellbooks.item.spell_containers.ImbuedContainer;
import io.redspace.ironsspellbooks.registries.ComponentRegistry;
import io.redspace.skillcasting.skill.SkillData;
import net.fireofpower.firesenderexpansion.registries.SpellRegistries;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class EnderTreasuryKeyCurio extends SimpleDescriptiveCurio {

    private static final Component description = Component.translatable("item.firesenderexpansion.ender_treasury_key.desc").withStyle(ChatFormatting.DARK_PURPLE);

    public EnderTreasuryKeyCurio(Properties properties) {
        super(properties.component(ComponentRegistry.IMBUED_SPELL_CONTAINER, ImbuedContainer.create(false, new SkillData(SpellRegistries.GATE_OF_ENDER.get(), 1, true),new SkillData(SpellRegistries.GATE_CHAIN.get(),1,true))),Curios.NECKLACE_SLOT);
    }

    @Override
    public void appendHoverText(ItemStack pStack, TooltipContext context, List<Component> lines, TooltipFlag pIsAdvanced) {
        super.appendHoverText(pStack, context, lines, pIsAdvanced);
    }
}
