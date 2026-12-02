package ru.newyeargift;

import com.mojang.serialization.MapCodec;
import eu.pb4.polymer.core.api.block.PolymerBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import xyz.nucleoid.packettweaker.PacketContext;

public class GiftBoxBlock extends Block implements BlockEntityProvider, PolymerBlock {
	public static final MapCodec<GiftBoxBlock> CODEC = createCodec(GiftBoxBlock::new);

	public GiftBoxBlock(Settings settings) {
		super(settings);
	}

	@Override
	protected MapCodec<? extends Block> getCodec() {
		return CODEC;
	}

	@Nullable
	@Override
	public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
		return new GiftBoxBlockEntity(pos, state);
	}

	// Ванильные клиенты видят красную шерсть.
	@Override
	public BlockState getPolymerBlockState(BlockState state, PacketContext context) {
		return Blocks.RED_WOOL.getDefaultState();
	}

	@Override
	protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
		if (world.isClient()) {
			return ActionResult.SUCCESS;
		}
		if (player instanceof ServerPlayerEntity serverPlayer
				&& world.getBlockEntity(pos) instanceof GiftBoxBlockEntity box) {
			new GiftBoxGui(serverPlayer, box).open();
		}
		return ActionResult.SUCCESS_SERVER;
	}

	@Override
	public BlockState onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player) {
		if (!world.isClient() && world.getBlockEntity(pos) instanceof GiftBoxBlockEntity box) {
			// Закрываем окна у всех, кто смотрит внутрь; предметы остаются в блоке
			// и выпадают вместе с коробкой (см. loot_table gift_box.json).
			box.closeAllGuis();
		}
		return super.onBreak(world, pos, state, player);
	}
}
