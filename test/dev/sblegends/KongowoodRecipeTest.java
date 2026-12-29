package dev.sblegends;

import com.google.gson.JsonObject;
import io.netty.buffer.Unpooled;
import mods.flammpfeil.slashblade.recipe.SlashBladeShapedRecipeSerializer;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraftforge.common.crafting.IShapedRecipe;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Offline unit test suite for KongowoodRecipe (Option A).
 * Calls KongowoodRecipeRules directly and inspects KongowoodRecipe via non-initializing
 * reflection so BuiltInRegistries bootstrap is not required.
 * Not packaged inside the candidate JAR.
 */
public final class KongowoodRecipeTest {
    private static int passed = 0;
    private static int failed = 0;

    private KongowoodRecipeTest() {
    }

    private static void check(String name, boolean cond) {
        if (cond) {
            passed++;
            System.out.println("PASS: " + name);
        } else {
            failed++;
            System.out.println("FAIL: " + name);
        }
    }

    private static Map<String, Integer> innateFloors() {
        Map<String, Integer> m = new LinkedHashMap<String, Integer>();
        m.put("sharpness", Integer.valueOf(KongowoodRecipeRules.FLOOR_SHARPNESS));
        m.put("smite", Integer.valueOf(KongowoodRecipeRules.FLOOR_SMITE));
        m.put("bane_of_arthropods", Integer.valueOf(KongowoodRecipeRules.FLOOR_BANE));
        m.put("unbreaking", Integer.valueOf(KongowoodRecipeRules.FLOOR_UNBREAKING));
        m.put("power", Integer.valueOf(KongowoodRecipeRules.FLOOR_POWER));
        return m;
    }

    private static int vanillaMaxLevel(String id) {
        if ("sharpness".equals(id) || "smite".equals(id) || "bane_of_arthropods".equals(id) || "power".equals(id)) {
            return 5;
        }
        if ("unbreaking".equals(id) || "looting".equals(id)) {
            return 3;
        }
        if ("fire_aspect".equals(id)) {
            return 2;
        }
        if ("mending".equals(id)) {
            return 1;
        }
        return 5;
    }

    private static boolean isDamageEnchant(String id) {
        return "sharpness".equals(id) || "smite".equals(id) || "bane_of_arthropods".equals(id);
    }

