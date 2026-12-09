package com.jwebmp.plugins.fontawesome5;

import com.jwebmp.core.base.angular.client.annotations.references.NgImportModule;
import com.jwebmp.core.base.angular.client.annotations.references.NgImportReference;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.core.htmlbuilder.css.CSSImpl;
import com.jwebmp.plugins.fontawesome5.options.FontAwesomeSizes;
import com.jwebmp.plugins.fontawesome5.options.FontAwesomeTransforms;
import jakarta.validation.constraints.NotNull;
import org.apache.commons.lang3.StringUtils;

import java.util.Set;

import static com.guicedee.modules.services.jsonrepresentation.json.StaticStrings.STRING_SPACE;

@NgImportReference(value = "FaLayersComponent", reference = "@fortawesome/angular-fontawesome")
@NgImportModule("FaLayersComponent")
public class FontAwesomeLayers<J extends FontAwesomeLayers<J>> extends DivSimple<J> implements INgComponent<J> {
    /**
     * Creates a {@code fa-layers} component, which stacks icons, counters and text on top of each other.
     */
    public FontAwesomeLayers() {
        setTag("fa-layers");
    }

    /**
     * Adds an icon as the next layer.
     *
     * @param icon
     * 	the icon layer
     *
     * @return Always this object
     */
    @SuppressWarnings("unchecked")
    public J addIcon(FontAwesome<?> icon) {
        add(icon);
        return (J) this;
    }

    /**
     * Adds a counter as the next layer.
     *
     * @param icon
     * 	the counter layer
     *
     * @return Always this object
     */
    @SuppressWarnings("unchecked")
    public J addCounter(FontAwesomeLayerCounter icon) {
        add(icon);
        return (J) this;
    }

    /**
     * Adds text as the next layer.
     *
     * @param icon
     * 	the text layer
     *
     * @return Always this object
     */
    @SuppressWarnings("unchecked")
    public J addText(FontAwesomeLayerText icon) {
        add(icon);
        return (J) this;
    }

    /**
     * Sets the size of the layers.
     *
     * @param size
     * 	the size
     *
     * @return Always this object
     */
    @NotNull
    @SuppressWarnings("unchecked")
    public J setSize(FontAwesomeSizes size) {
        addAttribute("size", size.toString());
        return (J) this;
    }

    /**
     * Spins the layers.
     *
     * @return Always this object
     */
    @NotNull
    @SuppressWarnings("unchecked")
    public J spin() {
        addAttribute("[spin]", "true");
        return (J) this;
    }

    /**
     * Pulses the layers in eight steps.
     *
     * @return Always this object
     */
    @NotNull
    @SuppressWarnings("unchecked")
    public J pulse() {
        addAttribute("[pulse]", "true");
        return (J) this;
    }

    /**
     * Floats the layers to the right.
     *
     * @return Always this object
     */
    @NotNull
    @SuppressWarnings("unchecked")
    public J pullRight() {
        addAttribute("pull", "right");
        return (J) this;
    }

    /**
     * Floats the layers to the left.
     *
     * @return Always this object
     */
    @NotNull
    @SuppressWarnings("unchecked")
    public J pullLeft() {
        addAttribute("pull", "left");
        return (J) this;
    }

    /**
     * Draws a border around the layers.
     *
     * @return Always this object
     */
    @NotNull
    @SuppressWarnings("unchecked")
    public J border() {
        addAttribute("[border]", "true");
        return (J) this;
    }

    /**
     * Inverts the colour of the layers.
     *
     * @return Always this object
     */
    @SuppressWarnings("unchecked")
    public J inverse() {
        addAttribute("[inverse]", "true");
        return (J) this;
    }

    /**
     * Applies inline styles to the layers.
     *
     * @param css
     * 	the styles to apply
     *
     * @return Always this object
     */
    @SuppressWarnings("unchecked")
    public J style(CSSImpl css) {
        addAttribute("[styles]", "{" + css.toString() + "}");
        return (J) this;
    }

    /**
     * Sets the primary colour of duotone layers.
     *
     * @param primary
     * 	a CSS colour
     *
     * @return Always this object
     */
    @SuppressWarnings("unchecked")
    public J primaryColour(String primary) {
        addAttribute("primaryColor", primary);
        return (J) this;
    }

    /**
     * Sets the secondary colour of duotone layers.
     *
     * @param secondary
     * 	a CSS colour
     *
     * @return Always this object
     */
    @SuppressWarnings("unchecked")
    public J secondaryColour(String secondary) {
        addAttribute("secondaryColor", secondary);
        return (J) this;
    }

    /**
     * Gives the layers the fixed width of an icon, so they line up in lists and menus.
     *
     * @return Always this object
     */
    @NotNull
    @SuppressWarnings("unchecked")
    public J fixedWidth() {
        addAttribute("[fixedWidth]", "true");
        return (J) this;
    }

    /**
     * Adds transforms to the layers, appended to any already set.
     *
     * @param transforms
     * 	the transforms to apply
     *
     * @return Always this object
     */
    @SuppressWarnings("unchecked")
    public J transform(FontAwesomeTransforms... transforms) {
        StringBuilder attributeValue =
                new StringBuilder(StringUtils.trimToEmpty(getAttributes().get("data-fa-transform")));
        for (FontAwesomeTransforms transform : transforms) {
            attributeValue.append(transform).append(STRING_SPACE);
        }
        addAttribute("transform", attributeValue.toString());
        return (J) this;
    }
}
