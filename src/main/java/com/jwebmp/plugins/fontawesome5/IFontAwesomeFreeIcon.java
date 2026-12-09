package com.jwebmp.plugins.fontawesome5;

/** Exact membership in one of the free Solid, Regular or Brands catalogs. */
public interface IFontAwesomeFreeIcon extends IFontAwesomeCatalogIcon {
    /**
     * The Font Awesome style prefix of the icon: {@code fas}, {@code far} or {@code fab}.
     *
     * @return the prefix
     */
    default String getAngularPrefix() {
        return switch (getVariant()) {
            case Solid -> "fas";
            case Regular -> "far";
            case Brands -> "fab";
            default -> throw new IllegalStateException("Not a free style: " + getVariant());
        };
    }

    /**
     * The npm package that exports the icon definition, for example {@code @fortawesome/free-solid-svg-icons}.
     *
     * @return the package name
     */
    default String getNpmPackage() {
        return "@fortawesome/free-" + getVariant() + "-svg-icons";
    }
}
