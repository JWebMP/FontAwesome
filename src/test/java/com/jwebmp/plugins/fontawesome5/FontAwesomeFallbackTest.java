package com.jwebmp.plugins.fontawesome5;

import com.jwebmp.core.base.angular.client.annotations.references.NgImportReference;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.plugins.fontawesome5.icons.FontAwesomeFreeSolidIcons;
import com.jwebmp.plugins.fontawesome5.icons.FontAwesomeIcons;
import com.jwebmp.plugins.fontawesome5.options.FontAwesomeStyles;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The cases the browser spec {@code font-awesome.spec.mjs} found: an icon component without an icon and legacy constants in the
 * regular style. The spec proves in Chrome that every import and {@code [icon]} the plugin emits resolves in the npm packages.
 */
class FontAwesomeFallbackTest {

    @Test
    void anIconComponentWithoutAnIconRendersAnEmptyItalicInsteadOfFailing() {
        FontAwesome<?> icon = new FontAwesome<>();
        String html = assertDoesNotThrow(() -> icon.toString(true));
        assertTrue(html.startsWith("<i"), html);
        assertFalse(html.contains("[icon]"), html);
        assertFalse(html.contains("fa-icon"), "fa-icon throws at run time without an icon: " + html);
        assertEquals("", icon.getFieldIdentifier());
    }

    @Test
    void settingTheIconBeforeRenderingStillGivesTheComponentTag() {
        FontAwesome<?> icon = new FontAwesome<>();
        icon.setIcon(FontAwesomeIcons.utensils);
        assertTrue(icon.toString(true).contains("<fa-icon"));
    }

    @Test
    void aLegacyRegularIconImportsFromTheFreeRegularPackageAndDeclaresIt() {
        FontAwesome<?> icon = new FontAwesome<>(FontAwesomeStyles.Filled, FontAwesomeIcons.heart);
        String html = icon.toString(true);
        assertTrue(html.contains("['far','heart']"), html);
        boolean imported = icon.getConfigurations(NgImportReference.class, false).stream()
                .anyMatch(r -> r.value().equals("faHeart as farfaHeart") && r.reference().equals("@fortawesome/free-regular-svg-icons"));
        assertTrue(imported, icon.getConfigurations(NgImportReference.class, false).toString());
        boolean declared = icon.getConfigurations(TsDependency.class, false).stream()
                .anyMatch(d -> d.value().equals("@fortawesome/free-regular-svg-icons"));
        assertTrue(declared, "the package the icon is imported from must be an npm dependency");
    }

    @Test
    void aLegacySolidIconDeclaresItsPackageWithoutAnEnabledFamily() {
        FontAwesome<?> icon = new FontAwesome<>(FontAwesomeStyles.Classic, FontAwesomeIcons.utensils);
        icon.toString(true);
        assertTrue(icon.getConfigurations(TsDependency.class, false).stream()
                .anyMatch(d -> d.value().equals("@fortawesome/free-solid-svg-icons") && d.version().equals("^7.3.1")));
        // and a catalog icon keeps doing so
        FontAwesome<?> catalog = new FontAwesome<>(FontAwesomeStyles.Classic, FontAwesomeFreeSolidIcons.heart);
        catalog.toString(true);
        assertTrue(catalog.getConfigurations(TsDependency.class, false).stream()
                .anyMatch(d -> d.value().equals("@fortawesome/free-solid-svg-icons")));
    }

    @Test
    void theLegacyConstantsThatFreeSevenDoesNotContainAreDeprecated() throws NoSuchFieldException {
        // found in Chrome: these three import an export that does not exist in the free packages
        assertTrue(FontAwesomeIcons.class.getField("arrow_turn_right").isAnnotationPresent(Deprecated.class));
        assertTrue(FontAwesomeIcons.class.getField("vector_square").isAnnotationPresent(Deprecated.class));
        assertTrue(com.jwebmp.plugins.fontawesome5.icons.FontAwesomeBrandIcons.class.getField("PRO").isAnnotationPresent(Deprecated.class));
        assertFalse(FontAwesomeIcons.class.getField("share").isAnnotationPresent(Deprecated.class));
    }
}
