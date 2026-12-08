package com.enchantedwisp.murk.client.render;

public interface PendantRenderState {
    int NONE = 0;
    int FLOWER = 1;
    int SUNFLOWER = 2;

    int murk$getPendant();

    void murk$setPendant(int pendant);
}
