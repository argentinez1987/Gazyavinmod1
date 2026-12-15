package com.example.footballmod;

import java.util.List;

import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(FootballMod.MODID)
public class FootballMod {
    public static final String MODID = "footballmod";

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, MODID);
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);

    // Хитбокс: 2 блока в ширину, 3 блока в высоту
    public static final DeferredHolder<EntityType<?>, EntityType<FootballerEntity>> FOOTBALLER =
            ENTITIES.register("footballer", () ->
                    EntityType.Builder.of(FootballerEntity::new, MobCategory.MONSTER)
                            .sized(2.0f, 3.0f)
                            .eyeHeight(2.6f)
                            .clientTrackingRange(10)
                            .build("footballer"));

    // Материал брюк (текстура: textures/models/armor/burger_pants_layer_2.png)
    public static final Holder<ArmorMaterial> BURGER_MATERIAL = ARMOR_MATERIALS.register("burger_pants", () ->
            new ArmorMaterial(
                    Util.make(new java.util.EnumMap<>(ArmorItem.Type.class), map -> {
                        map.put(ArmorItem.Type.BOOTS, 0);
                        map.put(ArmorItem.Type.LEGGINGS, 4);
                        map.put(ArmorItem.Type.CHESTPLATE, 0);
                        map.put(ArmorItem.Type.HELMET, 0);
                        map.put(ArmorItem.Type.BODY, 0);
                    }),
                    12,
                    SoundEvents.ARMOR_EQUIP_LEATHER,
                    () -> Ingredient.EMPTY,
                    List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(MODID, "burger_pants"))),
                    0.0F,
                    0.0F));

    public static final DeferredItem<DeferredSpawnEggItem> FOOTBALLER_SPAWN_EGG =
            ITEMS.register("footballer_spawn_egg", () ->
                    new DeferredSpawnEggItem(FOOTBALLER, 0xC99464, 0xC81923, new Item.Properties()));

    public static final DeferredItem<BurgerPantsItem> BURGER_PANTS =
            ITEMS.register("burger_pants", () ->
                    new BurgerPantsItem(new Item.Properties()
                            .durability(ArmorItem.Type.LEGGINGS.getDurability(25))));

    public static final DeferredItem<BurgerItem> BURGER =
            ITEMS.register("burger", () ->
                    new BurgerItem(new Item.Properties().food(
                            new FoodProperties.Builder().nutrition(8).saturationModifier(0.8F).build())));

    public FootballMod(IEventBus modBus) {
        ENTITIES.register(modBus);
        ARMOR_MATERIALS.register(modBus);
        ITEMS.register(modBus);
        modBus.addListener(this::registerAttributes);
        modBus.addListener(this::addToCreativeTab);
        NeoForge.EVENT_BUS.addListener(this::onEquipmentChange);
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(FOOTBALLER.get(), FootballerEntity.createAttributes().build());
    }

    private void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(FOOTBALLER_SPAWN_EGG);
        }
        if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(BURGER);
        }
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(BURGER_PANTS);
        }
    }

    /** Сняли штаны - регенерация от них пропадает сразу. */
    private void onEquipmentChange(LivingEquipmentChangeEvent event) {
        if (event.getEntity().level().isClientSide) {
            return;
        }
        if (event.getSlot() == EquipmentSlot.LEGS
                && event.getFrom().is(BURGER_PANTS.get())
                && !event.getTo().is(BURGER_PANTS.get())) {
            MobEffectInstance regen = event.getEntity().getEffect(MobEffects.REGENERATION);
            if (regen != null && regen.isAmbient()) {
                event.getEntity().removeEffect(MobEffects.REGENERATION);
            }
        }
    }
}
