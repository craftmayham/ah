package com.craftmayham.ah.client;

import net.minecraft.resources.ResourceLocation;

import java.util.Map;

public class AhPowerDescriptions {

    private static final Map<ResourceLocation, String> DESCRIPTIONS = Map.of(
            new ResourceLocation("ah", "sublimation"),
            "The user is able to transform their whole body into a gas",

            new ResourceLocation("ah", "luck"),
            "The user was blessed with a supernatural amount of luck",

            new ResourceLocation("ah", "all_for_one"),
            "The user is able to steal other people's quirks",

             new ResourceLocation("ah", "nanobots"),
            "Not a true quirk, nanobots are stored in the eye"
    );

    public static String getDescription(ResourceLocation tab) {
        return DESCRIPTIONS.getOrDefault(tab, "");
    }
}