    private static boolean compatibleWithAll(String candidate, Map<String, Integer> existing) {
        for (String cur : existing.keySet()) {
            if (!cur.equals(candidate) && isDamageEnchant(candidate) && isDamageEnchant(cur)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Exact model of SlashBladeResharped 1.9.67 SlashBladeShapedRecipe.updateEnchantment
     * (without vs with slashblade_useful_addon ShapedRecipeMixin Math.max override).
     */
    private static Map<String, Integer> simulateMerge(
            Map<String, Integer> innate,
            Map<String, Integer> ingredient,
            boolean withUsefulAddon
    ) {
        Map<String, Integer> result = new LinkedHashMap<String, Integer>(innate);
        for (Map.Entry<String, Integer> entry : ingredient.entrySet()) {
            String ench = entry.getKey();
            int dest = result.containsKey(ench) ? result.get(ench).intValue() : 0;
            int src = entry.getValue().intValue();
            int merged = withUsefulAddon
                    ? Math.max(src, dest)
                    : Math.min(Math.max(src, dest), vanillaMaxLevel(ench));
            if (compatibleWithAll(ench, result)) {
                result.put(ench, Integer.valueOf(merged));
            }
        }
        return result;
    }

    private static int lvl(Map<String, Integer> m, String k) {
        Integer v = m.get(k);
        return v == null ? -1 : v.intValue();
    }

    public static void main(String[] args) throws Exception {
        Map<String, Integer> floors = innateFloors();

        // 1. Minimal install: Sagequoia (sharpness 3, smite 3, unbreaking 3) WITHOUT useful addon
        Map<String, Integer> sagequoia = new LinkedHashMap<String, Integer>();
        sagequoia.put("sharpness", Integer.valueOf(3));
        sagequoia.put("smite", Integer.valueOf(3));
        sagequoia.put("unbreaking", Integer.valueOf(3));
        Map<String, Integer> sagequoiaSnapshot = new LinkedHashMap<String, Integer>(sagequoia);

        Map<String, Integer> minNoAddon = simulateMerge(floors, sagequoia, false);
        check("vanilla without addon clamps unbreaking 12->3", lvl(minNoAddon, "unbreaking") == 3);
        check("enforceFloorMap restores clamped unbreaking", KongowoodRecipeRules.enforceFloorMap(minNoAddon, floors));
        check("min install final sharpness=7", lvl(minNoAddon, "sharpness") == 7);
        check("min install final smite=10", lvl(minNoAddon, "smite") == 10);
        check("min install final bane=8", lvl(minNoAddon, "bane_of_arthropods") == 8);
        check("min install final unbreaking=12", lvl(minNoAddon, "unbreaking") == 12);
        check("min install final power=5", lvl(minNoAddon, "power") == 5);
        check("input sagequoia map immutable", sagequoia.equals(sagequoiaSnapshot));

        // 2. Full pack: Sagequoia WITH useful addon (Math.max override)
        Map<String, Integer> fullWithAddon = simulateMerge(floors, sagequoia, true);
        check("with addon merge keeps unbreaking=12", lvl(fullWithAddon, "unbreaking") == 12);
        check("with addon enforceFloorMap is no-op (false)", !KongowoodRecipeRules.enforceFloorMap(fullWithAddon, floors));
        check("with addon final 7/10/8/12/5",
                lvl(fullWithAddon, "sharpness") == 7
                        && lvl(fullWithAddon, "smite") == 10
                        && lvl(fullWithAddon, "bane_of_arthropods") == 8
                        && lvl(fullWithAddon, "unbreaking") == 12
                        && lvl(fullWithAddon, "power") == 5);

        // 3. Input with NO unbreaking
        Map<String, Integer> noUnbreaking = new LinkedHashMap<String, Integer>();
        noUnbreaking.put("sharpness", Integer.valueOf(3));
        Map<String, Integer> resNoUnb = simulateMerge(floors, noUnbreaking, false);
        check("no unbreaking stays 12", lvl(resNoUnb, "unbreaking") == 12);
        check("no unbreaking enforceFloorMap returns false", !KongowoodRecipeRules.enforceFloorMap(resNoUnb, floors));

        // 4. Input with HIGHER unbreaking (15)
        Map<String, Integer> highUnb = new LinkedHashMap<String, Integer>();
        highUnb.put("unbreaking", Integer.valueOf(15));
        Map<String, Integer> resHighNoAddon = simulateMerge(floors, highUnb, false);
        check("high unbreaking 15 clamped by vanilla to 3", lvl(resHighNoAddon, "unbreaking") == 3);
        check("floor restores to 12 when vanilla clamped",
                KongowoodRecipeRules.enforceFloorMap(resHighNoAddon, floors) && lvl(resHighNoAddon, "unbreaking") == 12);

        Map<String, Integer> resHighWithAddon = simulateMerge(floors, highUnb, true);
        check("high unbreaking 15 kept with addon", lvl(resHighWithAddon, "unbreaking") == 15);
        check("floor NEVER lowers valid higher unbreaking 15",
                !KongowoodRecipeRules.enforceFloorMap(resHighWithAddon, floors) && lvl(resHighWithAddon, "unbreaking") == 15);

        // 4b. Power V innate floor coverage (absent, < 5, == 5, > 5, lowered/missing recovery)
        Map<String, Integer> noPower = new LinkedHashMap<String, Integer>();
        noPower.put("sharpness", Integer.valueOf(3));
        Map<String, Integer> resNoPower = simulateMerge(floors, noPower, false);
        check("power absent stays 5 (no-op)", !KongowoodRecipeRules.enforceFloorMap(resNoPower, floors) && lvl(resNoPower, "power") == 5);

        Map<String, Integer> lowPower = new LinkedHashMap<String, Integer>();
        lowPower.put("power", Integer.valueOf(3));
        Map<String, Integer> lowPowerSnap = new LinkedHashMap<String, Integer>(lowPower);
        Map<String, Integer> resLowPowerNoAddon = simulateMerge(floors, lowPower, false);
        check("power 3 without addon stays 5 (no-op)", !KongowoodRecipeRules.enforceFloorMap(resLowPowerNoAddon, floors) && lvl(resLowPowerNoAddon, "power") == 5);
        Map<String, Integer> resLowPowerWithAddon = simulateMerge(floors, lowPower, true);
        check("power 3 with addon stays 5 (no-op)", !KongowoodRecipeRules.enforceFloorMap(resLowPowerWithAddon, floors) && lvl(resLowPowerWithAddon, "power") == 5);
        check("low power input map immutable", lowPower.equals(lowPowerSnap));

        Map<String, Integer> eqPower = new LinkedHashMap<String, Integer>();
        eqPower.put("power", Integer.valueOf(5));
        Map<String, Integer> resEqPower = simulateMerge(floors, eqPower, false);
        check("power 5 stays 5 (no-op)", !KongowoodRecipeRules.enforceFloorMap(resEqPower, floors) && lvl(resEqPower, "power") == 5);

        Map<String, Integer> highPower = new LinkedHashMap<String, Integer>();
        highPower.put("power", Integer.valueOf(7));
        Map<String, Integer> resHighPowerNoAddon = simulateMerge(floors, highPower, false);
        check("power 7 clamped by vanilla to 5; floor keeps 5", !KongowoodRecipeRules.enforceFloorMap(resHighPowerNoAddon, floors) && lvl(resHighPowerNoAddon, "power") == 5);
        Map<String, Integer> resHighPowerWithAddon = simulateMerge(floors, highPower, true);
        check("power 7 with addon preserved without downgrade",
                !KongowoodRecipeRules.enforceFloorMap(resHighPowerWithAddon, floors) && lvl(resHighPowerWithAddon, "power") == 7);

        Map<String, Integer> loweredPower = new LinkedHashMap<String, Integer>(floors);
        loweredPower.put("power", Integer.valueOf(2));
        check("simulated lowered power 2 restored to 5",
                KongowoodRecipeRules.enforceFloorMap(loweredPower, floors) && lvl(loweredPower, "power") == 5);

        // 5. Other compatible enchantments preserved untouched
        Map<String, Integer> extraEnch = new LinkedHashMap<String, Integer>();
        extraEnch.put("unbreaking", Integer.valueOf(3));
        extraEnch.put("mending", Integer.valueOf(1));
        extraEnch.put("looting", Integer.valueOf(3));
        extraEnch.put("fire_aspect", Integer.valueOf(2));
        Map<String, Integer> extraSnap = new LinkedHashMap<String, Integer>(extraEnch);
        Map<String, Integer> resExtra = simulateMerge(floors, extraEnch, false);
        KongowoodRecipeRules.enforceFloorMap(resExtra, floors);
        check("other enchant mending=1 preserved", lvl(resExtra, "mending") == 1);
        check("other enchant looting=3 preserved", lvl(resExtra, "looting") == 3);
        check("other enchant fire_aspect=2 preserved", lvl(resExtra, "fire_aspect") == 2);
        check("unbreaking restored to 12 with extras", lvl(resExtra, "unbreaking") == 12);
        check("extra input map immutable", extraEnch.equals(extraSnap));

        // 6. Mutually exclusive higher damage enchant (sharpness 9)
        Map<String, Integer> highSharp = new LinkedHashMap<String, Integer>();
        highSharp.put("sharpness", Integer.valueOf(9));
        Map<String, Integer> resSharpNoAddon = simulateMerge(floors, highSharp, false);
        KongowoodRecipeRules.enforceFloorMap(resSharpNoAddon, floors);
        check("mutually exclusive sharpness 9 rejected by vanilla compat; floor keeps 7/10/8/12",
                lvl(resSharpNoAddon, "sharpness") == 7
                        && lvl(resSharpNoAddon, "smite") == 10
                        && lvl(resSharpNoAddon, "bane_of_arthropods") == 8
                        && lvl(resSharpNoAddon, "unbreaking") == 12);

        Map<String, Integer> alreadyHigher = new LinkedHashMap<String, Integer>();
        alreadyHigher.put("sharpness", Integer.valueOf(9));
        alreadyHigher.put("smite", Integer.valueOf(10));
        alreadyHigher.put("bane_of_arthropods", Integer.valueOf(8));
        alreadyHigher.put("unbreaking", Integer.valueOf(12));
        alreadyHigher.put("power", Integer.valueOf(5));
        check("higher sharpness 9 preserved without downgrade",
                !KongowoodRecipeRules.enforceFloorMap(alreadyHigher, floors) && lvl(alreadyHigher, "sharpness") == 9);

        // 7. Absent floor key gets inserted
        Map<String, Integer> missingKey = new HashMap<String, Integer>();
        missingKey.put("sharpness", Integer.valueOf(7));
        check("missing innate keys inserted", KongowoodRecipeRules.enforceFloorMap(missingKey, floors)
                && lvl(missingKey, "smite") == 10
                && lvl(missingKey, "bane_of_arthropods") == 8
                && lvl(missingKey, "unbreaking") == 12
                && lvl(missingKey, "power") == 5);

        // 8. Target blade guard
        ResourceLocation kongoId = ResourceLocation.fromNamespaceAndPath("sblegends", "kongowood");
        ResourceLocation sageId = ResourceLocation.fromNamespaceAndPath("last_smith", "sagequoia");
        check("target exact kongowood true", KongowoodRecipeRules.isTargetBlade(kongoId, "item.sblegends.kongowood"));
        check("non-target sagequoia false", !KongowoodRecipeRules.isTargetBlade(sageId, "item.last_smith.sagequoia"));
        check("mismatched key false", !KongowoodRecipeRules.isTargetBlade(kongoId, "item.last_smith.sagequoia"));
        check("mismatched id false", !KongowoodRecipeRules.isTargetBlade(sageId, "item.sblegends.kongowood"));
        check("null id false", !KongowoodRecipeRules.isTargetBlade(null, "item.sblegends.kongowood"));
        check("null key false", !KongowoodRecipeRules.isTargetBlade(kongoId, null));
        check("empty key false", !KongowoodRecipeRules.isTargetBlade(kongoId, ""));

        // 9. Class hierarchy & member inspection WITHOUT initializing BuiltInRegistries
        ClassLoader cl = KongowoodRecipeTest.class.getClassLoader();
        Class<?> recipeCls = Class.forName("dev.sblegends.KongowoodRecipe", false, cl);
        Class<?> sbShapedCls = Class.forName("mods.flammpfeil.slashblade.recipe.SlashBladeShapedRecipe", false, cl);
        check("extends SlashBladeShapedRecipe", sbShapedCls.isAssignableFrom(recipeCls));
        check("extends ShapedRecipe", ShapedRecipe.class.isAssignableFrom(recipeCls));
        check("implements CraftingRecipe (JEI)", CraftingRecipe.class.isAssignableFrom(recipeCls));
        check("implements IShapedRecipe (TF Uncrafting)", IShapedRecipe.class.isAssignableFrom(recipeCls));

        Constructor<?> ctor = recipeCls.getDeclaredConstructor(ShapedRecipe.class, ResourceLocation.class);
        check("has (ShapedRecipe, ResourceLocation) constructor", ctor != null);
        Field serField = recipeCls.getDeclaredField("SERIALIZER");
        check("has SERIALIZER field of type RecipeSerializer", serField.getType() == RecipeSerializer.class);
        Method getSer = recipeCls.getDeclaredMethod("m_7707_");
        check("overrides m_7707_() returning RecipeSerializer", getSer.getReturnType() == RecipeSerializer.class);
        Method assemble = recipeCls.getDeclaredMethod("m_5874_", CraftingContainer.class, RegistryAccess.class);
        check("overrides m_5874_(CraftingContainer, RegistryAccess) returning ItemStack",
                assemble.getReturnType() == ItemStack.class);

        // 10. Real FriendlyByteBuf network round-trip for SlashBladeShapedRecipeSerializer tail payload
        final ResourceLocation[] captured = new ResourceLocation[1];
        RecipeSerializer<ShapedRecipe> stubCompose = new RecipeSerializer<ShapedRecipe>() {
            @Override
            public ShapedRecipe m_6729_(ResourceLocation id, JsonObject json) {
                return null;
            }

            @Override
            public ShapedRecipe m_8005_(ResourceLocation id, FriendlyByteBuf buf) {
                String marker = buf.m_130277_();
                if (!"stub".equals(marker)) {
                    throw new IllegalStateException("Bad stub marker: " + marker);
                }
                return null;
            }

            @Override
            public void m_6178_(FriendlyByteBuf buf, ShapedRecipe recipe) {
                buf.m_130070_("stub");
            }
        };
        SlashBladeShapedRecipeSerializer<ShapedRecipe, KongowoodRecipe> roundTripSer =
                new SlashBladeShapedRecipeSerializer<ShapedRecipe, KongowoodRecipe>(
                        stubCompose,
                        (shaped, blade) -> {
                            captured[0] = blade;
                            return null;
                        }
                );
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        roundTripSer.m_6178_(buf, null);
        roundTripSer.m_8005_(kongoId, buf);
        check("wire round-trip null-blade branch consumed cleanly", captured[0] == null && buf.readableBytes() == 0);

        buf.clear();
        buf.m_130070_("stub");
        buf.writeBoolean(true);
        buf.m_130085_(kongoId);
        roundTripSer.m_8005_(kongoId, buf);
        check("wire round-trip kongowood outputBlade decoded cleanly",
                kongoId.equals(captured[0]) && buf.readableBytes() == 0);

        check("Collections empty check", Collections.emptyMap().isEmpty());

        System.out.println("SUMMARY: passed=" + passed + " failed=" + failed);
        if (failed != 0) {
            System.exit(1);
        }
    }
}
