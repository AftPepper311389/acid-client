package dev.abstr3act.addon.utils.render.shaders.satin.impl;

import java.util.List;

public interface SamplerAccess {
    boolean hasSampler(String var1);
    List<String> getSamplerNames();
    List<Integer> getSamplerShaderLocs();
    void setSampler(String name, Object value);
    Object getSamplerValue(String name);
}
