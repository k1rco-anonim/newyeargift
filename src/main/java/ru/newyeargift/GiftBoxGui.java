package ru.newyeargift;

import eu.pb4.sgui.api.elements.GuiElementBuilder;
import eu.pb4.sgui.api.gui.SimpleGui;
import net.minecraft.item.Items;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/**
 * Новогоднее окно 9x3. Три слота подарка (11, 13, 15) привязаны к инвентарю
 * блока, всё остальное — праздничное оформление.
 */
public class GiftBoxGui extends SimpleGui {
	private static final int[] GIFT_SLOTS = {11, 13, 15};

	private final GiftBoxBlockEntity box;

	public GiftBoxGui(ServerPlayerEntity player, GiftBoxBlockEntity box) {
		super(ScreenHandlerType.GENERIC_9X3, player, false);
		this.box = box;

		setTitle(Text.literal("❄ Новогодний подарок ❄").formatted(Formatting.RED, Formatting.BOLD));

		// Фон: чередуем красные и зелёные стёкла
		for (int i = 0; i < 27; i++) {
			var pane = (i % 2 == 0) ? Items.RED_STAINED_GLASS_PANE : Items.LIME_STAINED_GLASS_PANE;
			setSlot(i, new GuiElementBuilder(pane).setName(Text.literal(" ")));
		}

		// Украшения
		setSlot(4, new GuiElementBuilder(Items.SPRUCE_SAPLING)
				.setName(Text.literal("С Новым годом!").formatted(Formatting.GREEN, Formatting.BOLD)));
		setSlot(10, new GuiElementBuilder(Items.SNOWBALL).setName(Text.literal(" ")));
		setSlot(12, new GuiElementBuilder(Items.SNOWBALL).setName(Text.literal(" ")));
		setSlot(14, new GuiElementBuilder(Items.SNOWBALL).setName(Text.literal(" ")));
		setSlot(16, new GuiElementBuilder(Items.SNOWBALL).setName(Text.literal(" ")));
		setSlot(22, new GuiElementBuilder(Items.GOLDEN_APPLE)
				.setName(Text.literal("Положи подарок в слот").formatted(Formatting.GOLD)));

		// Три слота подарка — реальные слоты инвентаря блока
		for (int i = 0; i < GIFT_SLOTS.length; i++) {
			setSlotRedirect(GIFT_SLOTS[i], new Slot(box.getInventory(), i, 0, 0));
		}

		box.addGui(this);
	}

	@Override
	public void onClose() {
		box.removeGui(this);
	}
}
