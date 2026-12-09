package com.jwebmp.plugins.fontawesome5;

import com.jwebmp.core.Page;
import com.jwebmp.core.base.angular.client.annotations.references.NgImportReference;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.plugins.fontawesome5.config.FontAwesome5PageConfigurator;
import com.jwebmp.plugins.fontawesome5.icons.FontAwesomeBrandIcons;
import com.jwebmp.plugins.fontawesome5.icons.FontAwesomeFreeBrandsIcons;
import com.jwebmp.plugins.fontawesome5.icons.FontAwesomeFreeRegularIcons;
import com.jwebmp.plugins.fontawesome5.icons.FontAwesomeFreeSolidIcons;
import com.jwebmp.plugins.fontawesome5.icons.FontAwesomeIcons;
import com.jwebmp.plugins.fontawesome5.options.FontAwesomeSizes;
import com.jwebmp.plugins.fontawesome5.options.FontAwesomeStyles;
import com.jwebmp.testing.BrowserFixture;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Writes the pages the headless-browser specs in {@code src/test/browser} drive in Chrome (run them with
 * {@code node ../../testlib/browser/run.mjs .} after this test).
 * <p>
 * The Font Awesome component is the Angular {@code fa-icon}: Angular registers the icon definitions it imports with the
 * {@code FaIconLibrary} and {@code fa-icon} looks {@code [icon]="[prefix, name]"} up in that library and draws the SVG
 * with {@code @fortawesome/fontawesome-svg-core}. Chrome cannot run Angular here, so the page carries what the plugin
 * rendered for every icon (the {@code <fa-icon>} markup and the {@code NgImportReference}s of the component) and the
 * spec performs the same import, registration and lookup against the real npm packages the plugin declares with its
 * {@code TsDependency} annotations, at the declared versions.
 */
class FontAwesomeBrowserFixtureTest {

    private static final String SOLID = "@fortawesome/free-solid-svg-icons";

    /** What a component rendered: collected from it after the render, never written by hand. */
    private record Rendered(List<NgImportReference> imports, List<TsDependency> dependencies) {}

