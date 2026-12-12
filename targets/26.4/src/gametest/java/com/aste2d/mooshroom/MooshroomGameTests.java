package com.aste2d.mooshroom;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Real server fixtures: registry loading, mixins, world placement, drops and consumption. */
public final class MooshroomGameTests {
    @GameTest(maxTicks = 20)
    public void allFourLanguagesResolveOnServer(GameTestHelper helper) {
        String[] languages={"en_us","zh_cn","zh_tw","ja_jp"};
        String[] names={"Mooshroom Energy","哞菇能量饮料","哞菇能量飲料","ムーシュルーム・エナジー"};
        for(int i=0;i<languages.length;i++){
            var language=xyz.nucleoid.server.translations.api.language.ServerLanguage.getLanguage(languages[i]);
            var name=xyz.nucleoid.server.translations.api.Localization.component(food("mooshroom_energy").getHoverName(),language);
            helper.assertTrue(clientFallback(name).equals(names[i]),"Localized item name: "+languages[i]+" actual: "+clientFallback(name));
            var freezing=clientFallback(xyz.nucleoid.server.translations.api.Localization.component(Component.translatable("text.aste.freezing",27,"III",27),language));
            helper.assertTrue(!freezing.contains("text.aste")&&freezing.contains("27")&&freezing.contains("%"),"Formatted freezing tooltip: "+languages[i]);
            var root=helper.getLevel().getServer().getAdvancements().get(Identifier.parse("aste:root")).value().display().orElseThrow();
            var description=clientFallback(xyz.nucleoid.server.translations.api.Localization.component(root.description(),language));
            helper.assertTrue(description.startsWith(new String[]{"Loaded creations","已加载的作品","已載入的作品","読み込み済みの作品"}[i]),"Localized advancement: "+languages[i]);
        }
        helper.succeed();
    }
    private static String clientFallback(Component component) {
        if(component.getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents text && text.getFallback()!=null)
            return String.format(java.util.Locale.ROOT,text.getFallback(),text.getArgs());
        return component.getString();
    }
    @GameTest(maxTicks = 40)
    public void inventoryAdvancementsAndFourEnergyHistory(GameTestHelper helper) throws Exception {
        var server = helper.getLevel().getServer();
        var manager = server.getAdvancements();
        var player = helper.makeMockServerPlayerInLevel();
        var tracker = player.getAdvancements();
        try {
            // Reset this fixture's saved progress; mock UUIDs may be reused between test launches.
            for (var entry : manager.getAllAdvancements()) if (entry.id().getNamespace().equals("aste"))
                for (var criterion : entry.value().criteria().keySet()) tracker.revoke(entry, criterion);
            net.minecraft.advancements.triggers.CriteriaTriggers.TICK.trigger(player);
            helper.assertTrue(tracker.getOrStartProgress(manager.get(Identifier.parse("aste:root"))).isDone(), "Shared tab appears on login");
            helper.assertTrue(tracker.getOrStartProgress(manager.get(Identifier.parse("aste:loaded/mooshroom_energy"))).isDone(), "Loaded project is completed quietly");
            helper.assertTrue(manager.get(Identifier.parse("aste:loaded/apple_enchant")) == null, "Absent packs leave no locked nodes");
            helper.assertTrue(manager.get(Identifier.parse("aste:loaded/food_balance")) == null, "Reference files do not count as an enabled pack");
            var collection = manager.get(Identifier.parse("aste:mooshroom/root"));
            helper.assertTrue(!tracker.getOrStartProgress(collection).isDone(), "Collection tab needs an item");
            String[][] pairs = {
                {"fried_egg", "fried_eggs"}, {"mooshroom_big", "burger"}, {"sandwich_egg_3", "sandwich"},
                {"fried_dragon_egg", "rare_fried_eggs"}, {"sandwich_dragon_egg_2", "rare_sandwich"}, {"mooshroom_big_grand", "grand_burger"},
                {"iced_water_i", "iced_water"}, {"cocktail_classic", "cocktail"}, {"berry_frappe", "frappe"}, {"berry_hot_drink", "hot_drink"},
                {"small_cake", "small_cake"}, {"raccoon_cupcake", "raccoon_cupcake"}, {"mooshroom_donalds", "potato_chips"}, {"macaron", "macaron"}, {"sauteed_kale", "pickles"}
            };
            for (var pair : pairs) {
                player.getInventory().clearContent();
                var stack = food(pair[0]);
                player.getInventory().setItem(0, stack);
                net.minecraft.advancements.triggers.CriteriaTriggers.INVENTORY_CHANGED.trigger(player, player.getInventory(), stack);
                helper.assertTrue(tracker.getOrStartProgress(manager.get(Identifier.parse("aste:mooshroom/" + pair[1]))).isDone(), pair[1] + " completes on entering inventory");
            }
            helper.assertTrue(tracker.getOrStartProgress(collection).isDone(), "Any food opens the collection tab");
            var all = manager.get(Identifier.parse("aste:mooshroom/all_energy"));
            String[] drinks = {"mooshroom_energy", "mooshroom_energy_absolute_zero", "mooshroom_energy_pink", "mooshroom_energy_zero_ultra"};
            for (int i = 0; i < drinks.length; i++) {
                player.getInventory().clearContent();
                var stack = food(drinks[i]);
                player.getInventory().setItem(0, stack);
                net.minecraft.advancements.triggers.CriteriaTriggers.INVENTORY_CHANGED.trigger(player, player.getInventory(), stack);
                helper.assertValueEqual(tracker.getOrStartProgress(all).isDone(), i == 3, "Distinct energy history, one can at a time");
            }
            tracker.save();
            tracker.reload(manager);
            helper.assertTrue(tracker.getOrStartProgress(all).isDone(), "Collection history survives reload");
            var icon = manager.get(Identifier.parse("aste:root")).value().display().orElseThrow().icon().create();
            helper.assertTrue(icon.is(Items.GOLDEN_CARROT) && !icon.hasFoil(), "Golden carrot root has no enchantment glint");
            helper.assertTrue(server.getFunctions().get(Identifier.parse("aste:hub/home")).isPresent(), "Clickable homepage function parses");
            helper.assertTrue(!server.getCommands().parseBox().parse("aste",net.minecraft.commands.ParseContext.of(server.createCommandSourceStack())).isEmpty(), "Public /aste command registered");
            var options=player.clientInformation();
            var fields=options.getClass().getRecordComponents();
            var args=new Object[fields.length];
            var types=new Class<?>[fields.length];
            for(int index=0;index<fields.length;index++) {
                types[index]=fields[index].getType();
                args[index]=fields[index].getName().equals("language")?"ja_jp":fields[index].getAccessor().invoke(options);
            }
            player.updateOptions((net.minecraft.server.level.ClientInformation) options.getClass().getDeclaredConstructor(types).newInstance(args));
            helper.assertTrue(tracker.getOrStartProgress(all).isDone(),"Language switching preserves collection history");
        } finally {
            server.getPlayerList().remove(player);
        }
        helper.succeed();
    }

