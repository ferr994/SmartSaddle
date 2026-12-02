package de.cuzim1tigaaa.smartsaddle.utils.wrapper;

import com.google.gson.*;
import de.cuzim1tigaaa.smartsaddle.SmartSaddle;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;

import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.*;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

public class NautilusWrapper implements EntityWrapper<AbstractNautilus> {

	private final SmartSaddle plugin;

	public NautilusWrapper(SmartSaddle plugin) {
		this.plugin = plugin;
	}

	public AbstractNautilus deserialize(String json, Location location) {
		JsonObject jsonObject = JsonParser.parseString(json).getAsJsonObject();
		EntityType type = EntityType.valueOf(EntityWrapper.getOrDefault(jsonObject, WrapperUtils.TYPE, EntityType.NAUTILUS).getAsString());

		AbstractNautilus nautilus = (AbstractNautilus) location.getWorld().spawnEntity(location, type);
		switch(type) {
			case NAUTILUS -> {}
			case ZOMBIE_NAUTILUS -> nautilus = deserializeZombieNautilus(nautilus, jsonObject);
			default -> throw new JsonParseException("Invalid nautilus type: " + type);
		}

		nautilus.customName(Component.text(EntityWrapper.getOrDefault(jsonObject, WrapperUtils.NAME, "").getAsString()));
		nautilus.setLoveModeTicks(EntityWrapper.getOrDefault(jsonObject, WrapperUtils.LOVE_MODE_TICKS, nautilus.getLoveModeTicks()).getAsInt());
		plugin.getEntityData().getMovementSpeed(nautilus).setBaseValue(
				EntityWrapper.getOrDefault(jsonObject, WrapperUtils.SPEED, plugin.getEntityData().getMovementSpeed(nautilus)).getAsDouble());
		plugin.getEntityData().getMaxHealth(nautilus).setBaseValue(
				EntityWrapper.getOrDefault(jsonObject, WrapperUtils.MAX_HEALTH, plugin.getEntityData().getMaxHealth(nautilus)).getAsDouble());
		nautilus.setHealth(EntityWrapper.getOrDefault(jsonObject, WrapperUtils.HEALTH, nautilus.getHealth()).getAsDouble());
		nautilus.setTamed(true);

		if (jsonObject.has(WrapperUtils.INVENTORY)) {
			JsonArray InventoryJson = jsonObject.get(WrapperUtils.INVENTORY).getAsJsonArray();
			ItemStack[] contents = EntityWrapper.deserializeItemStackArr(InventoryJson);
			nautilus.getInventory().setContents(contents);
		}

		return nautilus;
	}

	@Override
	public JsonElement serialize(AbstractNautilus src) {
		JsonObject jsonObject = new JsonObject();
		jsonObject.addProperty(WrapperUtils.TYPE, src.getType().name());
		jsonObject.addProperty(WrapperUtils.NAME, src.customName() == null ? "" : (src.customName() instanceof TextComponent txtcmp ? txtcmp.content() : "" ));
		jsonObject.addProperty(WrapperUtils.LOVE_MODE_TICKS, src.getLoveModeTicks());
		jsonObject.addProperty(WrapperUtils.SPEED, src.getAttribute(Attribute.MOVEMENT_SPEED).getBaseValue());
		jsonObject.addProperty(WrapperUtils.MAX_HEALTH, src.getAttribute(Attribute.MAX_HEALTH).getValue());
		jsonObject.addProperty(WrapperUtils.HEALTH, src.getHealth());

		ItemStack[] inventory = src.getInventory().getContents();
		JsonArray inventoryJson = EntityWrapper.serializeItemStackArr(inventory);
		jsonObject.add(WrapperUtils.INVENTORY, inventoryJson);

		if(src instanceof ZombieNautilus zombieNautilus) {
			NamespacedKey key = ((Keyed) zombieNautilus.getVariant()).getKey();
			jsonObject.addProperty(WrapperUtils.VARIANT, key.getKey());
		}

		return jsonObject;
	}

	@Override
	public boolean isHolderInstance(InventoryHolder holder) {
		try {
			Class<?> nautilusClass = Class.forName("org.bukkit.entity.AbstractNautilus");
			return nautilusClass.isInstance(holder);
		}catch(ClassNotFoundException exception) {
			return false;
		}
	}

	private ZombieNautilus deserializeZombieNautilus(AbstractNautilus abstractNautilus, JsonObject jsonObject) {
		ZombieNautilus zNautilus = (ZombieNautilus) abstractNautilus;
		String variant = EntityWrapper.getOrDefault(jsonObject, WrapperUtils.VARIANT, "temperate").getAsString();
		zNautilus.setVariant(RegistryAccess.registryAccess().getRegistry(RegistryKey.ZOMBIE_NAUTILUS_VARIANT).get(new NamespacedKey("minecraft", variant)));
		return zNautilus;
	}
}