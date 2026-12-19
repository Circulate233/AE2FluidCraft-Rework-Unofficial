package com.glodblock.github.inventory;

import appeng.api.implementations.guiobjects.IGuiItemObject;
import appeng.container.ContainerOpenContext;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldProviderSurface;
import net.minecraft.world.chunk.IChunkProvider;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class GuiHostPositionTest {

    private static final IGuiItemObject ITEM = () -> null;

    private static BlockPos reopen(final Object host, final int x, final int y, final int z) {
        final ContainerOpenContext context = new ContainerOpenContext(host);
        context.setX(x);
        context.setY(y);
        context.setZ(z);
        return InventoryHandler.getGuiPosition(host, context);
    }

    @Test
    void itemContextsNeverReadTheWorldOnEitherSide() {
        // A null world makes any attempted tile lookup fail immediately.
        final GuiType.AllGuiFactory<Object> factory = new ProbeFactory();
        for (final int[] source : new int[][] {{3, 0, 0}, {40, 0, Integer.MIN_VALUE}, {2, 1, Integer.MIN_VALUE}}) {
            final BlockPos pos = reopen(ITEM, source[0], source[1], source[2]);
            assertEquals(new BlockPos(source[0], source[1], Integer.MIN_VALUE), pos);
            assertEquals(pos, factory.createServerGui(null, null, pos.getX(), pos.getY(), pos.getZ(), EnumFacing.DOWN));
            assertEquals(pos, factory.createClientGui(null, null, pos.getX(), pos.getY(), pos.getZ(), EnumFacing.DOWN));
        }
    }

    @Test
    void missingItemDoesNotFallBackToTileLookup() {
        for (final GuiType type : new GuiType[] {GuiType.WIRELESS_FLUID_PATTERN_TERMINAL, GuiType.ITEM_AMOUNT_SET,
                GuiType.FLUID_CRAFT_AMOUNT, GuiType.FLUID_CRAFT_CONFIRM, GuiType.FLUID_PAT_TERM_CRAFTING_STATUS}) {
            final GuiType.GuiFactory factory = type.getFactory();
            assertNull(factory.createServerGui(null, null, -1, 0, Integer.MIN_VALUE, EnumFacing.DOWN));
            assertNull(factory.createClientGui(null, null, -1, 0, Integer.MIN_VALUE, EnumFacing.DOWN));
        }
        final GuiType.GuiFactory wireless = GuiType.WIRELESS_FLUID_PATTERN_TERMINAL.getFactory();
        assertNull(wireless.createServerGui(null, null, -1, 0, 0, EnumFacing.DOWN));
        assertNull(wireless.createClientGui(null, null, -1, 0, 0, EnumFacing.DOWN));
    }

    @Test
    void worldHostsStillLookUpTheOriginalTileOnBothSides() {
        final ProbeWorld world = new ProbeWorld();
        final ProbeFactory factory = new ProbeFactory();
        for (final BlockPos pos : new BlockPos[] {BlockPos.ORIGIN, new BlockPos(3, 0, 0), new BlockPos(-5, 64, 0), new BlockPos(7, 1, -9)}) {
            assertEquals(pos, reopen(world.tile, pos.getX(), pos.getY(), pos.getZ()));
            world.lastLookup = null;
            assertSame(world.tile, factory.createServerGui(null, world, pos.getX(), pos.getY(), pos.getZ(), EnumFacing.NORTH));
            assertEquals(pos, world.lastLookup);
            world.lastLookup = null;
            assertSame(world.tile, factory.createClientGui(null, world, pos.getX(), pos.getY(), pos.getZ(), EnumFacing.NORTH));
            assertEquals(pos, world.lastLookup);
        }
    }

    private static class ProbeFactory extends GuiType.AllGuiFactory<Object> {
        ProbeFactory() {
            super(Object.class);
        }

        @Override
        protected BlockPos getItemInventory(EntityPlayer player, BlockPos pos) {
            return pos;
        }

        @Override
        protected Object createServerGui(EntityPlayer player, Object inv) {
            return inv;
        }

        @Override
        protected Object createClientGui(EntityPlayer player, Object inv) {
            return inv;
        }
    }

    private static class ProbeWorld extends World {
        final TileEntity tile = new TileEntity() {};
        BlockPos lastLookup;

        ProbeWorld() {
            super(null, null, new WorldProviderSurface(), null, false);
        }

        @Override
        public TileEntity getTileEntity(BlockPos pos) {
            lastLookup = pos;
            return tile;
        }

        @Override
        protected IChunkProvider createChunkProvider() {
            throw new AssertionError();
        }

        @Override
        protected boolean isChunkLoaded(int x, int z, boolean allowEmpty) {
            throw new AssertionError();
        }
    }
}
