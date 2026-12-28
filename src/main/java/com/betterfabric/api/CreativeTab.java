package com.betterfabric.api;

import com.betterfabric.BetterFabric;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class CreativeTab {
	private final String namespace;
	private final String name;
	private final List<Item> items = new ArrayList<>();
	private final List<Block> blocks = new ArrayList<>();
	private Item iconItem;
	private Block iconBlock;
	private String title;
	private CreativeModeTab registeredTab;

	public CreativeTab(String name) {
		this(BetterFabric.MOD_ID, name);
	}

	public CreativeTab(String namespace, String name) {
		this.namespace = namespace;
		this.name = name;
		this.title = name.replace('_', ' ');
	}

	public CreativeTab title(String title) {
		this.title = title;
		return this;
	}

	public CreativeTab icon(Item item) {
		this.iconItem = item;
		this.iconBlock = null;
		return this;
	}

	public CreativeTab icon(Block block) {
		this.iconBlock = block;
		this.iconItem = null;
		return this;
	}

	public CreativeTab add(Item item) {
		items.add(item);
		return this;
	}

	public CreativeTab add(Block block) {
		blocks.add(block);
		return this;
	}

	public CreativeTab register() {
		if (registeredTab != null) {
			return this;
		}
		if (iconItem == null && iconBlock == null) {
			throw new IllegalStateException("Creative tab '" + name + "' needs an icon item or block");
		}
		Identifier id = Identifier.fromNamespaceAndPath(namespace, name);
		ResourceKey<CreativeModeTab> key = ResourceKey.create(Registries.CREATIVE_MODE_TAB, id);
		CreativeModeTab.Builder builder = FabricCreativeModeTab.builder()
				.title(Component.translatable("itemGroup." + namespace + "." + name))
				.icon(() -> iconBlock != null
						? new ItemStack(iconBlock.item())
						: new ItemStack(iconItem.get()))
				.displayItems((parameters, output) -> {
					items.forEach(item -> output.accept(item.get()));
					blocks.forEach(block -> output.accept(block.item()));
				});
		CreativeModeTab tab = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id, builder.build());
		registeredTab = tab;
		DataGen.language(namespace, "en_us", "itemGroup." + namespace + "." + name, title);
		return this;
	}

	public CreativeModeTab get() {
		if (registeredTab == null) {
			throw new IllegalStateException("Creative tab '" + name + "' has not been registered yet");
		}
		return registeredTab;
	}
}
