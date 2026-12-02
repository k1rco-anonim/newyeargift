package ru.newyeargift;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.component.ComponentMap;
import net.minecraft.component.ComponentsAccess;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class GiftBoxBlockEntity extends BlockEntity {
	public static final int SIZE = 3;

	private final SimpleInventory inventory = new SimpleInventory(SIZE);
	private final Set<GiftBoxGui> openGuis = new HashSet<>();

	public GiftBoxBlockEntity(BlockPos pos, BlockState state) {
		super(NewYearGift.GIFT_BOX_BE, pos, state);
		inventory.addListener(sender -> this.markDirty());
	}

	public SimpleInventory getInventory() {
		return inventory;
	}

	public void addGui(GiftBoxGui gui) {
		openGuis.add(gui);
	}

	public void removeGui(GiftBoxGui gui) {
		openGuis.remove(gui);
	}

	public void closeAllGuis() {
		for (GiftBoxGui gui : new ArrayList<>(openGuis)) {
			gui.close();
		}
		openGuis.clear();
	}

	// ---- сохранение в мир ----

	@Override
	protected void writeData(WriteView view) {
		super.writeData(view);
		List<ItemStack> list = new ArrayList<>();
		for (int i = 0; i < SIZE; i++) {
			list.add(inventory.getStack(i));
		}
		view.put("Gifts", ItemStack.OPTIONAL_CODEC.listOf(), list);
	}

	@Override
	protected void readData(ReadView view) {
		super.readData(view);
		view.read("Gifts", ItemStack.OPTIONAL_CODEC.listOf()).ifPresent(list -> {
			for (int i = 0; i < SIZE; i++) {
				inventory.setStack(i, i < list.size() ? list.get(i) : ItemStack.EMPTY);
			}
		});
	}

	// ---- сохранение содержимого в предмет (подарок остаётся при поломке) ----

	@Override
	protected void addComponents(ComponentMap.Builder builder) {
		super.addComponents(builder);
		List<ItemStack> list = new ArrayList<>();
		for (int i = 0; i < SIZE; i++) {
			list.add(inventory.getStack(i).copy());
		}
		builder.add(DataComponentTypes.CONTAINER, ContainerComponent.fromStacks(list));
	}

	@Override
	protected void readComponents(ComponentsAccess components) {
		super.readComponents(components);
		DefaultedList<ItemStack> tmp = DefaultedList.ofSize(SIZE, ItemStack.EMPTY);
		components.getOrDefault(DataComponentTypes.CONTAINER, ContainerComponent.DEFAULT).copyTo(tmp);
		for (int i = 0; i < SIZE; i++) {
			inventory.setStack(i, tmp.get(i));
		}
	}
}
