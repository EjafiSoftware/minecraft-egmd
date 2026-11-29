package com.ejafi.egmd.datagen;

import com.ejafi.egmd.Egmd;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.core.Registry;

public final class EgmdRegistryEntries {
    private EgmdRegistryEntries() {}

    public static <T> Stream<T> stream(Registry<T> registry) {
        return registry.entrySet().stream()
                .filter(entry -> Egmd.MOD_ID.equals(entry.getKey().location().getNamespace()))
                .map(Map.Entry::getValue);
    }
}
