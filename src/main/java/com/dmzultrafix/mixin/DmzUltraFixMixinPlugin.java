package com.dmzultrafix.mixin;

import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.IMixinService;
import org.spongepowered.asm.service.MixinService;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Set;

/**
 * Version-aware Mixin config plugin so DMZ Ultra WorldGen Fix 1.1.0 works
 * seamlessly across DMZ Ultra 0.5.x, 0.6.x (including 0.6.1), and 0.7.0+.
 *
 * Checks target class presence via raw bytecode/resource lookup without
 * prematurely loading target classes, cleanly skipping mixins whose target
 * class does not exist in the installed DMZ Ultra version (e.g. SchoolPlace on 0.6.1).
 */
public final class DmzUltraFixMixinPlugin implements IMixinConfigPlugin {
    private static final Logger LOGGER = LoggerFactory.getLogger("dmzultrafix");
    private static volatile boolean mixinServiceAvailable = true;

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (targetClassName == null || targetClassName.isEmpty()) {
            return false;
        }
        boolean present = isTargetClassPresent(targetClassName);
        if (!present) {
            LOGGER.info(
                    "[dmzultrafix] Skipping optional mixin {} (target {} not present in installed DMZ Ultra version)",
                    shortName(mixinClassName),
                    targetClassName
            );
        }
        return present;
    }

    /**
     * Checks whether a target class exists on the Mixin/ModLauncher classpath
     * without loading or initializing it.
     */
    public static boolean isTargetClassPresent(String targetClassName) {
        if (targetClassName == null || targetClassName.isEmpty()) {
            return false;
        }
        String resourcePath = targetClassName.replace('.', '/') + ".class";
        if (mixinServiceAvailable) {
            try {
                IMixinService service = MixinService.getService();
                if (service != null) {
                    try (InputStream in = service.getResourceAsStream(resourcePath)) {
                        if (in != null) {
                            return true;
                        }
                    } catch (IOException ignored) {
                        // Fall through to bytecode provider check
                    }
                    try {
                        return service.getBytecodeProvider().getClassNode(targetClassName, false) != null;
                    } catch (ClassNotFoundException | IOException ignored) {
                        return false;
                    }
                }
            } catch (Throwable ignored) {
                // Standalone unit-test fallback outside ModLauncher/MixinService
                mixinServiceAvailable = false;
            }
        }
        ClassLoader cl = DmzUltraFixMixinPlugin.class.getClassLoader();
        return cl != null && cl.getResource(resourcePath) != null;
    }

    private static String shortName(String fqcn) {
        if (fqcn == null) {
            return "unknown";
        }
        int dot = fqcn.lastIndexOf('.');
        return dot >= 0 ? fqcn.substring(dot + 1) : fqcn;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
