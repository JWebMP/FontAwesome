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

import com.jwebmp.core.base.ComponentHierarchyBase;
import com.jwebmp.core.base.angular.client.annotations.references.NgImportModule;
import com.jwebmp.core.base.angular.client.annotations.references.NgImportReference;
import com.jwebmp.core.base.angular.client.services.interfaces.AnnotationUtils;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.core.base.html.Italic;
import com.jwebmp.core.base.interfaces.IComponentHierarchyBase;
import com.jwebmp.core.base.interfaces.IIcon;
import com.jwebmp.core.htmlbuilder.css.CSSImpl;
import com.jwebmp.core.plugins.ComponentInformation;
import com.jwebmp.plugins.fontawesome5.config.FontAwesome5PageConfigurator;
import com.jwebmp.plugins.fontawesome5.icons.FontAwesomeBrandIcons;
import com.jwebmp.plugins.fontawesome5.options.FontAwesomeSizes;
import com.jwebmp.plugins.fontawesome5.options.FontAwesomeStyles;
import com.jwebmp.plugins.fontawesome5.options.FontAwesomeTransforms;
import jakarta.validation.constraints.NotNull;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

import static com.guicedee.modules.services.jsonrepresentation.json.StaticStrings.STRING_SPACE;
import static com.jwebmp.core.base.angular.client.services.interfaces.AnnotationUtils.getNgImportReference;

/**
 * A Font Awesome icon: the {@code fa-icon} Angular component of {@code @fortawesome/angular-fontawesome}, rendered as an
 * {@code <i>}-based JWebMP element (<a href="https://html.spec.whatwg.org/multipage/text-level-semantics.html#the-i-element">WHATWG
 * HTML, the i element</a>). The icon definition is imported from the npm package of its catalog and registered with the
 * {@code FaIconLibrary}; the {@code [icon]} input is the style prefix and icon name. See the
 * <a href="https://docs.fontawesome.com/web/use-with/angular">Font Awesome Angular documentation</a>.
 * <p>
 * Without a style the icon is classic, or brand for brand icons.
 *
 * @param <J>
 * 		Always this type
 * @author GedMarc
 * @version 1.0
 * @since 21 May 2016
 */
