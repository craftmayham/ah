package com.craftmayham.ah.util;

import com.craftmayham.ah.AhMod;

import java.util.*;
;

public class NameManager {

    public static final NameManager INSTANCE = new NameManager();

    private final List<String> availableNames = new ArrayList<>();

    private NameManager() {
        refillNames();
    }

    private void refillNames() {
        availableNames.clear();
        availableNames.addAll(AhMod.DEFAULT_NAMES);
        Collections.shuffle(availableNames);
    }

    public synchronized String getRandomName() {
        if (availableNames.isEmpty()) {
            refillNames();
        }

        return availableNames.remove(0);
    }
}
