package com.runicforge.component;

import com.mojang.serialization.Codec;
import com.runicforge.RunicForgeMod;
import net.minecraft.component.ComponentType;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public class ModComponents {
    public static final ComponentType<String> RUNE_TYPE = Registry.register(
            Registries.DATA_COMPONENT_TYPE,
            RunicForgeMod.id("rune_type"),
            ComponentType.<String>builder()
                    .codec(Codec.STRING)
                    .packetCodec(PacketCodecs.STRING)
                    .build()
    );

    public static void register() {
        // Trigger static initialization
    }
}