    private static String json(String s) {
        StringBuilder sb = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '<' -> sb.append("\\u003c");
                default -> sb.append(c);
            }
        }
        return sb.append('"').toString();
    }

    private static final class Collector {
        final DivSimple<?> div = new DivSimple<>();
        final List<FontAwesome<?>> icons = new ArrayList<>();
        final List<String> ids = new ArrayList<>();

        Collector(String id) {
            div.setID(id);
        }

        void add(String label, FontAwesome<?> icon) {
            icon.addAttribute("data-id", label);
            icons.add(icon);
            ids.add(label);
            div.add(icon);
        }
    }

    private static Page<?> newPage() {
        Page<?> page = new Page<>();
        page.getOptions().setDynamicRender(false);
        return page;
    }

    /** Renders the page, then reads imports and dependencies from the rendered components. */
    private static void write(String name, Page<?> page, Collector collector) {
        String html = page.toString(true);
        StringBuilder manifest = new StringBuilder("[");
        TreeSet<String> packages = new TreeSet<>();
        Map<String, String> dependencies = new TreeMap<>();
        for (int i = 0; i < collector.icons.size(); i++) {
            FontAwesome<?> icon = collector.icons.get(i);
            for (NgImportReference ref : icon.getConfigurations(NgImportReference.class, false)) {
                if (ref.reference() != null && ref.reference().startsWith("@fortawesome/free-")) {
                    manifest.append(manifest.length() > 1 ? "," : "").append("{\"id\":").append(json(collector.ids.get(i)))
                            .append(",\"value\":").append(json(ref.value())).append(",\"package\":").append(json(ref.reference())).append('}');
                    packages.add(ref.reference());
                }
            }
            for (TsDependency d : icon.getConfigurations(TsDependency.class, false)) {
                dependencies.put(d.value(), d.version());
            }
        }
        manifest.append(']');
        // the page-level dependencies of the configurator (core, wrapper) with no family enabled and no kit
        Page<?> forConfigurator = new Page<>();
        String kit = FontAwesome5PageConfigurator.getKitCode();
        FontAwesome5PageConfigurator.setKitCode("");
        try {
            new FontAwesome5PageConfigurator().configureAngular(forConfigurator);
        } finally {
            FontAwesome5PageConfigurator.setKitCode(kit);
        }
        for (TsDependency d : forConfigurator.getBody().getConfigurations(TsDependency.class, false)) {
            if (d.value().startsWith("@fortawesome/")) {
                dependencies.put(d.value(), d.version());
            }
        }
        assertTrue(dependencies.containsKey("@fortawesome/fontawesome-svg-core"), dependencies.toString());
        for (String pkg : packages) {
            assertTrue(dependencies.containsKey(pkg), pkg + " is imported by an icon but no TsDependency declares it: " + dependencies);
        }
        assertFalse(packages.isEmpty());
        StringBuilder head = new StringBuilder("<script src=\"/node_modules/@fortawesome/fontawesome-svg-core/index.js\"></script>\n");
        for (String pkg : packages) {
            head.append("<script src=\"/node_modules/").append(pkg).append("/index.js\"></script>\n");
        }
        head.append("<script type=\"application/json\" id=\"fa-imports\">").append(manifest).append("</script>\n");
        String full = html.replace("<html>", "<html><head>" + head + "</head>");
        BrowserFixture.write(name, full, dependencies);
    }

    @Test
    @DisplayName("Every free catalog constant and every legacy constant on one page")
    void everyConstant() {
        Page<?> page = newPage();
        Collector c = new Collector("all");
        for (FontAwesomeFreeSolidIcons i : FontAwesomeFreeSolidIcons.values()) {
            c.add("solid:" + i.name(), new FontAwesome<>().setIcon(i));
        }
        for (FontAwesomeFreeRegularIcons i : FontAwesomeFreeRegularIcons.values()) {
            c.add("regular:" + i.name(), new FontAwesome<>().setIcon(i));
        }
        for (FontAwesomeFreeBrandsIcons i : FontAwesomeFreeBrandsIcons.values()) {
            c.add("brands:" + i.name(), new FontAwesome<>().setIcon(i));
        }
        for (FontAwesomeIcons i : FontAwesomeIcons.values()) {
            c.add("legacy:" + i.name(), new FontAwesome<>().setIcon(i));
        }
        for (FontAwesomeBrandIcons i : FontAwesomeBrandIcons.values()) {
            c.add("legacy-brand:" + i.name(), new FontAwesome<>().setIcon(i));
        }
        page.getBody().add(c.div);
        write("font-awesome-all", page, c);
    }

    @Test
    @DisplayName("Styles, sizes, accessibility attributes and the icon-less component")
    void variants() {
        Page<?> page = newPage();
        Collector c = new Collector("variants");
        c.add("plain", FontAwesome.icon(FontAwesomeFreeSolidIcons.utensils));
        c.add("sized", FontAwesome.icon(FontAwesomeIcons.utensils, FontAwesomeSizes.$3x));
        c.add("regular", new FontAwesome<>(FontAwesomeStyles.Filled, FontAwesomeIcons.heart));
        c.add("regular-catalog", new FontAwesome<>().setIcon(FontAwesomeFreeRegularIcons.heart));
        c.add("brand", FontAwesome.icon(FontAwesomeBrandIcons.github, FontAwesomeStyles.Brand));
        FontAwesome<?> labelled = FontAwesome.icon(FontAwesomeFreeSolidIcons.utensils);
        labelled.addAttribute("title", "Cutlery");
        labelled.addAttribute("role", "img");
        labelled.addAttribute("aria-label", "Cutlery");
        c.add("labelled", labelled);
        FontAwesome<?> decorative = FontAwesome.icon(FontAwesomeFreeSolidIcons.utensils);
        decorative.addAttribute("aria-hidden", "true");
        c.add("decorative", decorative);
        c.add("none", new FontAwesome<>());
        page.getBody().add(c.div);
        write("font-awesome-variants", page, c);
        assertTrue(c.icons.size() == 8);
    }
}