    private static ItemStack food(String id) {
        var item = MooshroomItems.all().get(id);
        if (item == null) throw new IllegalStateException("Missing food: " + id);
        return new ItemStack(item);
    }

    @GameTest(maxTicks = 30)
    public void clearCommandStopsFoodParticlesAndTimers(GameTestHelper helper) throws Exception {
        var level=helper.getLevel();
        var server=level.getServer();
        var user=helper.makeMockServerPlayerInLevel();
        try {
            FoodRuntime.afterConsume(user,food("mooshroom_energy"),20);
            FoodRuntime.afterConsume(user,food("fried_dragon_egg"),20);
            FoodRuntime.afterConsume(user,food("sauteed_kale"),20);
            DrinkRuntime.onConsume(level,user,food("berry_frappe"));
            DrinkRuntime.onConsume(level,user,food("berry_hot_drink"));
            user.setTicksFrozen(80);
            user.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.SPEED,200));
            var source=server.createCommandSourceStack().withEntity(user);
            var commands=server.getCommands();
            commands.performPrefixedCommand(source,"effect clear @s minecraft:speed");
            helper.assertTrue(DrinkRuntime.preventsIgnition(user),"Clearing a specific effect preserves food timers");
            commands.performPrefixedCommand(source,"effect clear @s");
            helper.assertTrue(!FoodRuntime.clear(user),"All food timers, including particle emission, already removed by command");
            helper.assertTrue(!DrinkRuntime.preventsIgnition(user)&&!DrinkRuntime.preventsFreezing(user),"No frappe or hot-drink immunity remains");
            helper.assertTrue(!DrinkRuntime.clear(user)&&user.getTicksFrozen()==0,"Drink freezing cleared");
            helper.assertTrue(!user.getAttribute(Attributes.KNOCKBACK_RESISTANCE).hasModifier(Identifier.parse("aste:dragon_meal")),"Dragon resistance removed");
            FoodRuntime.afterConsume(user,new ItemStack(Items.BREAD),20);
            helper.assertTrue(!user.hasEffect(MobEffects.ABSORPTION),"Cleared pickle timer cannot reward subsequent food");
        } finally { server.getPlayerList().remove(user); }
        helper.succeed();
    }

    private static void floor(GameTestHelper helper) {
        for (int x = 0; x < 5; x++) for (int z = 0; z < 5; z++) helper.setBlock(x, 0, z, Blocks.STONE);
    }

    private static LivingEntity pig(GameTestHelper helper, int x, int z) {
        return helper.spawnWithNoFreeWill(EntityTypes.PIG, new Vec3(x + 0.5, 1, z + 0.5));
    }

    @GameTest(maxTicks = 30)
    public void placedFoodDropsAndCanBeEaten(GameTestHelper helper) {
        floor(helper);
        var level = helper.getLevel();
        var relative = new BlockPos(1, 1, 1);
        var absolute = helper.absolutePos(relative);
        var player = helper.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        player.setPos(helper.absoluteVec(new Vec3(2.5, 1, 1.5)));
        player.getFoodData().setFoodLevel(10);
        var held = food("fried_egg");
        held.setCount(2);
        held.set(DataComponents.CUSTOM_NAME, Component.literal("Placed breakfast"));
        var expected = held.copyWithCount(1);
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        var hit = new BlockHitResult(Vec3.atBottomCenterOf(absolute), Direction.UP, absolute.below(), false);
        var action = held.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        helper.assertTrue(action.consumesAction(), "Near placement must succeed");
        helper.assertBlockPresent(FoodBlocks.FOOD, relative);
        helper.assertValueEqual(held.getCount(), 1, "Placement consumes one serving");
        var blockEntity = helper.getBlockEntity(relative, FoodBlockEntity.class);
        helper.assertTrue(ItemStack.isSameItemSameComponents(expected, blockEntity.food()), "Placed item keeps food components");
        helper.assertTrue(level.getBlockState(absolute).getDestroyProgress(player, level, absolute) >= 1,
                "One mining action must suffice");

        level.destroyBlock(absolute, true, player);
        helper.assertBlockPresent(Blocks.AIR, relative);
        var drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(absolute).inflate(0.75));
        helper.assertValueEqual(drops.size(), 1, "Breaking produces one dropped entity");
        var recovered = drops.getFirst().getItem();
        helper.assertValueEqual(recovered.getCount(), 1, "Breaking returns one serving");
        helper.assertTrue(ItemStack.isSameItemSameComponents(expected, recovered), "Picked up food retains all data");
        var afterEating = recovered.finishUsingItem(level, player);
        helper.assertTrue(afterEating.isEmpty(), "Eating consumes the recovered egg");
        helper.assertValueEqual(player.getFoodData().getFoodLevel(), 11, "Recovered food still restores hunger");
        level.getServer().getPlayerList().remove(player);
        helper.succeed();
    }

    @GameTest(maxTicks = 140)
    public void icedWaterFreezesWithoutSlowingOrAddingStatusEffects(GameTestHelper helper) {
        floor(helper);
        var user = pig(helper, 1, 1);
        var movement = user.getAttributeValue(Attributes.MOVEMENT_SPEED);
        var empty = food("iced_water_i").finishUsingItem(helper.getLevel(), user);
        helper.assertTrue(empty.is(Items.GLASS_BOTTLE), "Iced water returns one empty bottle");
        helper.assertTrue(user.getActiveEffects().isEmpty(), "Temperature is not a visible potion status");
        helper.runAfterDelay(20, () -> {
            helper.assertTrue(user.getTicksFrozen() > 0, "Cold must increase genuine frozen ticks");
            helper.assertValueEqual(user.getAttributeValue(Attributes.MOVEMENT_SPEED), movement, "Cold drink must not slow movement");
            helper.assertTrue(user.getActiveEffects().isEmpty(), "Cold has no potion status or particles");
        });
        helper.runAfterDelay(110, () -> {
            helper.assertValueEqual(user.getTicksFrozen(), 0, "Tier I stops cooling after 60 ticks and thaws");
            helper.succeed();
        });
    }

    @GameTest
    public void onlyFrappesPreventIgnitionAndDirectLavaStillHurts(GameTestHelper helper) {
        floor(helper);
        var waterUser = pig(helper, 1, 1);
        food("iced_water_iii").finishUsingItem(helper.getLevel(), waterUser);
        waterUser.igniteForTicks(40);
        helper.assertTrue(waterUser.getRemainingFireTicks() > 0, "Ordinary cold drinks must allow ignition");

        var frappeUser = pig(helper, 3, 1);
        frappeUser.igniteForTicks(40);
        var frappe = food("berry_frappe");
        DrinkData.configure(frappe, 3, new ListTag());
        frappe.finishUsingItem(helper.getLevel(), frappeUser);
        helper.assertValueEqual(frappeUser.getRemainingFireTicks(), 0, "Frappe extinguishes existing fire");
        frappeUser.igniteForTicks(40);
        helper.assertValueEqual(frappeUser.getRemainingFireTicks(), 0, "Frappe prevents new ignition");
        float health = frappeUser.getHealth();
        frappeUser.hurtServer(helper.getLevel(), frappeUser.damageSources().lava(), 3);
        helper.assertTrue(frappeUser.getHealth() < health, "Anti-ignition must not block direct lava damage");
        helper.succeed();
    }

    @GameTest(maxTicks = 220)
    public void strongColdRespectsLeatherAndKeepsUnrelatedMovementModifiers(GameTestHelper helper) {
        floor(helper);
        var user = pig(helper, 1, 1);
        var protectedUser = pig(helper, 3, 1);
        protectedUser.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));
        var movementId = Identifier.parse("aste:fixture_speed");
        user.getAttribute(Attributes.MOVEMENT_SPEED).addTransientModifier(
                new AttributeModifier(movementId, 0.1, AttributeModifier.Operation.ADD_VALUE));
        double movement = user.getAttributeValue(Attributes.MOVEMENT_SPEED);
        float health = user.getHealth();
        food("iced_water_iii").finishUsingItem(helper.getLevel(), user);
        food("iced_water_iii").finishUsingItem(helper.getLevel(), protectedUser);
        helper.runAfterDelay(145, () -> {
            helper.assertValueEqual(user.getTicksFrozen(), user.getTicksRequiredToFreeze(), "Strong cold reaches vanilla freezing threshold");
            helper.assertValueEqual(protectedUser.getTicksFrozen(), 0, "Leather must still prevent freezing");
            helper.assertTrue(user.getAttribute(Attributes.MOVEMENT_SPEED).hasModifier(movementId), "Unrelated movement modifiers remain");
            helper.assertValueEqual(user.getAttributeValue(Attributes.MOVEMENT_SPEED), movement, "Cold adds no movement penalty");
        });
        helper.runAfterDelay(180, () -> {
            helper.assertTrue(user.getHealth() < health, "Strong cold eventually causes real freeze damage");
            helper.assertValueEqual(protectedUser.getHealth(), health, "Leather also prevents cold-drink freeze damage");
            helper.succeed();
        });
    }

    @GameTest(maxTicks = 60)
    public void coldDrinkDoesNotMultiplyPhysicalPowderSnowFreezing(GameTestHelper helper) {
        floor(helper);
        helper.setBlock(1, 1, 1, Blocks.POWDER_SNOW);
        helper.setBlock(3, 1, 1, Blocks.POWDER_SNOW);
        var iced = pig(helper, 1, 1);
        var natural = pig(helper, 3, 1);
        food("iced_water_iii").finishUsingItem(helper.getLevel(), iced);
        helper.runAfterDelay(30, () -> {
            helper.assertTrue(natural.getTicksFrozen() > 0, "Fixture must actually contact powder snow");
            helper.assertTrue(Math.abs(iced.getTicksFrozen() - natural.getTicksFrozen()) <= 1,
                    "Drinking inside real powder snow must keep its normal freeze rate");
            helper.succeed();
        });
    }

    @GameTest
    public void hotDrinksBlockFreezeDamageOnly(GameTestHelper helper) {
        floor(helper);
        var user = pig(helper, 1, 1);
        var remainder = food("berry_hot_drink").finishUsingItem(helper.getLevel(), user);
        helper.assertTrue(remainder.is(Items.GLASS_BOTTLE), "Hot drinks return one empty bottle");
        float health = user.getHealth();
        helper.assertFalse(user.hurtServer(helper.getLevel(), user.damageSources().freeze(), 3), "Warm drink must reject freeze damage");
        helper.assertValueEqual(user.getHealth(), health, "Frozen damage leaves health unchanged");
        helper.assertTrue(user.hurtServer(helper.getLevel(), user.damageSources().inFire(), 3), "Warm drink must allow direct fire damage");
        helper.assertTrue(user.getHealth() < health, "Fire still lowers health");
        helper.succeed();
    }

    @GameTest(maxTicks = 50)
    public void potionDeliveryDoesNotDoubleDrinkSplashOrLingeringContents(GameTestHelper helper) {
        floor(helper);
        var user = pig(helper, 1, 1);
        var neighbor = pig(helper, 2, 1);
        user.setHealth(5);
        neighbor.setHealth(5);
        var payloads = new ListTag();
        var healing = new ItemStack(Items.POTION);
        healing.set(DataComponents.POTION_CONTENTS, new PotionContents(Potions.HEALING));
        var speed = new ItemStack(Items.SPLASH_POTION);
        speed.set(DataComponents.POTION_CONTENTS, new PotionContents(Potions.SWIFTNESS));
        var poison = new ItemStack(Items.LINGERING_POTION);
        poison.set(DataComponents.POTION_CONTENTS, new PotionContents(Potions.POISON));
        for (var potion : new ItemStack[]{healing, speed, poison}) payloads.add(DrinkData.potionPayload(potion));
        var cocktail = food("cocktail_classic");
        DrinkData.configure(cocktail, 0, payloads);
        var remainder = cocktail.finishUsingItem(helper.getLevel(), user);
        helper.assertTrue(remainder.is(Items.GLASS_BOTTLE), "Mixed cocktail returns its one bottle");
        helper.assertValueEqual(user.getHealth(), 9.0F, "Normal healing applies exactly once to the drinker");
        helper.assertValueEqual(neighbor.getHealth(), 5.0F, "Normal potion must not splash onto neighbors");
        helper.assertTrue(user.hasEffect(MobEffects.SPEED), "Splash reaches the drinker through area resolution");
        helper.assertTrue(neighbor.hasEffect(MobEffects.SPEED), "Splash reaches a nearby mob");
        helper.assertFalse(user.hasEffect(MobEffects.POISON), "Lingering must not also be directly drunk");
        helper.assertValueEqual(helper.getEntities(EntityTypes.AREA_EFFECT_CLOUD).size(), 1, "Exactly one lingering cloud appears");
        helper.runAfterDelay(20, () -> {
            helper.assertTrue(user.hasEffect(MobEffects.POISON), "Lingering applies after its normal cloud wait");
            helper.succeed();
        });
    }

    @GameTest(maxTicks = 40)
    public void snackWindowsAndFullSaturationRewards(GameTestHelper helper) {
        var player=helper.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        player.getFoodData().setFoodLevel(10);
        player.getFoodData().setSaturation(0);
        food("macaron").finishUsingItem(helper.getLevel(),player);
        var water=PotionContents.createItemStack(Items.POTION,Potions.WATER);
        water.copy().finishUsingItem(helper.getLevel(),player);
        helper.assertValueEqual(player.getAbsorptionAmount(),4f,"Any vanilla drink triggers two shield hearts");
        helper.assertValueEqual(player.getEffect(MobEffects.ABSORPTION).getDuration(),800,"Macaron gives forty seconds");
        player.setAbsorptionAmount(0);
        water.copy().finishUsingItem(helper.getLevel(),player);
        helper.assertValueEqual(player.getAbsorptionAmount(),4f,"Repeated drinks replenish consumed shield hearts");
        for(int i=0;i<800;i++) FoodRuntime.tick(player);
        player.removeEffect(MobEffects.ABSORPTION);
        water.copy().finishUsingItem(helper.getLevel(),player);
        helper.assertFalse(player.hasEffect(MobEffects.ABSORPTION),"Expired snack window stops granting hearts");
        player.getFoodData().setFoodLevel(10);
        player.getFoodData().setSaturation(0);
        food("sauteed_kale").finishUsingItem(helper.getLevel(),player);
        water.copy().finishUsingItem(helper.getLevel(),player);
        helper.assertValueEqual(player.getEffect(MobEffects.ABSORPTION).getDuration(),6000,"Pickles gives five minutes");
        player.getFoodData().setFoodLevel(10);
        player.getFoodData().setSaturation(0);
        var burger=food("mooshroom_big_grand");
        BurgerRecipes.configure(burger,Items.ENCHANTED_GOLDEN_APPLE);
        burger.finishUsingItem(helper.getLevel(),player);
        helper.assertValueEqual(player.getFoodData().getSaturationLevel(),20f,"Meal reaches full saturation");
        helper.assertValueEqual(player.getEffect(MobEffects.ABSORPTION).getAmplifier(),4,"Enchanted burger earns Absorption V");
        helper.assertValueEqual(player.getEffect(MobEffects.ABSORPTION).getDuration(),24000,"Rare egg doubles the reward duration");
        helper.assertValueEqual(player.getAbsorptionAmount(),20f,"Ten hearts");
        water.copy().finishUsingItem(helper.getLevel(),player);
        helper.assertValueEqual(player.getEffect(MobEffects.ABSORPTION).getAmplifier(),4,"Snack reward preserves stronger shields");
        helper.getLevel().getServer().getPlayerList().remove(player);
        helper.succeed();
    }
    @GameTest(maxTicks = 30)
    public void dragonCountAndColoredPotionEffects(GameTestHelper helper) {
        var user=pig(helper,1,1);
        food("sandwich_dragon_egg_2").finishUsingItem(helper.getLevel(),user);
        helper.assertValueEqual(user.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE),1.0,"Dragon meal blocks ordinary knockback");
        helper.assertValueEqual(user.getAttributeValue(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE),1.0,"Dragon meal blocks explosion knockback");
        helper.assertFalse(user.hasEffect(MobEffects.SLOW_FALLING),"Dragon does not grant slow falling");
        user.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.LEVITATION,100));
        helper.assertTrue(user.hasEffect(MobEffects.LEVITATION),"Dragon meal allows levitation");
        for(int i=0;i<23999;i++) FoodRuntime.tick(user);
        helper.assertValueEqual(user.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE),1.0,"Two eggs last twenty minutes");
        FoodRuntime.tick(user);
        helper.assertValueEqual(user.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE),0.0,"Original resistance restored on expiration");
        var drink=food("cocktail_classic");
        var potions=new ListTag();
        potions.add(DrinkData.potionPayload(PotionContents.createItemStack(Items.POTION,Potions.SWIFTNESS)));
        DrinkData.configure(drink,1,potions);
        user.igniteForTicks(100);
        drink.finishUsingItem(helper.getLevel(),user);
        helper.assertValueEqual(user.getRemainingFireTicks(),0,"Every iced drink extinguishes immediately");
        helper.assertFalse(user.getEffect(MobEffects.HASTE).isVisible(),"Flavor particles hidden");
        helper.assertFalse(user.getEffect(MobEffects.SPEED).isVisible(),"Added potion particles hidden");
        helper.assertValueEqual(user.getEffect(MobEffects.HASTE).getAmplifier(),0,"Classic is Haste I");
        helper.assertFalse(user.hasEffect(MobEffects.LUCK),"Classic has no Luck");
        helper.succeed();
    }
}
