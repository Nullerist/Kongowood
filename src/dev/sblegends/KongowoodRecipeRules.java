package dev.sblegends;

import net.minecraft.resources.ResourceLocation;

import java.util.Map;

/**
 * Pure, registry-free rules for Kongowood's dedicated shaped recipe.
 * Isolated from SlashBladeShapedRecipe so offline unit tests can exercise the real
 * production methods without triggering BuiltInRegistries bootstrap.
 */
public final class KongowoodRecipeRules {
    public static final ResourceLocation KONGOWOOD_ID = ResourceLocation.fromNamespaceAndPath("sblegends", "kongowood");
    public static final String KONGOWOOD_KEY = "item.sblegends.kongowood";

    public static final int FLOOR_SHARPNESS = 7;
    public static final int FLOOR_SMITE = 10;
    public static final int FLOOR_BANE = 8;
    public static final int FLOOR_UNBREAKING = 12;
    public static final int FLOOR_POWER = 5;

    private KongowoodRecipeRules() {
    }

    public static boolean isTargetBlade(ResourceLocation outputBlade, String translationKey) {
        return KONGOWOOD_ID.equals(outputBlade) && KONGOWOOD_KEY.equals(translationKey);
    }

    /**
     * Raises any entry in {@code current} that is absent or below its innate floor in
     * {@code floors}. Never lowers valid higher levels and never modifies other keys.
     */
    public static <K> boolean enforceFloorMap(Map<K, Integer> current, Map<K, Integer> floors) {
        boolean changed = false;
        for (Map.Entry<K, Integer> entry : floors.entrySet()) {
            K key = entry.getKey();
            int floor = entry.getValue().intValue();
            Integer existing = current.get(key);
            if (existing == null || existing.intValue() < floor) {
                current.put(key, Integer.valueOf(floor));
                changed = true;
            }
        }
        return changed;
    }
}
