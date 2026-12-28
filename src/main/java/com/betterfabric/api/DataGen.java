package com.betterfabric.api;

import net.minecraft.resources.Identifier;

import java.util.Arrays;

public final class DataGen {
	private DataGen() {
	}

	public static void asset(String namespace, String path, String json) {
		add(namespace, path, json, false);
	}

	public static void data(String namespace, String path, String json) {
		add(namespace, path, json, true);
	}

	public static void asset(String identifier, String json) {
		add(identifier, json, false);
	}

	public static void data(String identifier, String json) {
		add(identifier, json, true);
	}

	public static void language(String namespace, String locale, String key, String value) {
		if (!locale.matches("[a-z0-9_]+")) {
			throw new IllegalArgumentException("Invalid language locale: " + locale);
		}
		ContentResources.addLanguage(
				Identifier.fromNamespaceAndPath(namespace, "lang/" + locale),
				key,
				value);
	}

	private static void add(String identifier, String json, boolean dataPack) {
		Identifier id = Identifier.tryParse(identifier);
		if (id == null) {
			throw new IllegalArgumentException("Invalid resource identifier: " + identifier);
		}
		add(id.getNamespace(), id.getPath(), json, dataPack);
	}

	private static void add(String namespace, String path, String json, boolean dataPack) {
		if (path.startsWith("/") || path.contains("\\")
				|| Arrays.asList(path.split("/")).contains("..")) {
			throw new IllegalArgumentException("Invalid resource path: " + path);
		}
		Identifier validated = Identifier.fromNamespaceAndPath(namespace, path);
		if (path.endsWith(".json")) {
			throw new IllegalArgumentException("Resource paths must not include the .json extension");
		}
		ContentResources.addCustom(validated, json, dataPack);
	}
}
