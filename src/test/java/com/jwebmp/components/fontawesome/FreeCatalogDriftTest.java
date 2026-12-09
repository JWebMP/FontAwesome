package com.jwebmp.components.fontawesome;

import com.jwebmp.core.Page;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.plugins.PluginInformation;
import com.jwebmp.plugins.fontawesome5.IFontAwesomeFreeIcon;
import com.jwebmp.plugins.fontawesome5.config.FontAwesome5PageConfigurator;
import com.jwebmp.plugins.fontawesome5.icons.FontAwesomeFreeBrandsIcons;
import com.jwebmp.plugins.fontawesome5.icons.FontAwesomeFreeRegularIcons;
import com.jwebmp.plugins.fontawesome5.icons.FontAwesomeFreeSolidIcons;
import com.jwebmp.plugins.fontawesome5.icons.FontAwesomeIcons;
import com.jwebmp.plugins.fontawesome5.options.IconFamily;
import com.jwebmp.plugins.fontawesome5.options.IconVariant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Keeps the free icon enums and the declared npm release in step. {@code scripts/icon-catalog.json} is the catalog the
 * enums are generated from ({@code scripts/generate-icon-enums.py}); its names were verified against the
 * {@code @fortawesome/free-*-svg-icons} 7.3.1 packages (every name is an exported {@code fa<Name>} definition), so a
 * constant that drifts from the catalog, or a release bump without regenerating, fails here.
 */
class FreeCatalogDriftTest {

    private static String version;
    private static final Map<String, Set<String>> styles = new LinkedHashMap<>();

