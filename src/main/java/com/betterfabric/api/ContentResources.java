package com.betterfabric.api;

import com.google.gson.JsonObject;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import net.minecraft.resources.Identifier;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ContentResources {
	private record ResourceKey(Identifier id, boolean dataPack) {
	}

	private static final Map<ResourceKey, GeneratedResource> RESOURCES = new LinkedHashMap<>();

	private ContentResources() {
	}

	static void add(Identifier id, String json) {
		RESOURCES.put(new ResourceKey(id, false), new GeneratedResource(id, json, false));
	}

	static void addData(Identifier id, String json) {
		RESOURCES.put(new ResourceKey(id, true), new GeneratedResource(id, json, true));
	}

	static void addCustom(Identifier id, String json, boolean dataPack) {
		JsonElement parsed = JsonParser.parseString(json);
		if (!parsed.isJsonObject()) {
			throw new IllegalArgumentException("Generated Minecraft JSON resources must have an object at the root");
		}
		if (dataPack) {
			addData(id, json);
		} else {
			add(id, json);
		}
	}

	static void addLanguage(Identifier id, String key, String value) {
		ResourceKey resourceKey = new ResourceKey(id, false);
		GeneratedResource existing = RESOURCES.get(resourceKey);
		JsonObject language = existing == null
				? new JsonObject()
				: JsonParser.parseString(existing.json()).getAsJsonObject();
		language.addProperty(key, value);
		add(id, language.toString());
	}

	public static List<GeneratedResource> all() {
		return List.copyOf(RESOURCES.values());
	}

	static void addItem(Identifier id, Identifier texture, String parent) {
		String modelId = id.getNamespace() + ":item/" + id.getPath();
		add(Identifier.fromNamespaceAndPath(id.getNamespace(), "items/" + id.getPath()),
				"{\"model\":{\"type\":\"minecraft:model\",\"model\":\"" + modelId + "\"}}");
		add(Identifier.fromNamespaceAndPath(id.getNamespace(), "models/item/" + id.getPath()),
				"{\"parent\":\"" + (parent == null ? "minecraft:item/generated" : parent)
						+ "\",\"textures\":{\"layer0\":\"" + texture + "\"}}");
	}

	static void addBlock(Identifier id, Identifier texture) {
		String modelId = id.getNamespace() + ":block/" + id.getPath();
		add(Identifier.fromNamespaceAndPath(id.getNamespace(), "blockstates/" + id.getPath()),
				"{\"variants\":{\"\":{\"model\":\"" + modelId + "\"}}}");
		add(Identifier.fromNamespaceAndPath(id.getNamespace(), "models/block/" + id.getPath()),
				"{\"parent\":\"minecraft:block/cube_all\",\"textures\":{\"all\":\"" + texture + "\"}}");
		add(Identifier.fromNamespaceAndPath(id.getNamespace(), "items/" + id.getPath()),
				"{\"model\":{\"type\":\"minecraft:model\",\"model\":\"" + id.getNamespace() + ":item/" + id.getPath() + "\"}}");
		add(Identifier.fromNamespaceAndPath(id.getNamespace(), "models/item/" + id.getPath()),
				"{\"parent\":\"" + modelId + "\"}");
		addData(Identifier.fromNamespaceAndPath(id.getNamespace(), "loot_table/blocks/" + id.getPath()),
				"{\"type\":\"minecraft:block\",\"pools\":[{\"rolls\":1.0,\"entries\":[{\"type\":\"minecraft:item\",\"name\":\""
						+ id + "\"}],\"conditions\":[{\"condition\":\"minecraft:survives_explosion\"}]}]}");
	}
}
