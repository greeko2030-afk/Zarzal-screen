package io.github.zoneres.mixin;

import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * Applies the render hooks only on Minecraft versions they were written for.
 * Hook group "legacy": 1.21 to 1.21.4. Other versions load the mod but do nothing (no crash).
 */
public class ZoneResMixinPlugin implements IMixinConfigPlugin {
    private static final Logger LOG = LoggerFactory.getLogger("ZoneRes");
    private boolean supported;

    @Override
    public void onLoad(String mixinPackage) {
        String v = FabricLoader.getInstance().getModContainer("minecraft")
                .map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("");
        supported = isLegacyGroup(v);
        if (supported) {
            LOG.info("Minecraft {}: render hooks enabled", v);
        } else {
            LOG.warn("Minecraft {}: no render hook for this version yet, ZoneRes will do nothing", v);
        }
    }

    static boolean isLegacyGroup(String v) {
        if (!v.startsWith("1.21")) return false;
        String[] parts = v.split("\\.");
        if (parts.length < 2 || !parts[1].replaceAll("\\D.*", "").equals("21")) return false;
        int patch = 0;
        if (parts.length >= 3) {
            try {
                patch = Integer.parseInt(parts[2].replaceAll("\\D.*", ""));
            } catch (NumberFormatException e) {
                return false;
            }
        }
        return patch <= 4;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return supported;
    }

    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String t, ClassNode c, String m, IMixinInfo i) {}
    @Override public void postApply(String t, ClassNode c, String m, IMixinInfo i) {}
}
