package com.betterfabric.api;

import com.betterfabric.BetterFabric;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.level.storage.loot.providers.number.floats.ResolvableFloat;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public final class Item {
	private final String name;
	private final String namespace;
	private Identifier texture;
	private int maxCount = 64;
	private int durability;
	private boolean fireproof;
	private Rarity rarity = Rarity.COMMON;
	private int foodNutrition = -1;
	private float foodSaturation;
	private boolean alwaysEdible;
	private float consumeSeconds = 1.6f;
	private ItemUseAnimation foodAnimation = ItemUseAnimation.EAT;
	private int fuelTicks;
	private ToolType toolType;
	private ToolMaterial toolMaterial;
	private float toolAttackDamage;
	private float toolAttackSpeed;
	private String modelParent;
	private net.minecraft.world.item.Item registeredItem;
	private final Map<String, String> customResources = new LinkedHashMap<>();

	public Item(String name) {
		this(BetterFabric.MOD_ID, name);
	}

	public Item(String namespace, String name) {
		this.namespace = namespace;
		this.name = name;
		this.texture = Identifier.fromNamespaceAndPath(namespace, "item/" + name);
	}

	public Item texture(String texture) {
		Identifier parsed = Identifier.tryParse(texture);
		if (parsed == null) {
			throw new IllegalArgumentException("Invalid texture identifier: " + texture);
		}
		this.texture = parsed;
		return this;
	}

	public Item maxCount(int count) {
		if (count < 1 || count > 99) {
			throw new IllegalArgumentException("Item stack size must be between 1 and 99");
		}
		this.maxCount = count;
		this.durability = 0;
		return this;
	}

	public Item durability(int durability) {
		if (durability < 1) {
			throw new IllegalArgumentException("Item durability must be positive");
		}
		this.durability = durability;
		this.maxCount = 1;
		return this;
	}

	public Item fireproof() {
		this.fireproof = true;
		return this;
	}

	public Item rarity(Rarity rarity) {
		this.rarity = rarity;
		return this;
	}

	public Item food(int nutrition, float saturation) {
		if (nutrition < 0 || saturation < 0 || !Float.isFinite(saturation)) {
			throw new IllegalArgumentException("Food nutrition and saturation must be non-negative");
		}
		this.foodNutrition = nutrition;
		this.foodSaturation = saturation;
		return this;
	}

	public Item alwaysEdible() {
		this.alwaysEdible = true;
		return this;
	}

	public Item consumeSeconds(float seconds) {
		if (seconds <= 0 || !Float.isFinite(seconds)) {
			throw new IllegalArgumentException("Food consume time must be a positive number of seconds");
		}
		this.consumeSeconds = seconds;
		return this;
	}

	public Item drinkAnimation() {
		this.foodAnimation = ItemUseAnimation.DRINK;
		return this;
	}

	public Item fuel(int burnTicks) {
		if (burnTicks < 1) {
			throw new IllegalArgumentException("Fuel burn time must be positive");
		}
		this.fuelTicks = burnTicks;
		return this;
	}

	public Item tool(ToolType type, ToolMaterial material, float attackDamage, float attackSpeed) {
		Objects.requireNonNull(type, "Tool type cannot be null");
		Objects.requireNonNull(material, "Tool material cannot be null");
		if (!Float.isFinite(attackDamage) || !Float.isFinite(attackSpeed)) {
			throw new IllegalArgumentException("Tool damage and speed must be finite numbers");
		}
		this.toolType = type;
		this.toolMaterial = material;
		this.toolAttackDamage = attackDamage;
		this.toolAttackSpeed = attackSpeed;
		this.modelParent = "minecraft:item/handheld";
		this.maxCount = 1;
		this.durability = material.durability();
		return this;
	}

	public Item modelParent(String modelParent) {
		Identifier parsed = Identifier.tryParse(modelParent);
		if (parsed == null) {
			throw new IllegalArgumentException("Invalid model parent identifier: " + modelParent);
		}
		this.modelParent = parsed.toString();
		return this;
	}

	public Item resource(String path, String json) {
		customResources.put(path, json);
		return this;
	}

	public Item register() {
		if (registeredItem != null) {
			return this;
		}
		Identifier id = Identifier.fromNamespaceAndPath(namespace, name);
		ResourceKey<net.minecraft.world.item.Item> key = ResourceKey.create(Registries.ITEM, id);
		net.minecraft.world.item.Item.Properties properties = new net.minecraft.world.item.Item.Properties().setId(key);
		if (durability > 0) {
			properties.durability(durability);
		} else {
			properties.stacksTo(maxCount);
		}
		properties.rarity(rarity);
		if (fireproof) {
			properties.fireResistant();
		}
		if (toolType != null) {
			switch (toolType) {
				case PICKAXE -> properties.pickaxe(toolMaterial, toolAttackDamage, toolAttackSpeed);
				case AXE -> properties.axe(toolMaterial, toolAttackDamage, toolAttackSpeed);
				case SHOVEL -> properties.shovel(toolMaterial, toolAttackDamage, toolAttackSpeed);
				case HOE -> properties.hoe(toolMaterial, toolAttackDamage, toolAttackSpeed);
				case SWORD -> properties.sword(toolMaterial, toolAttackDamage, toolAttackSpeed);
			}
		}
		if (foodNutrition >= 0) {
			FoodProperties food = new FoodProperties(foodNutrition, foodSaturation, alwaysEdible);
			Consumable.Builder consumable = foodAnimation == ItemUseAnimation.DRINK
					? Consumables.defaultDrink()
					: Consumables.defaultFood();
			properties.food(food, consumable.consumeSeconds(consumeSeconds).animation(foodAnimation).build());
		}
		if (fuelTicks > 0) {
			properties.component(DataComponents.COOKING_FUEL, new CookingFuel(
					new ResolvableInt.Constant(fuelTicks),
					new ResolvableFloat.Constant(1.0f)));
		}
		net.minecraft.world.item.Item item = new net.minecraft.world.item.Item(properties);
		Registry.register(BuiltInRegistries.ITEM, id, item);
		registeredItem = item;
		ContentResources.addItem(id, texture, modelParent);
		customResources.forEach((path, json) ->
				ContentResources.add(Identifier.fromNamespaceAndPath(namespace, path), json));
		return this;
	}

	public net.minecraft.world.item.Item get() {
		if (registeredItem == null) {
			throw new IllegalStateException("Item '" + name + "' has not been registered yet");
		}
		return registeredItem;
	}
}
