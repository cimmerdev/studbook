package cimmerdev.studbook.util;

import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JsonOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class ComponentCodec {
    public static final Codec<Component> CODEC = Codec.PASSTHROUGH.comapFlatMap(
            dynamic -> {
                try {
                    JsonElement json = dynamic.convert(JsonOps.INSTANCE).getValue();
                    MutableComponent component = Component.Serializer.fromJson(json);
                    return component != null
                            ? DataResult.success(component)
                            : DataResult.error("Invalid Component JSON: " + json);
                } catch (Exception e) {
                    return DataResult.error("Failed to parse Component JSON: " + e.getMessage());
                }
            },
            component -> new Dynamic<>(JsonOps.INSTANCE, Component.Serializer.toJsonTree(component))
    );

}
