/*
 * Copyright (C) 2017 GedMarc
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package com.jwebmp.plugins.fontawesome5;

import com.jwebmp.core.Page;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.plugins.fontawesome5.config.FontAwesome5PageConfigurator;
import com.jwebmp.plugins.fontawesome5.options.IconFamily;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author GedMarc
 */
@Execution(ExecutionMode.SAME_THREAD)
public class FontAwesome5PageConfiguratorTest {

    private String originalKitCode;
    private boolean classicWasEnabled;
    private boolean brandsWereEnabled;

    @BeforeEach
    void configureNpmMode() {
        originalKitCode = FontAwesome5PageConfigurator.getKitCode();
        classicWasEnabled = FontAwesome5PageConfigurator.isFamilyEnabled(IconFamily.Classic);
        brandsWereEnabled = FontAwesome5PageConfigurator.isFamilyEnabled(IconFamily.Brands);

        FontAwesome5PageConfigurator.setKitCode("");
        FontAwesome5PageConfigurator.enableFamily(IconFamily.Classic);
        FontAwesome5PageConfigurator.disableFamily(IconFamily.Brands);
    }

    @AfterEach
    void restoreConfiguration() {
        FontAwesome5PageConfigurator.setKitCode(originalKitCode);
        if (!classicWasEnabled) {
            FontAwesome5PageConfigurator.disableFamily(IconFamily.Classic);
        }
        if (brandsWereEnabled) {
            FontAwesome5PageConfigurator.enableFamily(IconFamily.Brands);
        }
    }

    @Test
    public void npmModeRegistersCoreWrapperAndEnabledFamily() {
        List<TsDependency> dependencies = configureFontAwesomeDependencies();
        assertEquals(Set.of(
                        "@fortawesome/fontawesome-svg-core",
                        "@fortawesome/angular-fontawesome",
                        "@fortawesome/free-solid-svg-icons"),
                dependencies.stream().map(TsDependency::value).collect(Collectors.toSet()));

        TsDependency dependency = dependencies.stream()
                .filter(d -> d.value().equals("@fortawesome/angular-fontawesome"))
                .findFirst()
                .orElseThrow();
        assertEquals("^5.1.0", dependency.version());
    }

    @Test
    public void kitModeOmitsFontAwesomeNpmDependencies() {
        FontAwesome5PageConfigurator.setKitCode("test-kit-code");
        List<TsDependency> dependencies = configureFontAwesomeDependencies();
        assertTrue(dependencies.isEmpty(), () -> "Unexpected Font Awesome npm dependencies: " + dependencies);
    }

    private List<TsDependency> configureFontAwesomeDependencies() {
        Page<?> page = new Page<>();
        new FontAwesome5PageConfigurator().configureAngular(page);
        return page.getBody().getConfigurations(TsDependency.class, false).stream()
                .filter(dependency -> dependency.value().startsWith("@fortawesome/"))
                .toList();
    }
}
