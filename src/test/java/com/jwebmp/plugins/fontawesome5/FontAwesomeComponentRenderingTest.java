package com.jwebmp.plugins.fontawesome5;

import com.jwebmp.plugins.fontawesome5.icons.FontAwesomeBrandIcons;
import com.jwebmp.plugins.fontawesome5.icons.FontAwesomeFreeSolidIcons;
import com.jwebmp.plugins.fontawesome5.icons.FontAwesomeIcons;
import com.jwebmp.plugins.fontawesome5.options.FontAwesomeSizes;
import com.jwebmp.plugins.fontawesome5.options.FontAwesomeStyles;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Renders the Font Awesome components (Angular mode) and asserts the emitted markup and imports. */
class FontAwesomeComponentRenderingTest {

    private static String html(com.jwebmp.core.base.ComponentHierarchyBase<?, ?, ?, ?, ?> component) {
        return component.toString(true);
    }

    @Test
    void aClassicIconRendersTheFaIconTagWithItsStylePrefixAndName() {
        FontAwesome<?> icon = new FontAwesome<>(FontAwesomeStyles.Classic, FontAwesomeIcons.utensils);
        String html = html(icon);
        assertTrue(html.contains("<fa-icon"), html);
        assertTrue(html.contains("['fas','utensils']"), html);
        assertEquals("fasfaUtensils", icon.getFieldIdentifier());
    }

    @Test
    void aBrandIconDefaultsToTheBrandStyle() {
        FontAwesome<?> icon = new FontAwesome<>();
        icon.setIcon(FontAwesomeBrandIcons.bluesky);
        String html = html(icon);
        assertEquals(FontAwesomeStyles.Brand, icon.getStyle(), "brand icons imply the brand style when none is set");
        assertTrue(html.contains("['fab','bluesky']"), html);
    }

    @Test
    void anIconWithNoStyleDefaultsToClassic() {
        FontAwesome<?> icon = new FontAwesome<>().setIcon(FontAwesomeIcons.alarm_clock);
        String html = html(icon);
        assertEquals(FontAwesomeStyles.Classic, icon.getStyle());
        assertTrue(html.contains("['fas','alarm-clock']"), html);
    }

    @Test
    void sizeAnimationAndLayoutOptionsBecomeComponentAttributes() {
        FontAwesome<?> icon = FontAwesome.icon(FontAwesomeIcons.utensils, FontAwesomeSizes.$2x, FontAwesomeStyles.Classic)
                .spin()
                .pullLeft()
                .border()
                .fixedWidth();
        String html = html(icon);
        assertTrue(html.contains("size=\"" + FontAwesomeSizes.$2x + "\""), html);
        assertTrue(html.contains("animation=\"spin\""), html);
        assertTrue(html.contains("pull=\"left\""), html);
        assertTrue(html.contains("[border]=\"true\""), html);
        assertTrue(html.contains("[fixedWidth]=\"true\""), html);
        assertFalse(html.contains("animation=\"pulse\""), html);
    }

    @Test
    void theSettersReturnTheIconAndReplaceThePreviousValue() {
        FontAwesome<?> icon = new FontAwesome<>();
        assertSame(icon, icon.setIcon(FontAwesomeIcons.utensils));
        assertSame(icon, icon.setStyle(FontAwesomeStyles.Classic));
        assertSame(icon, icon.setSize(FontAwesomeSizes.$3x));
        assertEquals(FontAwesomeIcons.utensils, icon.getIcon());
        icon.setIcon(FontAwesomeIcons.alarm_clock);
        assertEquals(FontAwesomeIcons.alarm_clock, icon.getIcon());
        assertTrue(html(icon).contains("['fas','alarm-clock']"));
    }

    @Test
    void theIconTypeContributesItsAngularImportsAndNpmPackage() {
        FontAwesome<?> icon = new FontAwesome<>(FontAwesomeStyles.Classic, FontAwesomeFreeSolidIcons.heart);
        html(icon);
        String configurations = icon.getConfigurations().toString();
        assertTrue(configurations.contains("@fortawesome/free-solid-svg-icons"), configurations);
        assertTrue(configurations.contains("@fortawesome/angular-fontawesome"), configurations);
        assertTrue(configurations.contains("faHeart"), configurations);
    }

    @Test
    void layersCollectIconsCountersAndText() {
        FontAwesomeLayers<?> layers = new FontAwesomeLayers<>().setSize(FontAwesomeSizes.$2x);
        layers.addIcon(new FontAwesome<>(FontAwesomeStyles.Classic, FontAwesomeIcons.utensils));
        String html = html(layers);
        assertTrue(html.contains("<fa-layers"), html);
        assertTrue(html.contains("size=\"" + FontAwesomeSizes.$2x + "\""), html);
        assertTrue(html.contains("<fa-icon"), html);
    }

    @Test
    void aListItemWrapsTheIconAndKeepsItsText() {
        FontAwesomeList<?, ?, ?> list = new FontAwesomeList<>();
        list.addItem("Cutlery", new FontAwesome<>(FontAwesomeStyles.Classic, FontAwesomeIcons.utensils));
        String html = html(list);
        assertTrue(html.contains("Cutlery"), html);
        assertTrue(html.contains("<fa-icon"), html);
        assertTrue(html.contains("<li"), html);
    }

    @Test
    void stylePrefixesAreTheOnesTheIconDefinitionsOfTheNpmPackagesRegisterUnder() {
        // angular-fontawesome's FaIconLibrary.addIcons registers a definition under its own prefix and fa-icon throws
        // when [icon]="[prefix, name]" has no such registration: the solid packages define 'fas', regular 'far',
        // brands 'fab' and duotone 'fad'; 'fac' is the prefix of custom icons, which no free package defines.
        assertEquals("fas", FontAwesomeStyles.Classic.getAngularText());
        assertEquals("far", FontAwesomeStyles.Filled.getAngularText());
        assertEquals("fab", FontAwesomeStyles.Brand.getAngularText());
        assertEquals("fad", FontAwesomeStyles.Duotone.getAngularText());
        assertEquals("fas", com.jwebmp.plugins.fontawesome5.options.FontAwesomeFamily.Classic.getAngularText());
    }
}
