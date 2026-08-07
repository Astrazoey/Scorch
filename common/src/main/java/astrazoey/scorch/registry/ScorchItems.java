package astrazoey.scorch.registry;

import astrazoey.scorch.Constants;
import astrazoey.scorch.item.ReturningTotem;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

import java.util.function.Function;

public class ScorchItems {

    public static final Item RETURNING_TOTEM = register("returning_totem", ReturningTotem::new, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final Item IRONSAND_CLUMP = register("ironsand_clump", Item::new, new Item.Properties());

    public static Item register(String name, Function<Item.Properties, Item> itemFactory, Item.Properties settings) {
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Constants.MOD_ID, name));
        Item item = itemFactory.apply(settings.setId(itemKey));
        Registry.register(BuiltInRegistries.ITEM, itemKey, item);
        return item;
    }

    public static void initialize() {
        // Static init happens when this class is first referenced.
    }
}
