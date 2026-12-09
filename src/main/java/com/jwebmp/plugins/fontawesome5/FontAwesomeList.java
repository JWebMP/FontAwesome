package com.jwebmp.plugins.fontawesome5;

import com.jwebmp.core.base.html.List;
import com.jwebmp.core.base.html.ListItem;
import com.jwebmp.core.base.html.Span;
import com.jwebmp.core.base.html.interfaces.AttributeDefinitions;
import com.jwebmp.core.base.html.interfaces.children.ListChildren;
import com.jwebmp.core.base.html.interfaces.events.GlobalEvents;
import com.jwebmp.core.base.interfaces.IComponentHierarchyBase;
import com.jwebmp.plugins.fontawesome5.options.FontAwesomeDisplayOptions;

/**
 * A List styled with Font Awesome Icons
 */
public class FontAwesomeList<
                J extends FontAwesomeList<J, A, E>, A extends Enum<?> & AttributeDefinitions, E extends GlobalEvents>
        extends List<ListChildren, A, E, J> {

    /**
     * Creates an unordered list styled for Font Awesome icons.
     */
    public FontAwesomeList() {
        this(false);
    }

    /**
     * Creates a list styled for Font Awesome icons.
     *
     * @param orderedList
     * 	true for an ordered list
     */
    public FontAwesomeList(boolean orderedList) {
        super(orderedList);
        addClass(FontAwesomeDisplayOptions.List);
        addStyle("margin-bottom:0px;");
    }

    /**
     * Adds a list item with the icon as its bullet.
     *
     * @param textToAdd
     * 	the item text
     * @param icon
     * 	the icon shown before the text
     *
     * @return Always this object
     */
    public J addItem(String textToAdd, FontAwesome<?> icon) {
        ListItem<?> li = new ListItem<>();
        Span<IComponentHierarchyBase<?, ?>, ?, ?> span = new Span<>();
        span.addClass(FontAwesomeDisplayOptions.ListItem);
        span.add(icon);
        li.add(span);
        li.setRenderTextBeforeChildren(false);
        li.setText(textToAdd);
        add(li);
        //noinspection unchecked
        return (J) this;
    }

    /**
     * Adds a list item with the icon bullet wrapper but no icon yet.
     *
     * @param textToAdd
     * 	the item text
     *
     * @return the new item
     */
    public ListItem<?> addItem(String textToAdd) {
        ListItem<?> li = new ListItem<>();
        Span<IComponentHierarchyBase<?, ?>, ?, ?> span = new Span<>();
        span.addClass(FontAwesomeDisplayOptions.ListItem);
        li.add(span);
        li.setRenderTextBeforeChildren(false);
        li.setText(textToAdd);
        add(li);
        return li;
    }
}
