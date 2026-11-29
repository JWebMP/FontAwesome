package com.jwebmp.plugins.fontawesome5.implementations;

import com.guicedee.client.services.config.IGuiceScanModuleInclusions;
import jakarta.validation.constraints.NotNull;

import java.util.HashSet;
import java.util.Set;

public class FA5InclusionModule implements IGuiceScanModuleInclusions<FA5InclusionModule> {
    @Override
    public @NotNull Set<String> includeModules() {
        Set<String> set = new HashSet<>();
        set.add("com.jwebmp.plugins.fontawesome5");
        return set;
    }
}