@SuppressWarnings("unused")
@ComponentInformation(name = "Font Awesome 5", description = "The font awesome tag", url = "www.fontawesome.com")
@NgImportReference(value = "FaIconLibrary", reference = "@fortawesome/angular-fontawesome")
@NgImportReference(value = "FaIconComponent", reference = "@fortawesome/angular-fontawesome")
@NgImportModule("FaIconComponent")
public class FontAwesome<J extends FontAwesome<J>> extends Italic<J>
        implements IFontAwesome<J>, IIcon<IComponentHierarchyBase<?, ?>, J>, INgComponent<J> {
    private FontAwesomeStyles style;
    private IFontAwesomeIcon icon;

    /**
     * Construct a new instant of a font awesome icon
     *
     * @param icon
     */
    public FontAwesome(FontAwesomeStyles style, IFontAwesomeIcon icon) {
        this();
        this.style = style;
        this.icon = icon;
    }

    /**
     * A blank no icon italic tag
     */
    public FontAwesome() {
        setTag("fa-icon");
    }

    /**
     * The style that applies: the chosen style or, when none was chosen, brand for brand icons and classic otherwise.
     */
    private FontAwesomeStyles effectiveStyle() {
        if (style != null) {
            return style;
        }
        return icon instanceof FontAwesomeBrandIcons ? FontAwesomeStyles.Brand : FontAwesomeStyles.Classic;
    }

    /**
     * The identifier the icon definition is imported as in the generated Angular code: the style prefix followed by the
     * definition name, for example {@code fasfaUtensils}.
     *
     * @return the TypeScript identifier of the icon definition
     */
    public String getFieldIdentifier() {
        if (icon == null) {
            return "";
        }
        if (icon instanceof IFontAwesomeFreeIcon freeIcon) {
            return freeIcon.getAngularPrefix() + icon.toAngularIcon();
        }
        return effectiveStyle().getAngularText() + icon.toAngularIcon();
    }

    @Override
    protected void init() {
        List<NgImportReference> out = INgComponent.super.getAllImportAnnotations();
        if (icon != null) {
            String iconPackage = icon instanceof IFontAwesomeFreeIcon freeIcon
                    ? freeIcon.getNpmPackage()
                    : FontAwesome5PageConfigurator.tsDependencies.get(effectiveStyle());
            if (icon instanceof IFontAwesomeFreeIcon freeIcon) {
                addConfiguration(AnnotationUtils.getTsDependency(
                        iconPackage, "^7.3.1", "fontawesome-free-" + freeIcon.getVariant()));
            } else if (iconPackage != null && iconPackage.startsWith("@fortawesome/free-")) {
                // a legacy constant: the package of its style has to be installed too, whether or not a family was enabled
                addConfiguration(AnnotationUtils.getTsDependency(
                        iconPackage, "^7.3.1", "fontawesome-free-" + iconPackage.substring("@fortawesome/free-".length()).replace("-svg-icons", "")));
            }
            out.add(getNgImportReference(icon.toAngularIcon() + " as " + getFieldIdentifier(), iconPackage));
        }
        for (NgImportReference ngImportReference : out) {
            addConfiguration(
                    AnnotationUtils.getNgImportReference(ngImportReference.value(), ngImportReference.reference()));
        }
        addConfiguration(AnnotationUtils.getNgImportReference("FaIconComponent", "@fortawesome/angular-fontawesome"));
        addConfiguration(AnnotationUtils.getNgImportReference("FaIconLibrary", "@fortawesome/angular-fontawesome"));

        addConfiguration(AnnotationUtils.getNgConstructorParameter("library: FaIconLibrary", false, true, false));
        super.init();
    }

    /**
     * Inserts the icon and style classes
     */
    @Override
    protected void preConfigure() {
        if (!isConfigured()) {
            if (icon != null && FontAwesomeBrandIcons.class.isAssignableFrom(icon.getClass()) && style == null) {
                style = FontAwesomeStyles.Brand;
            }
            if (style == null) {
                style = FontAwesomeStyles.Classic;
            }
            if (icon == null) {
                // fa-icon throws at run time when it has no icon, so an icon-less element is a plain empty <i>
                setTag("i");
            }
            if (icon != null) {
                addConfiguration(AnnotationUtils.getNgConstructorBody(
                        " library.addIcons(" + getFieldIdentifier() + ");", false, true));
            }
            if (icon != null) {
                String prefix = icon instanceof IFontAwesomeFreeIcon freeIcon
                        ? freeIcon.getAngularPrefix()
                        : style.getAngularText();
                addAttribute("[icon]", "['" + prefix + "','" + icon.toAngularIconAttributeName() + "']");
                // addAttribute("[icon]", icon.toAngularIcon());
            }
            if (!(icon instanceof IFontAwesomeFreeIcon) && style == FontAwesomeStyles.Duotone) {
                setTag("fa-duotone-icon");
                addConfiguration(AnnotationUtils.getNgImportReference(
                        "FaDuotoneIconComponent", "@fortawesome/angular-fontawesome"));
                addConfiguration(AnnotationUtils.getNgImportModule("FaDuotoneIconComponent"));
            }
        }
        super.preConfigure();
    }

    /**
     * Creates a new icon with the given icon and size in the solid format
     *
     * @param icon The icon to apply
     * @param size The size to use
     * @return The new font awesome icon
     */
    public static FontAwesome<?> icon(IFontAwesomeIcon icon, FontAwesomeSizes size) {
        return new FontAwesome<>().setSize(size).setIcon(icon).setStyle(FontAwesomeStyles.Classic);
    }

    @Override
    @SuppressWarnings("unchecked")
    @NotNull
    public @org.jspecify.annotations.NonNull J setSize(FontAwesomeSizes size) {
        addAttribute("size", size.toString());
        return (J) this;
    }

    @Override
    @SuppressWarnings("unchecked")
    @NotNull
    public J spin() {
        addAttribute("animation", "spin");
        return (J) this;
    }

    @Override
    @SuppressWarnings("unchecked")
    @NotNull
    public J pulse() {
        addAttribute("animation", "pulse");
        return (J) this;
    }

    @Override
    @SuppressWarnings("unchecked")
    @NotNull
    public J pullRight() {
        addAttribute("pull", "right");
        return (J) this;
    }

    @Override
    @SuppressWarnings("unchecked")
    @NotNull
    public J pullLeft() {
        addAttribute("pull", "left");
        return (J) this;
    }

    @Override
    @SuppressWarnings("unchecked")
    @NotNull
    public J border() {
        addAttribute("[border]", "true");
        return (J) this;
    }

    /**
     * Inverts the icon colour ({@code inverse} input of {@code fa-icon}).
     *
     * @return Always this object
     */
    public J inverse() {
        addAttribute("[inverse]", "true");
        return (J) this;
    }

    /**
     * Applies inline styles to the icon through the {@code styles} input of {@code fa-icon}.
     *
     * @param css
     * 	the styles to apply
     *
     * @return Always this object
     */
    public J style(CSSImpl css) {
        addAttribute("[styles]", "{" + css.toString() + "}");
        return (J) this;
    }

    /**
     * Sets the primary colour of a duotone icon ({@code primaryColor} input).
     *
     * @param primary
     * 	a CSS colour
     *
     * @return Always this object
     */
    public J primaryColour(String primary) {
        addAttribute("primaryColor", primary);
        return (J) this;
    }

    /**
     * Sets the secondary colour of a duotone icon ({@code secondaryColor} input).
     *
     * @param secondary
     * 	a CSS colour
     *
     * @return Always this object
     */
    public J secondaryColour(String secondary) {
        addAttribute("secondaryColor", secondary);
        return (J) this;
    }

    @Override
    @SuppressWarnings("unchecked")
    @NotNull
    public J fixedWidth() {
        addAttribute("[fixedWidth]", "true");
        return (J) this;
    }

    @Override
    @SuppressWarnings("unchecked")
    @NotNull
    public J transform(FontAwesomeTransforms... transforms) {
        StringBuilder attributeValue =
                new StringBuilder(StringUtils.trimToEmpty(getAttributes().get("data-fa-transform")));
        for (FontAwesomeTransforms transform : transforms) {
            attributeValue.append(transform).append(STRING_SPACE);
        }
        addAttribute("transform", attributeValue.toString());
        return (J) this;
    }

    @Override
    public FontAwesomeStyles getStyle() {
        return style;
    }

    @Override
    @SuppressWarnings("unchecked")
    @NotNull
    public @org.jspecify.annotations.NonNull J setStyle(FontAwesomeStyles style) {
        this.style = style;
        return (J) this;
    }

    @Override
    public IFontAwesomeIcon getIcon() {
        return icon;
    }

    @Override
    @SuppressWarnings("unchecked")
    @NotNull
    public @org.jspecify.annotations.NonNull J setIcon(IFontAwesomeIcon icon) {
        this.icon = icon;
        return (J) this;
    }

    /**
     * Creates a new icon with the given icon and size in the solid format
     *
     * @param icon   The icon to apply
     * @param styles The size to use
     * @return The new font awesome icon
     */
    public static FontAwesome<?> icon(IFontAwesomeIcon icon, FontAwesomeStyles styles) {
        return new FontAwesome<>().setIcon(icon).setStyle(styles);
    }

    /**
     * Creates a new icon with the given icon and size in the solid format
     *
     * @param icon The icon to apply
     * @param size The size to use
     * @return The new font awesome icon
     */
    public static FontAwesome<?> icon(IFontAwesomeIcon icon, FontAwesomeSizes size, FontAwesomeStyles styles) {
        return new FontAwesome<>().setSize(size).setIcon(icon).setStyle(styles);
    }

    /**
     * Creates a new icon with the given icon and size in the solid format
     *
     * @param icon The icon to apply
     * @return The new font awesome icon
     */
    public static String iconString(IFontAwesomeIcon icon) {
        return new FontAwesome<>()
                .setIcon(icon)
                .setStyle(FontAwesomeStyles.Classic)
                .setTiny(true)
                .toString(0);
    }

    /**
     * Creates a new icon with the given icon and size in the solid format
     *
     * @param icon   The icon to apply
     * @param styles The size to use
     * @return The new font awesome icon
     */
    public static String iconString(IFontAwesomeIcon icon, FontAwesomeStyles styles) {
        return new FontAwesome<>().setIcon(icon).setStyle(styles).setTiny(true).toString(0);
    }

    /**
     * Creates a new icon with the given icon and size in the solid format
     *
     * @param icon The icon to apply
     * @param size The size to use
     * @return The new font awesome icon
     */
    public static String iconString(IFontAwesomeIcon icon, FontAwesomeSizes size, FontAwesomeStyles styles) {
        return new FontAwesome<>()
                .setSize(size)
                .setIcon(icon)
                .setStyle(styles)
                .setTiny(true)
                .toString(0);
    }

    /**
     * Creates a new icon with the given icon and size in the solid format
     *
     * @param icon The icon to apply
     * @return The new font awesome icon
     */
    public static FontAwesome<?> icon(IFontAwesomeIcon icon) {
        return new FontAwesome<>().setIcon(icon).setStyle(FontAwesomeStyles.Classic);
    }

    /**
     * A smaller neater option for Font Awesome
     *
     * @return
     */
    public IFontAwesome<?> asMe() {
        return this;
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }

    @Override
    public boolean equals(Object o) {
        return false;
    }

    @Override
    public String getClassName() {
        return this.style + " " + this.icon;
    }

    @Override
    public ComponentHierarchyBase<?, ?, ?, ?, ?> getIconComponent() {
        return this;
    }
}
