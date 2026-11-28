package cimmerdev.studbook.compat.jade;

import mcp.mobius.waila.api.IEntityComponentProvider;
import mcp.mobius.waila.api.ITooltip;
import mcp.mobius.waila.api.config.IPluginConfig;
import mcp.mobius.waila.api.EntityAccessor;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.entity.AgeableMob;

public enum LineageClientProvider implements IEntityComponentProvider {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
            var serverData = accessor.getServerData();
            // Read data
            if (serverData.contains("ParentA")) {
                String str = serverData.getString("ParentA");
                tooltip.add(new TranslatableComponent("studbook.compat.jade.tooltip.parenta", str));
            }

            if (serverData.contains("ParentB")) {
                String str = serverData.getString("ParentB");
                tooltip.add(new TranslatableComponent("studbook.compat.jade.tooltip.parentb", str));
            }

            if (serverData.contains("Sire")) {
                String str = serverData.getString("Sire");
                tooltip.add(new TranslatableComponent("studbook.compat.jade.tooltip.sire", str));
            }

            if (serverData.contains("Dam")) {
                String str = serverData.getString("Dam");
                tooltip.add(new TranslatableComponent("studbook.compat.jade.tooltip.dam", str));
            }
    }
}
