package de.cuzim1tigaaa.smartsaddle.utils.wrapper;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;

import java.util.Map;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

public interface EntityWrapper<T extends LivingEntity> {
	public static final Gson GSON = new Gson();
	public static Type mapType = new TypeToken<Map<String, Object>>() {}.getType();

	enum EntityWrapperType {
		ABSTRACT_HORSE,
		ABSTRACT_NAUTILUS,
		HAPPY_GHAST,
	}

	T deserialize(String json, Location location);

	JsonElement serialize(T entity);

	boolean isHolderInstance(InventoryHolder holder);

	default int getSaddleSlot(InventoryHolder holder) {
		return 0;
	}

	// helper
	static JsonElement getOrDefault(JsonObject jsonObject, String key, Object defaultValue) {
		return jsonObject.has(key) ? jsonObject.get(key) : GSON.toJsonTree(defaultValue);
	}

	static ItemStack deserializeItemStack (JsonElement json) {
		Map<String, Object> map =
			GSON.fromJson(
				json,
				mapType
			);

		return ItemStack.deserialize(map);
	}

	static JsonElement serializeItemStack (ItemStack item) {
		return GSON.toJsonTree(item.serialize());
	}

	static ItemStack[] deserializeItemStackArr (JsonArray inventoryArray) {
		ItemStack[] inventory = new ItemStack[inventoryArray.size()];

		for (int i = 0; i < inventoryArray.size(); i++) {
			JsonElement element = inventoryArray.get(i);

			if (element.isJsonNull()) {
				inventory[i] = null;
				continue;
			}

			Map<String, Object> map = GSON.fromJson(element, mapType);
			inventory[i] = ItemStack.deserialize(map);
		}

		return inventory;
	}

	static JsonArray serializeItemStackArr (ItemStack[] inventory) {
		JsonArray inventoryArray = new JsonArray();

		for (ItemStack item : inventory) {
			if (item == null || item.getType().isAir()) {
				inventoryArray.add(JsonNull.INSTANCE);
				continue;
			}

			inventoryArray.add(GSON.toJsonTree(item.serialize()));
		}

		return inventoryArray;
	}

}