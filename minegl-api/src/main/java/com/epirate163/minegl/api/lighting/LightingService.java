package com.epirate163.minegl.api.lighting;

import com.epirate163.minegl.api.world.RenderWorldId;

public interface LightingService {
    LightingSettings getSettings(RenderWorldId worldId);
    void setSettings(RenderWorldId worldId, LightingSettings settings);
    void reset(RenderWorldId worldId);
}