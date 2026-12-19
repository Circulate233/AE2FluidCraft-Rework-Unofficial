package com.glodblock.github.network;

import appeng.container.AEBaseContainer;
import com.glodblock.github.inventory.GuiType;
import com.glodblock.github.inventory.InventoryHandler;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

import javax.annotation.Nullable;

public class CPacketSwitchGuis implements IMessage {

    private GuiType guiType;

    public CPacketSwitchGuis(final GuiType guiType) {
        this.guiType = guiType;
    }

    public CPacketSwitchGuis() {
        // NO-OP
    }

    @Override
    public void fromBytes(final ByteBuf byteBuf) {
        guiType = GuiType.getByOrdinal(byteBuf.readByte());
    }

    @Override
    public void toBytes(final ByteBuf byteBuf) {
        byteBuf.writeByte(guiType != null ? guiType.ordinal() : 0);
    }

    public static class Handler implements IMessageHandler<CPacketSwitchGuis, IMessage> {
        @Nullable
        @Override
        public IMessage onMessage(final CPacketSwitchGuis message, final MessageContext ctx) {
            if (message.guiType == null) {
                return null;
            }
            final EntityPlayerMP player = ctx.getServerHandler().player;
            final Container cont = player.openContainer;
            if (cont instanceof final AEBaseContainer container) {
                player.getServerWorld().addScheduledTask(() -> InventoryHandler.reopenGui(player, container, message.guiType));
            }
            return null;
        }

    }
}