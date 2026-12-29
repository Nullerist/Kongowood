package dev.sblegends;

import mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import mods.flammpfeil.slashblade.recipe.SlashBladeShapedRecipe;
import mods.flammpfeil.slashblade.recipe.SlashBladeShapedRecipeSerializer;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.common.capabilities.ICapabilityProvider;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Dedicated shaped recipe subclass for sblegends:kongowood only.
 * Preserves full upstream SlashBladeShapedRecipe matching, inheritance, JEI visibility,
 * and Twilight Forest uncrafting compatibility, while ensuring Kongowood's four innate
 * enchantment levels are never clamped downward by upstream updateEnchantment.
 */
public final class KongowoodRecipe extends SlashBladeShapedRecipe {
    public static final ResourceLocation KONGOWOOD_ID = KongowoodRecipeRules.KONGOWOOD_ID;
    public static final String KONGOWOOD_KEY = KongowoodRecipeRules.KONGOWOOD_KEY;
    public static final String SERIALIZER_PATH = "kongowood_shaped";

    public static final int FLOOR_SHARPNESS = KongowoodRecipeRules.FLOOR_SHARPNESS;
    public static final int FLOOR_SMITE = KongowoodRecipeRules.FLOOR_SMITE;
    public static final int FLOOR_BANE = KongowoodRecipeRules.FLOOR_BANE;
    public static final int FLOOR_UNBREAKING = KongowoodRecipeRules.FLOOR_UNBREAKING;
    public static final int FLOOR_POWER = KongowoodRecipeRules.FLOOR_POWER;

    public static final RecipeSerializer<KongowoodRecipe> SERIALIZER =
            new SlashBladeShapedRecipeSerializer<ShapedRecipe, KongowoodRecipe>(
                    RecipeSerializer.f_44076_,
                    KongowoodRecipe::new
            );

    public KongowoodRecipe(ShapedRecipe compose, ResourceLocation outputBlade) {
        super(compose, outputBlade);
    }

    @Override
    public RecipeSerializer<?> m_7707_() {
        return SERIALIZER;
    }

    @Override
    public ItemStack m_5874_(CraftingContainer container, RegistryAccess access) {
        ItemStack result = super.m_5874_(container, access);
        enforceInnateFloors(result, this.getOutputBlade());
        return result;
    }

    public static boolean isTargetBlade(ResourceLocation outputBlade, String translationKey) {
        return KongowoodRecipeRules.isTargetBlade(outputBlade, translationKey);
    }

    public static <K> boolean enforceFloorMap(Map<K, Integer> current, Map<K, Integer> floors) {
        return KongowoodRecipeRules.enforceFloorMap(current, floors);
    }

    static void enforceInnateFloors(ItemStack result, ResourceLocation outputBlade) {
        if (result == null
                || result.m_41619_()
                || !KONGOWOOD_ID.equals(outputBlade)
                || !(result.m_41720_() instanceof ItemSlashBlade)) {
            return;
        }
        ISlashBladeState state = ((ICapabilityProvider) (Object) result)
                .getCapability(ItemSlashBlade.BLADESTATE)
                .orElse(null);
        if (state == null || state.isEmpty() || !KongowoodRecipeRules.isTargetBlade(outputBlade, state.getTranslationKey())) {
            return;
        }
        Map<Enchantment, Integer> floors = new LinkedHashMap<Enchantment, Integer>();
        floors.put(Enchantments.f_44977_, Integer.valueOf(FLOOR_SHARPNESS));
        floors.put(Enchantments.f_44978_, Integer.valueOf(FLOOR_SMITE));
        floors.put(Enchantments.f_44979_, Integer.valueOf(FLOOR_BANE));
        floors.put(Enchantments.f_44986_, Integer.valueOf(FLOOR_UNBREAKING));
        floors.put(Enchantments.f_44988_, Integer.valueOf(FLOOR_POWER));

        Map<Enchantment, Integer> enchants = new LinkedHashMap<Enchantment, Integer>(result.getAllEnchantments());
        if (KongowoodRecipeRules.enforceFloorMap(enchants, floors)) {
            EnchantmentHelper.m_44865_(enchants, result);
        }
    }
}
