package com.jwebmp.plugins.fontawesome5;

import com.jwebmp.plugins.fontawesome5.options.IconFamily;
import com.jwebmp.plugins.fontawesome5.options.IconVariant;

import java.util.Set;

/** An icon from a versioned family catalog, including its available styles. */
public interface IFontAwesomeCatalogIcon extends IFontAwesomeIcon {
    /**
     * The icon family this catalog belongs to.
     *
     * @return the family
     */
    IconFamily getFamily();

    /**
     * The default style (weight) of the icon in this catalog.
     *
     * @return the variant
     */
    IconVariant getVariant();

    /**
     * All styles (weights) this icon is available in within the catalog.
     *
     * @return an unmodifiable set of variants
     */
    Set<IconVariant> getSupportedVariants();

    /**
     * Checks that the icon exists in the given style.
     *
     * @param variant
     * 	the style to check
     *
     * @return the same variant
     * @throws IllegalArgumentException
     * 	when the icon is not available in that style
     */
    default IconVariant requireVariant(IconVariant variant) {
        if (!getSupportedVariants().contains(variant)) {
            throw new IllegalArgumentException(getFamily() + " does not contain " + name() + " in " + variant);
        }
        return variant;
    }

    @Override
    default String toAngularIconAttributeName() {
        return name().replace("$", "").replace('_', '-');
    }

    @Override
    default String toAngularIcon() {
        StringBuilder result = new StringBuilder("fa");
        for (String part : toAngularIconAttributeName().split("-")) {
            result.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return result.toString();
    }
}
