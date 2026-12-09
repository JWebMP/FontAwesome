package com.jwebmp.plugins.fontawesome5;

import com.jwebmp.core.base.interfaces.ICssClassName;

import java.io.Serializable;
import java.util.regex.*;

/**
 * An icon of the Font Awesome icon sets, identified by its constant name. The default methods derive the names the
 * Angular code generation needs.
 */
public interface IFontAwesomeIcon extends ICssClassName {
    /**
     * The Java constant name of the icon; underscores stand for the dashes of the Font Awesome name and a leading dollar
     * sign escapes names that are not legal identifiers.
     *
     * @return the constant name
     */
    String name();

    /**
     * The name of the icon definition exported by the {@code @fortawesome/*-svg-icons} packages: {@code fa} followed by
     * the dash separated icon name in Pascal case, with digit groups kept together, for example {@code faArrowDown19}
     * for {@code arrow_down_1_9}.
     *
     * @return the exported definition name
     */
    default String toAngularIcon() {
        StringBuilder result = new StringBuilder("fa");
        for (String part : name().replace("$", "").split("_")) {
            if (!part.isEmpty()) {
                result.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
            }
        }
        return result.toString();
    }

    /**
     * The icon name as used in the {@code [icon]} attribute of {@code fa-icon}: the constant name without the keyword
     * escape and with dashes instead of underscores, for example {@code arrow-down-1-9}.
     *
     * @return the attribute form of the icon name
     */
    default String toAngularIconAttributeName() {
        String str = name().replace("$", "");
        str = str.replace('_', '-');
        return str;
    }
}
