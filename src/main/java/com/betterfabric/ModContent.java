package com.betterfabric;

import com.betterfabric.api.Item;
import com.betterfabric.api.Block;
import com.betterfabric.api.CreativeTab;
import com.betterfabric.api.Biome;
import com.betterfabric.api.ToolType;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.level.levelgen.GenerationStep;

public final class ModContent {
	public static final Item EXAMPLE_ITEM =
			new Item("example_item")
					.texture("minecraft:item/diamond")
					.maxCount(16)
					.register();
	public static final Item EXAMPLE_FOOD =
			new Item("example_food")
					.texture("minecraft:item/apple")
					.food(4, 0.3f)
					.alwaysEdible()
					.register();
	public static final Item EXAMPLE_FUEL =
			new Item("example_fuel")
					.texture("minecraft:item/coal")
					.fuel(1600)
					.register();
	public static final Item EXAMPLE_PICKAXE =
			new Item("example_pickaxe")
					.texture("minecraft:item/iron_pickaxe")
					.tool(ToolType.PICKAXE, ToolMaterial.IRON, 1.0f, -2.8f)
					.register();
	public static final Block EXAMPLE_BLOCK =
			new Block("example_block")
					.texture("minecraft:block/stone")
					.strength(2.0f, 6.0f)
					.requiresTool()
					.register();
	public static final net.minecraft.resources.ResourceKey<net.minecraft.world.level.biome.Biome> EXAMPLE_GROVE =
			new Biome("example_grove")
					.climate(0.8f, 0.4f)
					.grassColor("#78A832")
					.foliageColor("#59A839")
					.surfaceBlock("minecraft:podzol")
					.riverMarginBlock("minecraft:mud")
					.riverBottomBlock("minecraft:clay")
					.caveFloorBlock("minecraft:calcite")
					.caveCeilingBlock("minecraft:dripstone_block")
					.feature(GenerationStep.Decoration.VEGETAL_DECORATION, "minecraft:trees_plains")
					.register();
	public static final CreativeTab EXAMPLE_TAB =
			new CreativeTab("examples")
					.title("Better Fabric Examples")
					.icon(EXAMPLE_ITEM)
					.add(EXAMPLE_ITEM)
					.add(EXAMPLE_FOOD)
					.add(EXAMPLE_FUEL)
					.add(EXAMPLE_PICKAXE)
					.add(EXAMPLE_BLOCK)
					.register();

	private ModContent() {
	}

	public static void register() {
	}
}
