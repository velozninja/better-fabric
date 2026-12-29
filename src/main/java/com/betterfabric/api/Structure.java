package com.betterfabric.api;

import com.betterfabric.BetterFabric;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.structure.StructureSpawnOverride;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class Structure {
	private final String name;
	private final String namespace;
	private final List<String> biomes = new ArrayList<>();
	private final JsonObject options = new JsonObject();
	private final JsonObject spawnOverrides = new JsonObject();
	private String type;
	private GenerationStep.Decoration step = GenerationStep.Decoration.SURFACE_STRUCTURES;
	private TerrainAdjustment terrainAdaptation = TerrainAdjustment.NONE;
	private JsonObject placement;
	private int weight = 1;
	private boolean registered;

	public Structure(String name) {
		this(BetterFabric.MOD_ID, name);
	}

	public Structure(String namespace, String name) {
		this.namespace = Objects.requireNonNull(namespace, "Structure namespace cannot be null");
		this.name = Objects.requireNonNull(name, "Structure name cannot be null");
	}

	public Structure type(String type) {
		this.type = parseId(type, "structure type").toString();
		return this;
	}

	public Structure option(String key, String json) {
		Identifier id = parseId(key, "structure option");
		options.add(id.toString(), parseValue(json, "Structure option"));
		return this;
	}

	public Structure optionsJson(String json) {
		JsonObject parsed = parseObject(json, "Structure options");
		parsed.entrySet().forEach(entry -> options.add(entry.getKey(), entry.getValue()));
		return this;
	}

	public Structure settingsJson(String json) {
		JsonObject settings = parseObject(json, "Structure settings");
		if (settings.has("type")) {
			type(settings.get("type").getAsString());
			settings.remove("type");
		}
		if (settings.has("biomes")) {
			options.add("biomes", settings.remove("biomes"));
		}
		if (settings.has("step")) {
			step = enumValue(GenerationStep.Decoration.values(), settings.remove("step").getAsString(),
					"structure generation step");
		}
		if (settings.has("terrain_adaptation")) {
			terrainAdaptation = enumValue(TerrainAdjustment.values(),
					settings.remove("terrain_adaptation").getAsString(), "terrain adaptation");
		}
		if (settings.has("spawn_overrides")) {
			JsonObject overrides = settings.remove("spawn_overrides").getAsJsonObject();
			overrides.entrySet().forEach(entry -> spawnOverrides.add(entry.getKey(), entry.getValue()));
		}
		optionsJson(settings.toString());
		return this;
	}

	public Structure generationStep(GenerationStep.Decoration step) {
		this.step = Objects.requireNonNull(step, "Structure generation step cannot be null");
		return this;
	}

	public Structure terrainAdaptation(TerrainAdjustment adjustment) {
		this.terrainAdaptation = Objects.requireNonNull(adjustment, "Terrain adjustment cannot be null");
		return this;
	}

	public Structure biomes(String... biomeIds) {
		Objects.requireNonNull(biomeIds, "Biome identifiers cannot be null");
		for (String biomeId : biomeIds) {
			String parsed = parseId(biomeId, "biome").toString();
			if (!biomes.contains(parsed)) {
				biomes.add(parsed);
			}
		}
		return this;
	}

	@SafeVarargs
	public final Structure biomes(ResourceKey<net.minecraft.world.level.biome.Biome>... biomeKeys) {
		Objects.requireNonNull(biomeKeys, "Biome keys cannot be null");
		for (ResourceKey<net.minecraft.world.level.biome.Biome> biomeKey : biomeKeys) {
			Objects.requireNonNull(biomeKey, "Biome key cannot be null");
			String id = biomeKey.identifier().toString();
			if (!biomes.contains(id)) {
				biomes.add(id);
			}
		}
		return this;
	}

	public Structure jigsaw(String startPool, int size, int maxDistanceFromCenter, String heightmap) {
		if (size < 0 || maxDistanceFromCenter < 1) {
			throw new IllegalArgumentException("Jigsaw size cannot be negative and max distance must be positive");
		}
		type("minecraft:jigsaw");
		option("start_pool", quote(parseId(startPool, "jigsaw start pool").toString()));
		option("size", Integer.toString(size));
		option("max_distance_from_center", Integer.toString(maxDistanceFromCenter));
		option("project_start_to_heightmap", quote(heightmap));
		return this;
	}

	public Structure startHeight(int absoluteY) {
		JsonObject height = new JsonObject();
		height.addProperty("absolute", absoluteY);
		options.add("start_height", height);
		return this;
	}

	public Structure useExpansionHack() {
		options.addProperty("use_expansion_hack", true);
		return this;
	}

	public Structure spawnOverride(MobCategory category, StructureSpawnOverride.BoundingBoxType box,
			String entityId, int weight, int minCount, int maxCount) {
		Objects.requireNonNull(category, "Spawn category cannot be null");
		Objects.requireNonNull(box, "Spawn bounding-box type cannot be null");
		if (weight < 1 || minCount < 1 || maxCount < minCount) {
			throw new IllegalArgumentException("Spawn weight and counts must be positive, with max count >= min count");
		}
		JsonObject override = new JsonObject();
		override.addProperty("bounding_box", box.getSerializedName());
		JsonArray spawns = new JsonArray();
		JsonObject spawn = new JsonObject();
		spawn.addProperty("type", parseId(entityId, "spawn entity").toString());
		spawn.addProperty("weight", weight);
		if (minCount == maxCount) {
			spawn.addProperty("count", minCount);
		} else {
			JsonObject count = new JsonObject();
			count.addProperty("type", "minecraft:uniform");
			count.addProperty("min_inclusive", minCount);
			count.addProperty("max_inclusive", maxCount);
			spawn.add("count", count);
		}
		spawns.add(spawn);
		override.add("spawns", spawns);
		spawnOverrides.add(category.getName(), override);
		return this;
	}

	public Structure structureSet(int weight, String placementJson) {
		if (weight < 1) {
			throw new IllegalArgumentException("Structure set weight must be positive");
		}
		this.weight = weight;
		this.placement = parseObject(placementJson, "Structure placement");
		return this;
	}

	public Structure randomSpread(int spacing, int separation, int salt) {
		if (spacing < 1 || separation < 0 || separation >= spacing) {
			throw new IllegalArgumentException("Random spread spacing must be positive and greater than separation");
		}
		JsonObject randomSpread = new JsonObject();
		randomSpread.addProperty("type", "minecraft:random_spread");
		randomSpread.addProperty("spacing", spacing);
		randomSpread.addProperty("separation", separation);
		randomSpread.addProperty("salt", salt);
		return structureSet(weight, randomSpread.toString());
	}

	public Structure concentricRings(int count, int distance, int spread) {
		if (count < 1 || distance < 1 || spread < 1) {
			throw new IllegalArgumentException("Concentric ring count, distance, and spread must be positive");
		}
		JsonObject concentric = new JsonObject();
		concentric.addProperty("type", "minecraft:concentric_rings");
		concentric.addProperty("count", count);
		concentric.addProperty("distance", distance);
		concentric.addProperty("spread", spread);
		JsonArray preferredBiomes = new JsonArray();
		if (biomes.isEmpty()) {
			preferredBiomes.add("minecraft:plains");
		} else {
			biomes.forEach(preferredBiomes::add);
		}
		concentric.add("preferred_biomes", preferredBiomes);
		return structureSet(weight, concentric.toString());
	}

	public Structure weight(int weight) {
		if (weight < 1) {
			throw new IllegalArgumentException("Structure set weight must be positive");
		}
		this.weight = weight;
		return this;
	}

	public ResourceKey<net.minecraft.world.level.levelgen.structure.Structure> register() {
		if (!registered) {
			if (type == null) {
				throw new IllegalStateException("Structure '" + name + "' needs a type before registration");
			}
			if (biomes.isEmpty() && !options.has("biomes")) {
				throw new IllegalStateException("Structure '" + name
						+ "' needs allowed biomes in settings or through biomes()");
			}
			JsonObject structure = options.deepCopy();
			structure.addProperty("type", type);
			if (!biomes.isEmpty()) {
				String biomeTag = namespace + ":has_structure/" + name;
				structure.addProperty("biomes", "#" + biomeTag);
				JsonObject tag = new JsonObject();
				tag.addProperty("replace", false);
				JsonArray values = new JsonArray();
				biomes.forEach(values::add);
				tag.add("values", values);
				DataGen.data(namespace, "tags/worldgen/biome/has_structure/" + name, tag.toString());
			}
			structure.add("spawn_overrides", spawnOverrides.deepCopy());
			structure.addProperty("step", step.getSerializedName());
			structure.addProperty("terrain_adaptation", terrainAdaptation.getSerializedName());
			DataGen.data(namespace, "worldgen/structure/" + name, structure.toString());
			if (placement != null) {
				JsonObject structureSet = new JsonObject();
				JsonArray structures = new JsonArray();
				JsonObject entry = new JsonObject();
				entry.addProperty("structure", namespace + ":" + name);
				entry.addProperty("weight", weight);
				structures.add(entry);
				structureSet.add("structures", structures);
				structureSet.add("placement", placement.deepCopy());
				DataGen.data(namespace, "worldgen/structure_set/" + name, structureSet.toString());
			}
			registered = true;
		}
		return ResourceKey.create(Registries.STRUCTURE, Identifier.fromNamespaceAndPath(namespace, name));
	}

	Identifier id() {
		return Identifier.fromNamespaceAndPath(namespace, name);
	}

	private static Identifier parseId(String value, String label) {
		Identifier id = Identifier.tryParse(Objects.requireNonNull(value, label + " cannot be null"));
		if (id == null) {
			throw new IllegalArgumentException("Invalid " + label + " identifier: " + value);
		}
		return id;
	}

	private static String quote(String value) {
		return new com.google.gson.JsonPrimitive(value).toString();
	}

	private static JsonElement parseValue(String json, String label) {
		Objects.requireNonNull(json, label + " JSON cannot be null");
		try {
			return JsonParser.parseString(json);
		} catch (RuntimeException exception) {
			throw new IllegalArgumentException(label + " must be valid JSON", exception);
		}
	}

	private static JsonObject parseObject(String json, String label) {
		JsonElement parsed = parseValue(json, label);
		if (!parsed.isJsonObject()) {
			throw new IllegalArgumentException(label + " must be a JSON object");
		}
		return parsed.getAsJsonObject();
	}

	private static <T extends Enum<T>> T enumValue(T[] values, String name, String label) {
		for (T value : values) {
			if (value.name().equalsIgnoreCase(name) || value.toString().equalsIgnoreCase(name)) {
				return value;
			}
		}
		throw new IllegalArgumentException("Unknown " + label + ": " + name);
	}
}
