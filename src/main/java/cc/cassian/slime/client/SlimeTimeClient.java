package cc.cassian.slime.client;

import cc.cassian.slime.SlimeTime;
import cc.cassian.slime.registry.SlimeEntityTypes;
import net.minecraft.client.color.item.ItemTintSources;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperties;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperty;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class SlimeTimeClient {

	public static void onInitializeClient() {
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, SlimeEntityTypes.SLIMEBALL, ThrownItemRenderer::new);
		Registry.register(BuiltInClientRegistries.ITEM_TINT_SOURCE_TYPE, SlimeTime.of("dye"), SlimeDyeTintSource.MAP_CODEC); //fixme neo
		Registry.register(BuiltInClientRegistries.SELECT_ITEM_MODEL_PROPERTY_TYPE, SlimeTime.of("dye"), SlimeDyeSelectProperty.TYPE);
	}
}