    @BeforeAll
    static void loadCatalog() {
        Path catalog = Path.of("scripts", "icon-catalog.json");
        List<String> lines;
        try {
            lines = Files.readAllLines(catalog, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        // json.dumps(indent=2): "version" at 2 spaces, a style key at 4 spaces, its names at 6 spaces
        Pattern versionLine = Pattern.compile("^ {2}\"version\": \"([^\"]+)\",$");
        Pattern styleLine = Pattern.compile("^ {4}\"([a-z]+)\": \\[$");
        Pattern nameLine = Pattern.compile("^ {6}\"([^\"]+)\",?$");
        Set<String> current = null;
        for (String line : lines) {
            Matcher m;
            if ((m = versionLine.matcher(line)).matches()) {
                version = m.group(1);
            } else if ((m = styleLine.matcher(line)).matches()) {
                current = new LinkedHashSet<>();
                styles.put(m.group(1), current);
            } else if (current != null && (m = nameLine.matcher(line)).matches()) {
                current.add(m.group(1));
            }
        }
        assertNotNull(version, "catalog has no version");
    }

    private static Set<String> names(Enum<?>[] constants) {
        Set<String> names = new LinkedHashSet<>();
        for (Enum<?> constant : constants) {
            assertTrue(names.add(constant.name().replace("$", "").replace('_', '-')), constant.name() + " duplicates another constant");
        }
        return names;
    }

    private static void assertSameNames(String style, Set<String> actual) {
        Set<String> expected = styles.get(style);
        assertNotNull(expected, "catalog has no " + style + " style");
        Set<String> notInCatalog = new LinkedHashSet<>(actual);
        notInCatalog.removeAll(expected);
        Set<String> notInEnum = new LinkedHashSet<>(expected);
        notInEnum.removeAll(actual);
        assertTrue(notInCatalog.isEmpty(), style + " constants absent from the " + version + " catalog: " + notInCatalog);
        assertTrue(notInEnum.isEmpty(), style + " catalog icons without a constant (regenerate): " + notInEnum);
    }

    @Test
    void catalogVersionMatchesThePluginAndTheNpmDependencies() {
        PluginInformation info = FontAwesome5PageConfigurator.class.getAnnotation(PluginInformation.class);
        assertEquals(version, info.pluginVersion());

        boolean classic = FontAwesome5PageConfigurator.isFamilyEnabled(IconFamily.Classic);
        boolean brands = FontAwesome5PageConfigurator.isFamilyEnabled(IconFamily.Brands);
        FontAwesome5PageConfigurator.enableFamily(IconFamily.Classic);
        FontAwesome5PageConfigurator.enableFamily(IconFamily.Brands);
        String originalKit = FontAwesome5PageConfigurator.getKitCode();
        try {
            FontAwesome5PageConfigurator.setKitCode("");
            Page<?> page = new Page<>();
            new FontAwesome5PageConfigurator().configureAngular(page);
            List<TsDependency> deps = page.getBody().getConfigurations(TsDependency.class, false).stream()
                    .filter(d -> d.value().startsWith("@fortawesome/"))
                    .toList();
            List<String> pinned = new ArrayList<>();
            for (TsDependency dep : deps) {
                if (!dep.value().equals("@fortawesome/angular-fontawesome")) {
                    pinned.add(dep.value() + " " + dep.version());
                }
            }
            assertEquals(
                    List.of("@fortawesome/fontawesome-svg-core ^" + version,
                            "@fortawesome/free-solid-svg-icons ^" + version,
                            "@fortawesome/free-brands-svg-icons ^" + version),
                    pinned.stream().sorted((a, b) -> Integer.compare(order(a), order(b))).toList());
        } finally {
            FontAwesome5PageConfigurator.setKitCode(originalKit);
            if (!classic) {
                FontAwesome5PageConfigurator.disableFamily(IconFamily.Classic);
            }
            if (!brands) {
                FontAwesome5PageConfigurator.disableFamily(IconFamily.Brands);
            }
        }
    }

    private static int order(String dependency) {
        return dependency.contains("svg-core") ? 0 : dependency.contains("solid") ? 1 : 2;
    }

    @Test
    void freeSolidConstantsEqualTheCatalog() {
        assertSameNames("solid", names(FontAwesomeFreeSolidIcons.values()));
    }

    @Test
    void freeRegularConstantsEqualTheCatalog() {
        assertSameNames("regular", names(FontAwesomeFreeRegularIcons.values()));
    }

    @Test
    void freeBrandsConstantsEqualTheCatalog() {
        assertSameNames("brands", names(FontAwesomeFreeBrandsIcons.values()));
    }

    @Test
    void everyFreeConstantResolvesToItsFamilyStyleAndNpmPackage() {
        record Case(IFontAwesomeFreeIcon[] icons, IconVariant variant, String prefix, String pkg) {}
        for (Case c : List.of(
                new Case(FontAwesomeFreeSolidIcons.values(), IconVariant.Solid, "fas", "@fortawesome/free-solid-svg-icons"),
                new Case(FontAwesomeFreeRegularIcons.values(), IconVariant.Regular, "far", "@fortawesome/free-regular-svg-icons"),
                new Case(FontAwesomeFreeBrandsIcons.values(), IconVariant.Brands, "fab", "@fortawesome/free-brands-svg-icons"))) {
            for (IFontAwesomeFreeIcon icon : c.icons()) {
                assertEquals(c.variant(), icon.getVariant(), icon.toString());
                assertEquals(c.prefix(), icon.getAngularPrefix(), icon.toString());
                assertEquals(c.pkg(), icon.getNpmPackage(), icon.toString());
                assertTrue(icon.toAngularIcon().matches("fa[A-Za-z0-9]+"), icon.toAngularIcon());
                assertEquals("fa-" + icon.toAngularIconAttributeName(), icon.toString());
            }
        }
    }

    @Test
    void theLegacyEnumStillContainsEveryFreeSolidName() {
        Set<String> legacy = names(FontAwesomeIcons.values());
        Set<String> missing = new LinkedHashSet<>(styles.get("solid"));
        missing.removeAll(legacy);
        assertTrue(missing.isEmpty(), "free solid icons missing from FontAwesomeIcons: " + missing);
    }

    @Test
    void anIconOutsideTheCatalogIsRejected() {
        assertFalse(styles.get("regular").contains("hexagon"), "hexagon is solid only");
        assertThrows(IllegalArgumentException.class, () -> FontAwesomeFreeRegularIcons.valueOf("hexagon"));
        assertThrows(IllegalArgumentException.class, () -> FontAwesomeFreeBrandsIcons.valueOf("heart"));
    }

    @Test
    void legacyConstantsProduceTheSameAngularNamesAsTheCatalogEnums() {
        List<String> wrong = new ArrayList<>();
        for (FontAwesomeIcons icon : FontAwesomeIcons.values()) {
            if (styles.get("solid").contains(icon.name().replace("$", "").replace('_', '-'))) {
                String expected = FontAwesomeFreeSolidIcons.valueOf(icon.name()).toAngularIcon();
                if (!expected.equals(icon.toAngularIcon())) {
                    wrong.add(icon.name() + " -> " + icon.toAngularIcon() + " (package export " + expected + ")");
                }
            }
        }
        for (com.jwebmp.plugins.fontawesome5.icons.FontAwesomeBrandIcons icon
                : com.jwebmp.plugins.fontawesome5.icons.FontAwesomeBrandIcons.values()) {
            if (styles.get("brands").contains(icon.name().replace("$", "").replace('_', '-'))) {
                String expected = FontAwesomeFreeBrandsIcons.valueOf(icon.name()).toAngularIcon();
                if (!expected.equals(icon.toAngularIcon())) {
                    wrong.add(icon.name() + " -> " + icon.toAngularIcon() + " (package export " + expected + ")");
                }
            }
        }
        assertTrue(wrong.isEmpty(), "legacy icons whose Angular import name differs from the package export: " + wrong);
        assertEquals("faArrowDown19", FontAwesomeIcons.arrow_down_1_9.toAngularIcon());
    }
}
