package com.betterfabric.api;

import com.betterfabric.BetterFabric;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;

import java.util.Objects;

public final class Mob {
	private final String name;
	private final String namespace;
	private final EntityType.EntityFactory<? extends net.minecraft.world.entity.Mob> factory;
	private MobCategory category = MobCategory.CREATURE;
	private AttributeSupplier.Builder attributes;
	private float width = 0.6f;
	private float height = 1.8f;
	private boolean fireImmune;
	private int clientTrackingRange = 5;
	private int updateInterval = 3;
	private EntityType<? extends net.minecraft.world.entity.Mob> registeredType;

	public Mob(String name, EntityType.EntityFactory<? extends net.minecraft.world.entity.Mob> factory) {
		this(BetterFabric.MOD_ID, name, factory);
	}

	public Mob(String namespace, String name,
			EntityType.EntityFactory<? extends net.minecraft.world.entity.Mob> factory) {
		this.namespace = Objects.requireNonNull(namespace, "Mob namespace cannot be null");
		this.name = Objects.requireNonNull(name, "Mob name cannot be null");
		this.factory = Objects.requireNonNull(factory, "Mob factory cannot be null");
	}

	public Mob category(MobCategory category) {
		this.category = Objects.requireNonNull(category, "Mob category cannot be null");
		return this;
	}

	public Mob attributes(AttributeSupplier.Builder attributes) {
		this.attributes = Objects.requireNonNull(attributes, "Mob attributes cannot be null");
		return this;
	}

	public Mob dimensions(float width, float height) {
		if (!Float.isFinite(width) || !Float.isFinite(height) || width <= 0 || height <= 0) {
			throw new IllegalArgumentException("Mob dimensions must be positive finite numbers");
		}
		this.width = width;
		this.height = height;
		return this;
	}

	public Mob fireImmune() {
		this.fireImmune = true;
		return this;
	}

	public Mob clientTrackingRange(int chunks) {
		if (chunks < 1) {
			throw new IllegalArgumentException("Mob client tracking range must be positive");
		}
		this.clientTrackingRange = chunks;
		return this;
	}

	public Mob updateInterval(int ticks) {
		if (ticks < 1) {
			throw new IllegalArgumentException("Mob update interval must be positive");
		}
		this.updateInterval = ticks;
		return this;
	}

	public Mob register() {
		if (registeredType != null) {
			return this;
		}
		if (attributes == null) {
			throw new IllegalStateException("Mob '" + name + "' needs default attributes before registration");
		}
		Identifier id = Identifier.fromNamespaceAndPath(namespace, name);
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, id);
		EntityType<? extends net.minecraft.world.entity.Mob> entityType =
				buildEntityType(factory, category, width, height, clientTrackingRange, updateInterval,
						fireImmune, key);
		Registry.register(BuiltInRegistries.ENTITY_TYPE, id, entityType);
		FabricDefaultAttributeRegistry.register(entityType, attributes);
		registeredType = entityType;
		return this;
	}

	private static <T extends net.minecraft.world.entity.Mob> EntityType<T> buildEntityType(
			EntityType.EntityFactory<T> factory, MobCategory category, float width, float height,
			int clientTrackingRange, int updateInterval, boolean fireImmune, ResourceKey<EntityType<?>> key) {
		EntityType.Builder<T> builder = EntityType.Builder.of(factory, category)
				.sized(width, height)
				.clientTrackingRange(clientTrackingRange)
				.updateInterval(updateInterval);
		if (fireImmune) {
			builder.fireImmune();
		}
		return builder.build(key);
	}

	public EntityType<? extends net.minecraft.world.entity.Mob> get() {
		if (registeredType == null) {
			throw new IllegalStateException("Mob '" + name + "' has not been registered yet");
		}
		return registeredType;
	}
}
