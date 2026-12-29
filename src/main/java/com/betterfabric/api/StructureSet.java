package com.betterfabric.api;

import com.betterfabric.BetterFabric;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class StructureSet {
	private final String name;
	private final String namespace;
	private final List<JsonObject> structures = new ArrayList<>();
	private JsonObject placement;
	private boolean registered;

	public StructureSet(String name) {
		this(BetterFabric.MOD_ID, name);
	}

	public StructureSet(String namespace, String name) {
		this.namespace = Objects.requireNonNull(namespace, "Structure set namespace cannot be null");
		this.name = Objects.requireNonNull(name, "Structure set name cannot be null");
	}

	public StructureSet add(Structure structure, int weight) {
		Objects.requireNonNull(structure, "Structure cannot be null");
		if (weight < 1) {
			throw new IllegalArgumentException("Structure set weight must be positive");
		}
		JsonObject entry = new JsonObject();
		structure.register();
		entry.addProperty("structure", structure.id().toString());
		entry.addProperty("weight", weight);
		structures.add(entry);
		return this;
	}

	public StructureSet randomSpread(int spacing, int separation, int salt) {
		if (spacing < 1 || separation < 0 || separation >= spacing) {
			throw new IllegalArgumentException("Random spread spacing must be positive and greater than separation");
		}
		JsonObject randomSpread = new JsonObject();
		randomSpread.addProperty("type", "minecraft:random_spread");
		randomSpread.addProperty("spacing", spacing);
		randomSpread.addProperty("separation", separation);
		randomSpread.addProperty("salt", salt);
		placement = randomSpread;
		return this;
	}

	public StructureSet concentricRings(int count, int distance, int spread, String... preferredBiomes) {
		if (count < 1 || distance < 1 || spread < 1) {
			throw new IllegalArgumentException("Concentric ring count, distance, and spread must be positive");
		}
		JsonObject concentric = new JsonObject();
		concentric.addProperty("type", "minecraft:concentric_rings");
		concentric.addProperty("count", count);
		concentric.addProperty("distance", distance);
		concentric.addProperty("spread", spread);
		JsonArray biomes = new JsonArray();
		for (String biome : Objects.requireNonNull(preferredBiomes, "Preferred biomes cannot be null")) {
			Identifier id = Identifier.tryParse(Objects.requireNonNull(biome, "Biome identifier cannot be null"));
			if (id == null) {
				throw new IllegalArgumentException("Invalid preferred biome identifier: " + biome);
			}
			biomes.add(id.toString());
		}
		if (biomes.isEmpty()) {
			throw new IllegalArgumentException("Concentric ring placement needs at least one preferred biome");
		}
		concentric.add("preferred_biomes", biomes);
		placement = concentric;
		return this;
	}

	public StructureSet placementJson(String json) {
		Objects.requireNonNull(json, "Structure placement JSON cannot be null");
		try {
			JsonElement parsed = JsonParser.parseString(json);
			if (!parsed.isJsonObject()) {
				throw new IllegalArgumentException("Structure placement must be a JSON object");
			}
			placement = parsed.getAsJsonObject();
		} catch (RuntimeException exception) {
			throw new IllegalArgumentException("Structure placement must be a valid JSON object", exception);
		}
		return this;
	}

	public ResourceKey<net.minecraft.world.level.levelgen.structure.StructureSet> register() {
		if (!registered) {
			if (structures.isEmpty()) {
				throw new IllegalStateException("Structure set '" + name + "' needs at least one structure");
			}
			if (placement == null) {
				throw new IllegalStateException("Structure set '" + name + "' needs a placement");
			}
			JsonObject structureSet = new JsonObject();
			JsonArray entries = new JsonArray();
			structures.forEach(entry -> entries.add(entry.deepCopy()));
			structureSet.add("structures", entries);
			structureSet.add("placement", placement.deepCopy());
			DataGen.data(namespace, "worldgen/structure_set/" + name, structureSet.toString());
			registered = true;
		}
		return ResourceKey.create(Registries.STRUCTURE_SET, Identifier.fromNamespaceAndPath(namespace, name));
	}
}
