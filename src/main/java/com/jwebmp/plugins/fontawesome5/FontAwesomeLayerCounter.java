package com.jwebmp.plugins.fontawesome5;

import com.jwebmp.core.base.angular.client.annotations.references.NgImportModule;
import com.jwebmp.core.base.angular.client.annotations.references.NgImportReference;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.plugins.fontawesome5.options.FontAwesomeTransforms;
import jakarta.validation.constraints.NotNull;
import org.apache.commons.lang3.StringUtils;

import java.util.Set;

import static com.guicedee.modules.services.jsonrepresentation.json.StaticStrings.STRING_SPACE;

@NgImportReference(value = "FaLayersCounterComponent", reference = "@fortawesome/angular-fontawesome")
@NgImportModule("FaLayersCounterComponent")
public class FontAwesomeLayerCounter<J extends FontAwesomeLayerCounter<J>> extends DivSimple<J>
        implements INgComponent<J> {
    /**
     * Creates a layers counter, the {@code fa-layers-counter} component, which shows a number or short text on a layered icon.
     */
    public FontAwesomeLayerCounter() {
        setTag("fa-layers-counter");
    }

    @Override
    public @NotNull J setText(String text) {
        addAttribute("content", text);
        return (J) this;
    }

    /**
     * Adds transforms to the counter, appended to any already set.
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
