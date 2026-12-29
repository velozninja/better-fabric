package com.betterfabric.api;

import com.betterfabric.BetterFabric;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.biome.Biome.TemperatureModifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class Biome {
	private final String name;
	private final String namespace;
	private final JsonObject effects = new JsonObject();
	private final JsonObject attributes = new JsonObject();
	private final JsonObject spawnsByCategory = new JsonObject();
	private final JsonObject spawnCosts = new JsonObject();
	private JsonArray carvers = new JsonArray();
	private final List<JsonArray> features = new ArrayList<>();
	private boolean hasPrecipitation = true;
	private float temperature = 0.8f;
	private float downfall = 0.4f;
	private TemperatureModifier temperatureModifier = TemperatureModifier.NONE;
	private boolean registered;

	public Biome(String name) {
		this(BetterFabric.MOD_ID, name);
	}

	public Biome(String namespace, String name) {
		this.namespace = Objects.requireNonNull(namespace, "Biome namespace cannot be null");
		this.name = Objects.requireNonNull(name, "Biome name cannot be null");
		effects.addProperty("water_color", "#3f76e4");
		for (int i = 0; i < GenerationStep.Decoration.values().length; i++) {
			features.add(new JsonArray());
		}
	}

	public Biome precipitation(boolean hasPrecipitation) {
		this.hasPrecipitation = hasPrecipitation;
		return this;
	}

	public Biome climate(float temperature, float downfall) {
		if (!Float.isFinite(temperature) || !Float.isFinite(downfall)
				|| temperature < -2.0f || temperature > 2.0f || downfall < 0.0f || downfall > 1.0f) {
			throw new IllegalArgumentException("Biome temperature must be between -2 and 2, and downfall between 0 and 1");
		}
		this.temperature = temperature;
		this.downfall = downfall;
		return this;
	}

	public Biome temperatureModifier(TemperatureModifier modifier) {
		this.temperatureModifier = Objects.requireNonNull(modifier, "Temperature modifier cannot be null");
		return this;
	}

	public Biome creatureSpawnProbability(float probability) {
		if (!Float.isFinite(probability) || probability < 0 || probability > 1) {
			throw new IllegalArgumentException("Creature spawn probability must be between 0 and 1");
		}
		attributes.addProperty("minecraft:gameplay/creature_world_gen_spawn_probability", probability);
		return this;
	}

	public Biome pillagerPatrols(boolean canSpawn) {
		attributes.addProperty("minecraft:gameplay/can_pillager_patrol_spawn", canSpawn);
		return this;
	}

	public Biome snowGolemMelts(boolean melts) {
		attributes.addProperty("minecraft:gameplay/snow_golem_melts", melts);
		return this;
	}

	public Biome increasedFireBurnout(boolean enabled) {
		attributes.addProperty("minecraft:gameplay/increased_fire_burnout", enabled);
		return this;
	}

	public Biome waterColor(int color) {
		effects.addProperty("water_color", color(color));
		return this;
	}

	public Biome waterColor(String hex) {
		effects.addProperty("water_color", color(hex));
		return this;
	}

	public Biome foliageColor(int color) {
		effects.addProperty("foliage_color", color(color));
		return this;
	}

	public Biome foliageColor(String hex) {
		effects.addProperty("foliage_color", color(hex));
		return this;
	}

	public Biome dryFoliageColor(int color) {
		effects.addProperty("dry_foliage_color", color(color));
		return this;
	}

	public Biome dryFoliageColor(String hex) {
		effects.addProperty("dry_foliage_color", color(hex));
		return this;
	}

	public Biome grassColor(int color) {
		effects.addProperty("grass_color", color(color));
		effects.remove("grass_color_modifier");
		return this;
	}

	public Biome grassColor(String hex) {
		effects.addProperty("grass_color", color(hex));
		effects.remove("grass_color_modifier");
		return this;
	}

	public Biome grassColorModifier(String modifier) {
		if (!List.of("none", "dark_forest", "swamp").contains(modifier)) {
			throw new IllegalArgumentException("Unknown grass color modifier: " + modifier);
		}
		effects.addProperty("grass_color_modifier", modifier);
		effects.remove("grass_color");
		return this;
	}

	public Biome effects(int fogColor, int waterColor, int waterFogColor, int skyColor) {
		waterColor(waterColor);
		fogColor(fogColor);
		waterFogColor(waterFogColor);
		skyColor(skyColor);
		return this;
	}

	public Biome effects(String fogColor, String waterColor, String waterFogColor, String skyColor) {
		waterColor(waterColor);
		fogColor(fogColor);
		waterFogColor(waterFogColor);
		skyColor(skyColor);
		return this;
	}

	public Biome skyColor(int color) {
		attributes.addProperty("minecraft:visual/sky_color", color(color));
		return this;
	}

	public Biome skyColor(String hex) {
		attributes.addProperty("minecraft:visual/sky_color", color(hex));
		return this;
	}

	public Biome fogColor(int color) {
		attributes.addProperty("minecraft:visual/fog_color", color(color));
		return this;
	}

	public Biome fogColor(String hex) {
		attributes.addProperty("minecraft:visual/fog_color", color(hex));
		return this;
	}

	public Biome waterFogColor(int color) {
		attributes.addProperty("minecraft:visual/water_fog_color", color(color));
		return this;
	}

	public Biome waterFogColor(String hex) {
		attributes.addProperty("minecraft:visual/water_fog_color", color(hex));
		return this;
	}

	public Biome waterFogEndDistance(float distance) {
		if (!Float.isFinite(distance) || distance < 0) {
			throw new IllegalArgumentException("Water fog end distance must be a non-negative finite number");
		}
		attributes.addProperty("minecraft:visual/water_fog_end_distance", distance);
		return this;
	}

	public Biome backgroundMusic(String sound, int minDelay, int maxDelay) {
		if (minDelay < 0 || maxDelay < minDelay) {
			throw new IllegalArgumentException("Music delays must be non-negative and max delay must be >= min delay");
		}
		Identifier id = parseId(sound, "background music sound");
		JsonObject music = new JsonObject();
		music.addProperty("sound", id.toString());
		music.addProperty("min_delay", minDelay);
		music.addProperty("max_delay", maxDelay);
		JsonObject value = new JsonObject();
		value.add("default", music);
		attributes.add("minecraft:audio/background_music", value);
		return this;
	}

	public Biome musicVolume(float volume) {
		if (!Float.isFinite(volume) || volume < 0) {
			throw new IllegalArgumentException("Biome music volume must be a non-negative finite number");
		}
		attributes.addProperty("minecraft:audio/music_volume", volume);
		return this;
	}

	public Biome ambientSounds(String json) {
		return attributeJson("minecraft:audio/ambient_sounds", json);
	}

	public Biome ambientParticles(String json) {
		return attributeJson("minecraft:visual/ambient_particles", json);
	}

	public Biome attribute(String key, String json) {
		Identifier id = parseId(key, "biome attribute");
		Objects.requireNonNull(json, "Biome attribute JSON cannot be null");
		try {
			attributes.add(id.toString(), JsonParser.parseString(json));
		} catch (RuntimeException exception) {
			throw new IllegalArgumentException("Biome attribute must be valid JSON", exception);
		}
		return this;
	}

	public Biome effectsJson(String json) {
		JsonObject parsed = parseObject(json, "Biome effects");
		if (!parsed.has("water_color")) {
			throw new IllegalArgumentException("Biome effects need water_color");
		}
		effects.entrySet().clear();
		parsed.entrySet().forEach(entry -> effects.add(entry.getKey(), entry.getValue()));
		return this;
	}

	public Biome spawnersJson(String json) {
		JsonObject parsed = parseObject(json, "Biome spawners");
		JsonObject categories = parsed.has("spawns_by_category")
				? parsed.getAsJsonObject("spawns_by_category")
				: parsed;
		spawnsByCategory.entrySet().clear();
		categories.entrySet().forEach(entry -> spawnsByCategory.add(entry.getKey(), entry.getValue()));
		return this;
	}

	public Biome spawn(MobCategory category, EntityType<?> entity, int weight, int minCount, int maxCount) {
		return spawn(category, EntityType.getKey(Objects.requireNonNull(entity, "Spawn entity cannot be null"))
				.toString(), weight, minCount, maxCount);
	}

	public Biome spawn(MobCategory category, Mob mob, int weight, int minCount, int maxCount) {
		return spawn(category, Objects.requireNonNull(mob, "Spawn mob cannot be null").get(),
				weight, minCount, maxCount);
	}

	public Biome spawn(MobCategory category, String entityId, int weight, int minCount, int maxCount) {
		Objects.requireNonNull(category, "Spawn category cannot be null");
		Identifier id = parseId(entityId, "spawn entity");
		if (weight < 1 || minCount < 1 || maxCount < minCount) {
			throw new IllegalArgumentException("Spawn weight and counts must be positive, with max count >= min count");
		}
		JsonArray spawns = spawnsByCategory.has(category.getName())
				? spawnsByCategory.getAsJsonArray(category.getName())
				: new JsonArray();
		JsonObject spawn = new JsonObject();
		spawn.addProperty("type", id.toString());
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
		spawnsByCategory.add(category.getName(), spawns);
		return this;
	}

	public Biome spawnCost(EntityType<?> entity, double energyBudget, double charge) {
		Objects.requireNonNull(entity, "Spawn-cost entity cannot be null");
		return spawnCost(EntityType.getKey(entity).toString(), energyBudget, charge);
	}

	public Biome spawnCost(Mob mob, double energyBudget, double charge) {
		return spawnCost(Objects.requireNonNull(mob, "Spawn-cost mob cannot be null").get(),
				energyBudget, charge);
	}

	public Biome spawnCost(String entityId, double energyBudget, double charge) {
		Identifier id = parseId(entityId, "spawn-cost entity");
		if (!Double.isFinite(energyBudget) || !Double.isFinite(charge) || energyBudget < 0 || charge < 0) {
			throw new IllegalArgumentException("Spawn costs must be non-negative finite numbers");
		}
		JsonObject cost = new JsonObject();
		cost.addProperty("energy_budget", energyBudget);
		cost.addProperty("charge", charge);
		spawnCosts.add(id.toString(), cost);
		return this;
	}

	public Biome spawnCostsJson(String json) {
		JsonObject parsed = parseObject(json, "Biome spawn costs");
		spawnCosts.entrySet().clear();
		parsed.entrySet().forEach(entry -> spawnCosts.add(entry.getKey(), entry.getValue()));
		return this;
	}

	public Biome carver(String carverId) {
		Identifier id = parseId(carverId, "world carver");
		carvers.add(id.toString());
		return this;
	}

	public Biome carversJson(String json) {
		JsonArray parsed = parseArray(json, "Biome carvers");
		JsonArray validated = new JsonArray();
		parsed.forEach(value -> validated.add(parseId(value.getAsString(), "world carver").toString()));
		carvers = validated;
		return this;
	}

	public Biome feature(GenerationStep.Decoration step, String featureId) {
		Objects.requireNonNull(step, "Feature generation step cannot be null");
		Identifier id = parseId(featureId, "placed feature");
		features.get(step.ordinal()).add(id.toString());
		return this;
	}

	public Biome surfaceDisk(String id, String blockId, String targetBlockTag,
			int count, int minRadius, int maxRadius) {
		if (count < 1 || minRadius < 1 || maxRadius < minRadius) {
			throw new IllegalArgumentException(
					"Surface disk count and radius must be positive, with max radius >= min radius");
		}
		Identifier featureId = parseLocalId(id, namespace, "surface feature");
		return addSurfaceDisk(featureId, blockId, targetBlockTag, count, minRadius, maxRadius,
				SurfaceFeaturePlacement.SURFACE);
	}

	public Biome surfaceBlock(String blockId) {
		return surfaceBlock(blockId, "minecraft:dirt", 2, 2, 5);
	}

	public Biome surfaceBlock(String blockId, String targetBlockTag,
			int count, int minRadius, int maxRadius) {
		Identifier block = parseId(blockId, "surface block");
		Identifier featureId = Identifier.fromNamespaceAndPath(
				namespace, name + "_" + block.getPath() + "_surface");
		return addSurfaceDisk(featureId, block.toString(), targetBlockTag,
				count, minRadius, maxRadius, SurfaceFeaturePlacement.SURFACE);
	}

	public Biome riverMarginBlock(String blockId) {
		return riverMarginBlock(blockId, "minecraft:dirt", 2, 2, 5);
	}

	public Biome riverMarginBlock(String blockId, String targetBlockTag,
			int count, int minRadius, int maxRadius) {
		Identifier block = parseId(blockId, "river margin block");
		Identifier featureId = Identifier.fromNamespaceAndPath(
				namespace, name + "_" + block.getPath() + "_river_margin");
		return addSurfaceDisk(featureId, block.toString(), targetBlockTag, count, minRadius, maxRadius,
				SurfaceFeaturePlacement.RIVER_MARGIN);
	}

	public Biome riverBottomBlock(String blockId) {
		return riverBottomBlock(blockId, "minecraft:dirt", 2, 2, 5);
	}

	public Biome riverBottomBlock(String blockId, String targetBlockTag,
			int count, int minRadius, int maxRadius) {
		Identifier block = parseId(blockId, "river bottom block");
		Identifier featureId = Identifier.fromNamespaceAndPath(
				namespace, name + "_" + block.getPath() + "_river_bottom");
		return addSurfaceDisk(featureId, block.toString(), targetBlockTag, count, minRadius, maxRadius,
				SurfaceFeaturePlacement.RIVER_BOTTOM);
	}

	public Biome caveFloorBlock(String blockId) {
		return caveFloorBlock(blockId, "minecraft:stone", 2, 2, 5);
	}

	public Biome caveFloorBlock(String blockId, String targetBlockTag,
			int count, int minRadius, int maxRadius) {
		Identifier block = parseId(blockId, "cave floor block");
		Identifier featureId = Identifier.fromNamespaceAndPath(
				namespace, name + "_" + block.getPath() + "_cave_floor");
		return addSurfaceDisk(featureId, block.toString(), targetBlockTag, count, minRadius, maxRadius,
				SurfaceFeaturePlacement.CAVE_FLOOR);
	}

	public Biome caveCeilingBlock(String blockId) {
		return caveCeilingBlock(blockId, "minecraft:stone", 2, 2, 5);
	}

	public Biome caveCeilingBlock(String blockId, String targetBlockTag,
			int count, int minRadius, int maxRadius) {
		Identifier block = parseId(blockId, "cave ceiling block");
		Identifier featureId = Identifier.fromNamespaceAndPath(
				namespace, name + "_" + block.getPath() + "_cave_ceiling");
		return addSurfaceDisk(featureId, block.toString(), targetBlockTag, count, minRadius, maxRadius,
				SurfaceFeaturePlacement.CAVE_CEILING);
	}

	public Biome featuresJson(String json) {
		JsonArray parsed = parseArray(json, "Biome features");
		int stepCount = GenerationStep.Decoration.values().length;
		if (parsed.size() > stepCount) {
			throw new IllegalArgumentException("Biome features cannot contain more than " + stepCount
					+ " generation steps");
		}
		features.clear();
		parsed.forEach(value -> {
			JsonArray stepFeatures = new JsonArray();
			value.getAsJsonArray().forEach(feature ->
					stepFeatures.add(parseId(feature.getAsString(), "placed feature").toString()));
			features.add(stepFeatures);
		});
		while (features.size() < GenerationStep.Decoration.values().length) {
			features.add(new JsonArray());
		}
		return this;
	}

	public ResourceKey<net.minecraft.world.level.biome.Biome> register() {
		if (!registered) {
			JsonObject biome = new JsonObject();
			biome.addProperty("has_precipitation", hasPrecipitation);
			biome.addProperty("temperature", temperature);
			biome.addProperty("downfall", downfall);
			if (temperatureModifier != TemperatureModifier.NONE) {
				biome.addProperty("temperature_modifier", temperatureModifier.getName());
			}
			biome.add("effects", effects.deepCopy());
			if (!attributes.isEmpty() || !spawnsByCategory.isEmpty() || !spawnCosts.isEmpty()) {
				JsonObject biomeAttributes = new JsonObject();
				if (!spawnsByCategory.isEmpty() || !spawnCosts.isEmpty()) {
					JsonObject naturalSpawns = new JsonObject();
					JsonObject argument = new JsonObject();
					argument.add("spawns_by_category", spawnsByCategory.deepCopy());
					argument.add("spawn_costs", spawnCosts.deepCopy());
					naturalSpawns.add("argument", argument);
					naturalSpawns.addProperty("modifier", "overlay");
					biomeAttributes.add("minecraft:gameplay/natural_mob_spawns", naturalSpawns);
				}
				attributes.entrySet().forEach(entry -> biomeAttributes.add(entry.getKey(), entry.getValue()));
				biome.add("attributes", biomeAttributes);
			}
			biome.add("carvers", carvers.deepCopy());
			JsonArray featureJson = new JsonArray();
			features.forEach(featureJson::add);
			biome.add("features", featureJson);
			DataGen.data(namespace, "worldgen/biome/" + name, biome.toString());
			registered = true;
		}
		return ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(namespace, name));
	}

	private Biome attributeJson(String key, String json) {
		Objects.requireNonNull(json, "Biome attribute JSON cannot be null");
		try {
			attributes.add(key, JsonParser.parseString(json));
		} catch (RuntimeException exception) {
			throw new IllegalArgumentException("Biome attribute must be valid JSON", exception);
		}
		return this;
	}

	private Biome addSurfaceDisk(Identifier featureId, String blockId, String targetBlockTag,
			int count, int minRadius, int maxRadius, SurfaceFeaturePlacement featurePlacement) {
		if (count < 1 || minRadius < 1 || maxRadius < minRadius) {
			throw new IllegalArgumentException(
					"Surface disk count and radius must be positive, with max radius >= min radius");
		}
		Identifier block = parseId(blockId, "surface block");
		Identifier targetTag = parseId(targetBlockTag, "surface target block tag");

		JsonObject blockState = new JsonObject();
		blockState.addProperty("Name", block.toString());
		JsonObject target = new JsonObject();
		target.addProperty("predicate_type", "minecraft:matching_block_tag");
		target.addProperty("tag", targetTag.toString());
		JsonArray targets = new JsonArray();
		targets.add(target);
		JsonObject radius = new JsonObject();
		radius.addProperty("type", "minecraft:uniform");
		radius.addProperty("min_inclusive", minRadius);
		radius.addProperty("max_inclusive", maxRadius);
		JsonObject config = new JsonObject();
		config.add("state", blockState);
		config.add("target", targets);
		config.add("radius", radius);
		config.addProperty("half_height", 1);
		JsonObject configuredFeature = new JsonObject();
		configuredFeature.addProperty("type", "minecraft:disk");
		configuredFeature.add("config", config);
		DataGen.data(namespace, "worldgen/configured_feature/" + featureId.getPath(),
				configuredFeature.toString());

		JsonArray placement = new JsonArray();
		if (featurePlacement != SurfaceFeaturePlacement.CAVE_FLOOR
				&& featurePlacement != SurfaceFeaturePlacement.CAVE_CEILING) {
			JsonObject countPlacement = new JsonObject();
			countPlacement.addProperty("type", "minecraft:count");
			countPlacement.addProperty("count", count);
			placement.add(countPlacement);
			addPlacement(placement, "minecraft:in_square");
			addHeightmap(placement, featurePlacement == SurfaceFeaturePlacement.SURFACE
					? "WORLD_SURFACE_WG" : "OCEAN_FLOOR_WG");
			if (featurePlacement == SurfaceFeaturePlacement.RIVER_MARGIN) {
				JsonObject waterDepth = new JsonObject();
				waterDepth.addProperty("type", "minecraft:surface_water_depth_filter");
				waterDepth.addProperty("max_water_depth", 1);
				placement.add(waterDepth);
				addWaterSourceFilter(placement);
			} else if (featurePlacement == SurfaceFeaturePlacement.RIVER_BOTTOM) {
				addWaterSourceFilter(placement);
			}
		} else {
			JsonObject countPlacement = new JsonObject();
			countPlacement.addProperty("type", "minecraft:count");
			countPlacement.addProperty("count", count);
			placement.add(countPlacement);
			addPlacement(placement, "minecraft:in_square");
			JsonObject heightRange = new JsonObject();
			heightRange.addProperty("type", "minecraft:uniform");
			JsonObject minHeight = new JsonObject();
			minHeight.addProperty("above_bottom", 0);
			JsonObject maxHeight = new JsonObject();
			maxHeight.addProperty("below_top", 0);
			heightRange.add("min_inclusive", minHeight);
			heightRange.add("max_inclusive", maxHeight);
			JsonObject heightPlacement = new JsonObject();
			heightPlacement.addProperty("type", "minecraft:height_range");
			heightPlacement.add("height", heightRange);
			placement.add(heightPlacement);

			JsonObject air = new JsonObject();
			air.addProperty("type", "minecraft:matching_block_tag");
			air.addProperty("tag", "minecraft:air");
			JsonObject solid = new JsonObject();
			solid.addProperty("type", "minecraft:solid");
			JsonObject scan = new JsonObject();
			scan.addProperty("type", "minecraft:environment_scan");
			scan.add("allowed_search_condition", air);
			scan.addProperty("direction_of_search",
					featurePlacement == SurfaceFeaturePlacement.CAVE_FLOOR ? "down" : "up");
			scan.addProperty("max_steps", 12);
			scan.add("target_condition", solid);
			placement.add(scan);

			JsonObject offset = new JsonObject();
			offset.addProperty("type", "minecraft:offset");
			offset.addProperty("x", 0);
			offset.addProperty("y", featurePlacement == SurfaceFeaturePlacement.CAVE_FLOOR ? 1 : -1);
			offset.addProperty("z", 0);
			placement.add(offset);
			JsonObject caveDepth = new JsonObject();
			caveDepth.addProperty("type", "minecraft:surface_relative_threshold_filter");
			caveDepth.addProperty("heightmap", "WORLD_SURFACE_WG");
			caveDepth.addProperty("max_inclusive", -5);
			placement.add(caveDepth);
		}
		addPlacement(placement, "minecraft:biome");
		JsonObject placedFeature = new JsonObject();
		placedFeature.addProperty("feature", featureId.toString());
		placedFeature.add("placement", placement);
		DataGen.data(namespace, "worldgen/placed_feature/" + featureId.getPath(),
				placedFeature.toString());
		GenerationStep.Decoration step = featurePlacement == SurfaceFeaturePlacement.CAVE_FLOOR
				|| featurePlacement == SurfaceFeaturePlacement.CAVE_CEILING
				? GenerationStep.Decoration.UNDERGROUND_DECORATION
				: GenerationStep.Decoration.TOP_LAYER_MODIFICATION;
		return feature(step, featureId.toString());
	}

	private static void addPlacement(JsonArray placements, String type) {
		JsonObject placement = new JsonObject();
		placement.addProperty("type", type);
		placements.add(placement);
	}

	private static void addHeightmap(JsonArray placements, String heightmap) {
		JsonObject placement = new JsonObject();
		placement.addProperty("type", "minecraft:heightmap");
		placement.addProperty("heightmap", heightmap);
		placements.add(placement);
	}

	private static void addWaterSourceFilter(JsonArray placements) {
		JsonObject matchingWater = new JsonObject();
		matchingWater.addProperty("type", "minecraft:matching_fluids");
		matchingWater.addProperty("fluids", "minecraft:water");
		JsonObject state = new JsonObject();
		state.addProperty("source", "true");
		matchingWater.add("state", state);
		JsonObject filter = new JsonObject();
		filter.addProperty("type", "minecraft:block_predicate_filter");
		filter.add("predicate", matchingWater);
		placements.add(filter);
	}

	private static Identifier parseId(String value, String label) {
		Identifier id = Identifier.tryParse(Objects.requireNonNull(value, label + " cannot be null"));
		if (id == null) {
			throw new IllegalArgumentException("Invalid " + label + " identifier: " + value);
		}
		return id;
	}

	private static Identifier parseLocalId(String value, String namespace, String label) {
		Objects.requireNonNull(value, label + " cannot be null");
		Identifier id = Identifier.tryParse(value.contains(":") ? value : namespace + ":" + value);
		if (id == null) {
			throw new IllegalArgumentException("Invalid " + label + " identifier: " + value);
		}
		return id;
	}

	private static String color(int color) {
		return String.format("#%06x", color & 0xFFFFFF);
	}

	private static String color(String hex) {
		Objects.requireNonNull(hex, "Color hex value cannot be null");
		String normalized = hex.startsWith("#") ? hex.substring(1) : hex;
		if (!normalized.matches("[0-9a-fA-F]{6}")) {
			throw new IllegalArgumentException("Color must be a 6-digit hexadecimal value such as #A1B2C3");
		}
		return "#" + normalized.toLowerCase(java.util.Locale.ROOT);
	}

	private static JsonObject parseObject(String json, String label) {
		Objects.requireNonNull(json, label + " JSON cannot be null");
		try {
			return JsonParser.parseString(json).getAsJsonObject();
		} catch (RuntimeException exception) {
			throw new IllegalArgumentException(label + " must be a valid JSON object", exception);
		}
	}

	private static JsonArray parseArray(String json, String label) {
		Objects.requireNonNull(json, label + " JSON cannot be null");
		try {
			return JsonParser.parseString(json).getAsJsonArray();
		} catch (RuntimeException exception) {
			throw new IllegalArgumentException(label + " must be a valid JSON array", exception);
		}
	}

	private enum SurfaceFeaturePlacement {
		SURFACE,
		RIVER_MARGIN,
		RIVER_BOTTOM,
		CAVE_FLOOR,
		CAVE_CEILING
	}
}
