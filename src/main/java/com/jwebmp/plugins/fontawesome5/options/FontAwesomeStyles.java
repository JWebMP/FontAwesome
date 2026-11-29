package com.jwebmp.plugins.fontawesome5.options;

import com.jwebmp.core.base.interfaces.ICssClassName;

public enum FontAwesomeStyles implements ICssClassName, IFontAwesomeStyle<FontAwesomeStyles> {
    Classic("fac", "classic"),
    Duotone("fad", "duotone"),
    Brand("fab", "brand"),
    Filled("far", "filled");

    private String angularText;
    private String familyName;

    FontAwesomeStyles(String angularText, String familyName) {
        this.angularText = angularText;
        this.familyName = familyName;
    }

    @Override
    public String getAngularText() {
        return angularText;
    }

    @Override
    public String getFamilyName() {
        return familyName;
    }

    @Override
    public String toString() {
        return familyName;
    }
}
