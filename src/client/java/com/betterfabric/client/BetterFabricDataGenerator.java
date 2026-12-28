package com.betterfabric.client;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import com.betterfabric.ModContent;
import com.betterfabric.api.ContentResources;
import com.betterfabric.api.GeneratedResource;
import com.google.gson.JsonParser;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

public class BetterFabricDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		ModContent.register();
		fabricDataGenerator.createPack().addProvider(GeneratedResources::new);
	}

	private static final class GeneratedResources implements DataProvider {
		private final Path resourceOutput;
		private final Path dataOutput;

		private GeneratedResources(FabricPackOutput output) {
			this.resourceOutput = output.getOutputFolder(PackOutput.Target.RESOURCE_PACK);
			this.dataOutput = output.getOutputFolder(PackOutput.Target.DATA_PACK);
		}

		@Override
		public CompletableFuture<?> run(CachedOutput cachedOutput) {
			return CompletableFuture.allOf(ContentResources.all().stream()
					.map(resource -> DataProvider.saveStable(
							cachedOutput,
							JsonParser.parseString(resource.json()),
							(resource.dataPack() ? dataOutput : resourceOutput)
									.resolve(resource.id().getNamespace())
									.resolve(resource.id().getPath() + ".json")))
					.toArray(CompletableFuture[]::new));
		}

		@Override
		public String getName() {
			return "Simple content resources";
		}
	}
}
