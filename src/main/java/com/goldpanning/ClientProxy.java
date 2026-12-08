package com.goldpanning;

import net.minecraft.client.Minecraft;

public class ClientProxy extends CommonProxy {
    @Override
    public void openPanningGui(int x, int y, int z) {
        Minecraft.getMinecraft().displayGuiScreen(new GuiPanning(x, y, z));
    }
}
