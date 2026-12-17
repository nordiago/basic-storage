package com.khazoda.basicstorage;

import com.khazoda.basicstorage.block.entity.CrateBlockEntity;
import com.khazoda.basicstorage.config.ConfigSyncPayload;
import com.khazoda.basicstorage.particle.TwinkleParticle;
import com.khazoda.basicstorage.particle.VoidyParticle;
import com.khazoda.basicstorage.registry.BlockEntityRegistry;
import com.khazoda.basicstorage.registry.ParticleRegistry;
import com.khazoda.basicstorage.renderer.CrateItemSpecialRenderer;
import com.khazoda.basicstorage.renderer.CrateRenderState;
import com.khazoda.basicstorage.renderer.CrateRenderer;
import com.khazoda.basicstorage.renderer.ParticleBeamRendering;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public class BasicStorageClient implements ClientModInitializer {

  @Override
  public void onInitializeClient() {
    BasicStorageClientConfig.INSTANCE.load();

    /* Register crate item special renderer */
    Registry.register(BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, Identifier.fromNamespaceAndPath(Constants.NAMESPACE, "crate_renderer"), CrateItemSpecialRenderer.Unbaked.CODEC);

    /* Load server's config */
    ClientPlayNetworking.registerGlobalReceiver(ConfigSyncPayload.ID, (payload, context) -> {
      context.client().execute(() -> {
        BasicStorageConfig.INSTANCE.setBreakWithAxeOnly(payload.breakWithAxeOnly());
        BasicStorageConfig.INSTANCE.setCanBreakIfFull(payload.canBreakIfFull());
        Constants.LOG.info("Synced config from server: Axe Only = {}", payload.breakWithAxeOnly());
        Constants.LOG.info("Synced config from server: Can Break If Full = {}", payload.canBreakIfFull());
      });
    });

    ParticleBeamRendering.INSTANCE.registerParticleClientEvents();

    /* Revert to client's config */
    ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
      BasicStorageConfig.INSTANCE.load();
    });

    /* Register crate item contents renderer */
    Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(BlockEntityRegistry.CRATE_BLOCK_ENTITY), (BlockEntityRendererProvider<CrateBlockEntity, CrateRenderState>) CrateRenderer::new);

    /* Register custom particles */
    ParticleProviderRegistry.getInstance().register(ParticleRegistry.TWINKLE, TwinkleParticle.Factory::new);
    ParticleProviderRegistry.getInstance().register(ParticleRegistry.VOIDY, VoidyParticle.Factory::new);
  }
}
