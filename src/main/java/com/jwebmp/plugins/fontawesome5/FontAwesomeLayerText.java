package com.jwebmp.plugins.fontawesome5;

import com.jwebmp.core.base.angular.client.annotations.references.NgImportModule;
import com.jwebmp.core.base.angular.client.annotations.references.NgImportReference;
import com.jwebmp.core.base.html.*;
import com.jwebmp.plugins.fontawesome5.options.*;
import jakarta.validation.constraints.*;
import org.apache.commons.lang3.*;

import static com.guicedee.modules.services.jsonrepresentation.json.StaticStrings.*;

@NgImportReference(value = "FaLayersTextComponent", reference = "@fortawesome/angular-fontawesome")
@NgImportModule("FaLayersTextComponent")
public class FontAwesomeLayerText<J extends FontAwesomeLayerText<J>> extends DivSimple<J> {
    /**
     * Creates a layers text, the {@code fa-layers-text} component, which shows text on a layered icon.
     */
    public FontAwesomeLayerText() {
        setTag("fa-layers-text");
    }

    @Override
    public @NotNull J setText(String text) {
        addAttribute("content", text);
        return (J) this;
    }

    /**
     * Adds transforms to the text, appended to any already set.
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
