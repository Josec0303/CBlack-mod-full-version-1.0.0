package com.gravedad;

import java.util.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class Gravedad implements ModInitializer {
    public static ResourceLocation id(String p) { return ResourceLocation.fromNamespaceAndPath("gravedad", p); }
    private static final List<Item> TODOS = new ArrayList<>();

    static <T extends Item> T item(String n, T i) {
        Registry.register(BuiltInRegistries.ITEM, id(n), i);
        TODOS.add(i);
        return i;
    }
    static <T extends Block> T block(String n, T b) {
        Registry.register(BuiltInRegistries.BLOCK, id(n), b);
        item(n, new BlockItem(b, new Item.Properties()));
        return b;
    }
    static <T extends Entity> EntityType<T> entity(String n, EntityType.Builder<T> b) {
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, id(n), b.build(n));
    }

    public static final Block ROCA_LUNAR = block("roca_lunar", new Block(Properties.of().strength(1.5f, 6).requiresCorrectToolForDrops()));
    public static final Block PIEDRA = block("piedra_gravitatoria", new Block(Properties.of().strength(2, 6).requiresCorrectToolForDrops()));
    public static final Block MENA_GRAVITONIO = block("mena_gravitonio", new DropExperienceBlock(UniformInt.of(2, 5), Properties.of().strength(3).requiresCorrectToolForDrops()));
    public static final Block MENA_SINGULARIDAD = block("mena_singularidad", new DropExperienceBlock(UniformInt.of(4, 8), Properties.of().strength(4).requiresCorrectToolForDrops().lightLevel(s -> 5)));

    public static final Item GRAVITONIO = item("gravitonio", new Item(new Item.Properties()));
    public static final Item SINGULARIDAD = item("singularidad", new Item(new Item.Properties()));

    public static final Tier TIER = new Tier() {
        public int getUses() { return 1800; }
        public float getSpeed() { return 10; }
        public float getAttackDamageBonus() { return 4; }
        public net.minecraft.tags.TagKey<Block> getIncorrectBlocksForDrops() { return BlockTags.INCORRECT_FOR_DIAMOND_TOOL; }
        public int getEnchantmentValue() { return 18; }
        public Ingredient getRepairIngredient() { return Ingredient.of(GRAVITONIO); }
    };

    public static final Item PICO = item("pico_gravitonio", new PickaxeItem(TIER, new Item.Properties().attributes(PickaxeItem.createAttributes(TIER, 1, -2.8f))));
    public static final Item ESPADA = item("espada_gravitonio", new SwordItem(TIER, new Item.Properties().attributes(SwordItem.createAttributes(TIER, 3, -2.4f))));
    public static final Item BOMBA = item("bomba_agujero_negro", new BombaItem(new Item.Properties().stacksTo(16)));
    public static final Item CANON = item("canon_gravitatorio", new CanonItem(new Item.Properties().durability(500)));
    public static final Item COHETE = item("cohete_lunar", new CoheteItem(new Item.Properties().stacksTo(1)));

    public static final EntityType<BombaEntity> BOMBA_TIPO = entity("bomba",
        EntityType.Builder.<BombaEntity>of(BombaEntity::new, MobCategory.MISC).sized(0.25f, 0.25f).clientTrackingRange(8).updateInterval(2));
    public static final EntityType<AgujeroNegro> AGUJERO_TIPO = entity("agujero_negro",
        EntityType.Builder.<AgujeroNegro>of(AgujeroNegro::new, MobCategory.MISC).sized(1, 1).clientTrackingRange(16));

    public static final EntityType<Grieta> GRIETA_TIPO = entity("grieta",
        EntityType.Builder.<Grieta>of(Grieta::new, MobCategory.MISC).sized(5, 9).clientTrackingRange(16));

    public static final Item PISTOLA_DIMENSIONAL = item("pistola_dimensional", new DimensionalItem(new Item.Properties().stacksTo(1)));
    public static final EntityType<CoheteEntity> COHETE_TIPO = entity("cohete",
        EntityType.Builder.<CoheteEntity>of(CoheteEntity::new, MobCategory.MISC).sized(1.2f, 2.5f).clientTrackingRange(16).updateInterval(1));

    @Override
    public void onInitialize() {
        net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.playS2C().register(CoheteEntity.Viaje.TIPO, CoheteEntity.Viaje.CODEC);
        Registry.register(BuiltInRegistries.FEATURE, id("luna"), new LunaFeature());
        Registry.register(BuiltInRegistries.FEATURE, id("abismo"), new AbismoFeature());
        Pistola.registrar();
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(g -> TODOS.forEach(g::accept));
        ServerTickEvents.END_SERVER_TICK.register(Viajes::tick);
        // Baja gravedad en la orbita y en la dimension de gravedad
        ServerTickEvents.END_WORLD_TICK.register(world -> {
            String dim = world.dimension().location().toString();
            double factor = dim.equals("gravedad:orbita") ? -0.8 : dim.equals("gravedad:abismo") ? -0.5 : 0;
            for (Player p : world.players()) {
                ajustar(p.getAttribute(Attributes.GRAVITY), factor, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
                ajustar(p.getAttribute(Attributes.SAFE_FALL_DISTANCE), factor == 0 ? 0 : 20, AttributeModifier.Operation.ADD_VALUE);
            }
        });
    }

    private static void ajustar(AttributeInstance a, double v, AttributeModifier.Operation op) {
        if (a == null) return;
        if (v == 0) a.removeModifier(id("baja_gravedad"));
        else if (!a.hasModifier(id("baja_gravedad"))) a.addTransientModifier(new AttributeModifier(id("baja_gravedad"), v, op));
    }
}
