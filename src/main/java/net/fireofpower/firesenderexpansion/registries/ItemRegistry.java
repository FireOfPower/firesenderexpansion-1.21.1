package net.fireofpower.firesenderexpansion.registries;

import io.redspace.ironsspellbooks.item.ExtendedSwordItem;
import io.redspace.ironsspellbooks.item.armor.ExtendedArmorItem;
import io.redspace.ironsspellbooks.registries.SpellRegistry;
import io.redspace.skillcasting.registry.SkillcastingAttributes;
import io.redspace.ironsspellbooks.registries.AttributeRegistry;
import io.redspace.ironsspellbooks.item.SpellBook;
import io.redspace.ironsspellbooks.item.curios.CurioBaseItem;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import io.redspace.skillcasting.skill.SkillData;
import net.acetheeldritchking.aces_spell_utils.utils.ASRarities;
import net.fireofpower.firesenderexpansion.FiresEnderExpansion;
import net.fireofpower.firesenderexpansion.items.InfusedObsidianFragments;
import net.fireofpower.firesenderexpansion.items.curios.*;
import net.fireofpower.firesenderexpansion.items.weapons.WeaponTiers;
import net.fireofpower.firesenderexpansion.items.weapons.void_staff_holder.VoidStaffHolder;
import net.fireofpower.firesenderexpansion.items.armor.end_lord.EndLordArmorItem;
import net.fireofpower.firesenderexpansion.items.StabilizedCoreOfEnder;
import net.fireofpower.firesenderexpansion.items.weapons.void_staff.VoidStaffItem;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Collection;
import java.util.function.Function;
import java.util.function.Supplier;

public class ItemRegistry {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FiresEnderExpansion.MODID);
    public static void register(IEventBus eventBus)
    {
        ITEMS.register(eventBus);
    }

    private static <T extends Item> DeferredHolder<Item, T> registerItem(String name, Function<Item.Properties, T> itemFactory) {
        return ITEMS.register(name, () -> itemFactory.apply(new Item.Properties()));
    }

    //Items
    public static final DeferredHolder<Item, Item> VOID_STAFF = registerItem("void_staff",
            (properties) -> new VoidStaffItem( ExtendedSwordItem.imbued(
                    properties.stacksTo(1).fireResistant().rarity(Rarity.EPIC).attributes(ExtendedSwordItem.createAttributes(WeaponTiers.VOID_STAFF)),
                    new SkillData(SpellRegistries.INFINITE_VOID.get(), 1))));
    public static final DeferredHolder<Item,Item> INFUSED_OBSIDIAN_FRAGMENTS = registerItem("infused_obsidian_fragments",
            (properties) -> new InfusedObsidianFragments(
                    properties.stacksTo(64).fireResistant().rarity(Rarity.COMMON)));
    public static final DeferredHolder<Item,Item> STABILIZED_CORE_OF_ENDER = registerItem("stabilized_core_of_ender",
            (properties) -> new StabilizedCoreOfEnder(
                    properties.stacksTo(64).rarity(Rarity.RARE)));
    public static final Supplier<DeferredSpawnEggItem> PORPHYROMANCER_SPAWN_EGG = registerItem("porphyromancer_spawn_egg", (properties) -> new DeferredSpawnEggItem(EntityRegistry.PORPHYROMANCER, 0x0f0517, 0x3f195e, new Item.Properties()));
    public static final DeferredHolder<Item, Item> VOID_STAFF_HOLDER = registerItem("void_staff_holder",
            (properties) -> new VoidStaffHolder(
                    properties.stacksTo(1).fireResistant().rarity(Rarity.COMMON).attributes(ExtendedSwordItem.createAttributes(WeaponTiers.VOID_STAFF))));
    public static final DeferredHolder<Item, Item> INFUSED_ANCHOR_ITEM = registerItem("infused_anchor", (properties) -> new BlockItem(BlockRegistry.INFUSED_ANCHOR.get(), new Item.Properties().rarity(ASRarities.COSMIC_RARITY_PROXY.getValue())));

    //Armor
    public static final DeferredHolder<Item, Item> END_LORD_HELMET = registerItem("end_lord_helmet", (properties) -> new EndLordArmorItem(ArmorItem.Type.HELMET,
            properties.stacksTo(1)
                    .durability(ArmorItem.Type.HELMET.getDurability(50))
                    .fireResistant()
                    .rarity(Rarity.EPIC)));
    public static final DeferredHolder<Item, Item> END_LORD_CHESTPLATE = registerItem("end_lord_chestplate", (properties) -> new EndLordArmorItem(ArmorItem.Type.CHESTPLATE, ExtendedArmorItem.imbuable(
            properties.stacksTo(1)
                    .durability(ArmorItem.Type.CHESTPLATE.getDurability(50))
                    .fireResistant()
                    .rarity(Rarity.EPIC))));
    public static final DeferredHolder<Item, Item> END_LORD_LEGGINGS = registerItem("end_lord_leggings", (properties) -> new EndLordArmorItem(ArmorItem.Type.LEGGINGS,
            properties.stacksTo(1)
                    .durability(ArmorItem.Type.LEGGINGS.getDurability(50))
                    .fireResistant()
                    .rarity(Rarity.EPIC)));
    public static final DeferredHolder<Item, Item> END_LORD_BOOTS = registerItem("end_lord_boots", (properties) -> new EndLordArmorItem(ArmorItem.Type.BOOTS,
            properties.stacksTo(1)
                    .durability(ArmorItem.Type.BOOTS.getDurability(50))
                    .fireResistant()
                    .rarity(Rarity.EPIC)));

    //Curios
    public static final Supplier<CurioBaseItem> CORE_OF_ENDER = registerItem("core_of_ender", (properties) -> new CoreOfEnderCurio(
            properties.stacksTo(1).rarity(Rarity.RARE)));
    public static final Supplier<CurioBaseItem> ANCHORING_RING = registerItem("anchoring_ring", (properties) -> new AnchoringRingCurio(
            properties.stacksTo(1).rarity(Rarity.RARE).fireResistant()));
    public static final Supplier<CurioBaseItem> ENDER_TREASURY_KEY = registerItem("ender_treasury_key", (properties) -> new EnderTreasuryKeyCurio(
            properties.rarity(Rarity.EPIC).stacksTo(1).fireResistant()));
    public static final Supplier<CurioBaseItem> CRYSTAL_HEART = registerItem("crystal_heart", (properties) -> new CrystalHeartCurio(
            properties.stacksTo(1).rarity(Rarity.EPIC)));
    public static final Supplier<CurioBaseItem> ANCIENT_CHAIN = registerItem("ancient_chain", (properties) -> new AncientChainCurio(
            properties.stacksTo(1).rarity(Rarity.EPIC).fireResistant()));

    public static final DeferredHolder<Item, Item> ENDCHIRIDION = registerItem("endchiridion",
            (properties) -> new SpellBook(10, properties.stacksTo(1).rarity(Rarity.UNCOMMON).fireResistant())
                    .withSpellbookAttributes(new AttributeContainer(SkillcastingAttributes.CAST_TIME_REDUCTION, .2f, AttributeModifier.Operation.ADD_MULTIPLIED_BASE), new AttributeContainer(AttributeRegistry.MAX_MANA, 200, AttributeModifier.Operation.ADD_VALUE)));


    public static Collection<DeferredHolder<Item, ? extends Item>> getItems()
    {
        return ITEMS.getEntries();
    }
}
