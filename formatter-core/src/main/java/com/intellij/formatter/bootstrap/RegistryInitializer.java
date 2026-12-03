package com.intellij.formatter.bootstrap;

import com.intellij.openapi.util.registry.Registry;
import com.intellij.openapi.util.registry.RegistryKeyDescriptor;
import lombok.experimental.UtilityClass;
import java.util.Map;

/** Initializes Java formatter defaults for the pinned IntelliJ Platform version. */
@UtilityClass
public class RegistryInitializer {
    public static void initialize() {
        var key = "java.formatter.chained.calls.pre212.compatibility";
        Registry.Companion.setContributedKeys(Map.of(key, new RegistryKeyDescriptor(key, "false",
                                                                                    "Java formatter backward compatibility",
                                                                                    false, false, null, null)));
        Registry.Companion.markAsLoaded();
    }
}
