package com.jwebmp.plugins.fontawesome5.options;

public interface IFontAwesomeFamilies<J extends Enum<J> & IFontAwesomeFamilies<J>> {
    /**
     * The prefix used in the {@code [icon]} input of {@code fa-icon}.
     *
     * @return the prefix
     */
    String getAngularText();

    /**
     * The Font Awesome family name.
     *
     * @return the family name
     */
    String getFamilyName();
}
