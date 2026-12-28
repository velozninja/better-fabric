package com.betterfabric.api;

import com.betterfabric.BetterFabric;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.LinkedHashMap;
import java.util.Map;

public final class Block {
	private final String name;
	private final String namespace;
	private Identifier texture;
	private float hardness = 1.5f;
	private float resistance = 6.0f;
	private boolean requiresTool;
	private String lootTableJson;
	private net.minecraft.world.level.block.Block registeredBlock;
	private net.minecraft.world.item.BlockItem registeredBlockItem;
	private final Map<String, String> customResources = new LinkedHashMap<>();

	public Block(String name) {
		this(BetterFabric.MOD_ID, name);
	}

	public Block(String namespace, String name) {
		this.namespace = namespace;
		this.name = name;
		this.texture = Identifier.fromNamespaceAndPath(namespace, "block/" + name);
	}

	public Block texture(String texture) {
		Identifier parsed = Identifier.tryParse(texture);
		if (parsed == null) {
			throw new IllegalArgumentException("Invalid texture identifier: " + texture);
		}
		this.texture = parsed;
		return this;
	}

	public Block strength(float hardness, float resistance) {
		if (hardness < 0 || resistance < 0) {
			throw new IllegalArgumentException("Block hardness and resistance cannot be negative");
		}
		this.hardness = hardness;
		this.resistance = resistance;
		return this;
	}

	public Block requiresTool() {
		this.requiresTool = true;
		return this;
	}

	public Block resource(String path, String json) {
		customResources.put(path, json);
		return this;
	}

	public Block lootTableJson(String json) {
		this.lootTableJson = json;
		return this;
	}

	public Block register() {
		if (registeredBlock != null) {
			return this;
		}
		Identifier id = Identifier.fromNamespaceAndPath(namespace, name);
		ResourceKey<net.minecraft.world.level.block.Block> blockKey = ResourceKey.create(Registries.BLOCK, id);
		BlockBehaviour.Properties properties = BlockBehaviour.Properties.of()
				.setId(blockKey)
				.strength(hardness, resistance);
		if (requiresTool) {
			properties.requiresCorrectToolForDrops();
		}
		net.minecraft.world.level.block.Block block = new net.minecraft.world.level.block.Block(properties);
		Registry.register(BuiltInRegistries.BLOCK, id, block);
		ResourceKey<net.minecraft.world.item.Item> itemKey = ResourceKey.create(Registries.ITEM, id);
		net.minecraft.world.item.BlockItem blockItem = new net.minecraft.world.item.BlockItem(
				block, new net.minecraft.world.item.Item.Properties().setId(itemKey));
		Registry.register(BuiltInRegistries.ITEM, id, blockItem);
		registeredBlock = block;
		registeredBlockItem = blockItem;
		ContentResources.addBlock(id, texture);
		if (lootTableJson != null) {
			ContentResources.addData(
					Identifier.fromNamespaceAndPath(namespace, "loot_table/blocks/" + name),
					lootTableJson);
		}
		customResources.forEach((path, json) ->
				ContentResources.add(Identifier.fromNamespaceAndPath(namespace, path), json));
		return this;
	}

	public net.minecraft.world.level.block.Block get() {
		if (registeredBlock == null) {
			throw new IllegalStateException("Block '" + name + "' has not been registered yet");
		}
		return registeredBlock;
	}

	public net.minecraft.world.item.BlockItem item() {
		if (registeredBlockItem == null) {
			throw new IllegalStateException("Block '" + name + "' has not been registered yet");
		}
		return registeredBlockItem;
	}
}
