package cimmerdev.studbook.compat.jade;

import mcp.mobius.waila.api.*;
import net.minecraft.world.entity.AgeableMob;

@WailaPlugin
public class JadePlugin implements IWailaPlugin {

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerEntityDataProvider(LineageServerProvider.INSTANCE, AgeableMob.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerComponentProvider(LineageClientProvider.INSTANCE, TooltipPosition.BODY, AgeableMob.class);
    }
}