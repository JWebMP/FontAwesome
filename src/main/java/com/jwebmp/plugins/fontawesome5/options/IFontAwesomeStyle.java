package com.jwebmp.plugins.fontawesome5.options;

public interface IFontAwesomeStyle<J extends Enum<J> & IFontAwesomeStyle<J>> {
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
