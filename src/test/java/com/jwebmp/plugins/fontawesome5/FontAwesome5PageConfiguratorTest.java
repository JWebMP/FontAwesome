/*
 * Copyright (C) 2017 GedMarc
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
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
