package com.craftmayham.ah;

import com.craftmayham.ah.client.AllForOneScreen;
import com.craftmayham.ah.client.PortalLocationScreen;
import com.craftmayham.ah.client.SkillPointScreen;
import com.craftmayham.ah.client.itemRenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.threetag.palladium.client.renderer.renderlayer.PackRenderLayerManager;
import net.threetag.palladium.compat.kubejs.RenderPowerScreenEventJS;
import net.threetag.palladium.event.PalladiumClientEvents;
import net.threetag.palladiumcore.registry.client.OverlayRegistry;

public class AhModClient {
    public static void init() {
        OverlayRegistry.registerOverlay("ah/portal_location", new PortalLocationScreen());
        OverlayRegistry.registerOverlay("ah/all_for_one", new AllForOneScreen());

        new SkillPointScreen();
        PackRenderLayerManager.registerParser(
                new ResourceLocation("ah", "item_model"),
                itemRenderLayer::parse
        );
    }

}
