package ru.newyeargift;

import net.fabricmc.api.ModInitializer;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import eu.pb4.polymer.core.api.block.PolymerBlockUtils;
import eu.pb4.polymer.core.api.item.PolymerBlockItem;

public class NewYearGift implements ModInitializer {
	public static final String MOD_ID = "newyeargift";

	public static GiftBoxBlock GIFT_BOX;
	public static Item GIFT_BOX_ITEM;
	public static BlockEntityType<GiftBoxBlockEntity> GIFT_BOX_BE;

	@Override
	public void onInitialize() {
		Identifier id = Identifier.of(MOD_ID, "gift_box");

		RegistryKey<Block> blockKey = RegistryKey.of(RegistryKeys.BLOCK, id);
		GIFT_BOX = Registry.register(Registries.BLOCK, id, new GiftBoxBlock(
				AbstractBlock.Settings.create()
						.registryKey(blockKey)
						.mapColor(MapColor.RED)
						.strength(1.0f)
						.sounds(BlockSoundGroup.WOOL)
						.pistonBehavior(PistonBehavior.NORMAL)));

		RegistryKey<Item> itemKey = RegistryKey.of(RegistryKeys.ITEM, id);
		// Ванильный клиент увидит красную шерсть — модель не требует ресурспака.
		GIFT_BOX_ITEM = Registry.register(Registries.ITEM, id, new PolymerBlockItem(
				GIFT_BOX,
				new Item.Settings()
						.registryKey(itemKey)
						.useBlockPrefixedTranslationKey()
						.component(DataComponentTypes.ITEM_NAME,
								Text.literal("Новогодняя подарочная коробка").formatted(Formatting.RED)),
				Items.RED_WOOL));

		GIFT_BOX_BE = Registry.register(Registries.BLOCK_ENTITY_TYPE, id,
				FabricBlockEntityTypeBuilder.create(GiftBoxBlockEntity::new, GIFT_BOX).build());
		// Тип BE существует только на сервере — не отправляем его клиентам.
		PolymerBlockUtils.registerBlockEntity(GIFT_BOX_BE);

		ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(entries -> entries.add(GIFT_BOX_ITEM));
	}
}
