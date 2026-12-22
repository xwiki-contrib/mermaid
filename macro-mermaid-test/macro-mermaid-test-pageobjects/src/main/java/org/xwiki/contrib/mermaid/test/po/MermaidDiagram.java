/*
 * See the NOTICE file distributed with this work for additional
 * information regarding copyright ownership.
 *
 * This is free software; you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as
 * published by the Free Software Foundation; either version 2.1 of
 * the License, or (at your option) any later version.
 *
 * This software is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with this software; if not, write to the Free
 * Software Foundation, Inc., 51 Franklin St, Fifth Floor, Boston, MA
 * 02110-1301 USA, or see the FSF site: http://www.fsf.org.
 */
package org.xwiki.contrib.mermaid.test.po;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.xwiki.test.ui.po.BaseElement;

/**
 * A diagram of the Mermaid Macro.
 *
 * @version $Id$
 * @since 2.0.0
 */
public class MermaidDiagram extends BaseElement
{
    // Mermaid draws a diagram in a temporary element, then replaces the content of the container with the drawing.
    private static final By DRAWING = By.xpath("./*[local-name()='svg']");

    private static final By ERROR = By.xpath("./div[contains(@class, 'errormessage')]");

    private static final int BOLD = 600;

    private final WebElement container;

    /**
     * @param container the element holding the diagram
     */
    public MermaidDiagram(WebElement container)
    {
        this.container = container;
    }

    /**
     * Waits until the diagram is drawn, or the message saying that it can't be drawn is displayed.
     *
     * @return this diagram
     */
    public MermaidDiagram waitUntilDrawn()
    {
        getDriver().waitUntilCondition(driver -> isInvalid()
            || getDriver().hasElementWithoutWaiting(this.container, DRAWING));
        return this;
    }

    /**
     * @return {@code true} if a message says that the diagram can't be drawn, instead of the diagram
     */
    public boolean isInvalid()
    {
        return getDriver().hasElementWithoutWaiting(this.container, ERROR);
    }

    /**
     * @return the text of the drawn diagram, or of the message saying that it can't be drawn
     */
    public String getText()
    {
        return getDriver().findElementWithoutWaiting(this.container, isInvalid() ? ERROR : DRAWING).getText();
    }

    /**
     * @param label the text of a node label of the drawn diagram
     * @return {@code true} if the label is displayed in bold
     */
    public boolean isLabelBold(String label)
    {
        WebElement element = getDriver().findElementWithoutWaiting(this.container,
            By.xpath(".//*[contains(@class, 'nodeLabel') and normalize-space(.) = '" + label + "']"));
        return Integer.parseInt(element.getCssValue("font-weight")) >= BOLD;
    }

    /**
     * @return {@code true} if the diagram can get the keyboard focus
     */
    public boolean isFocusable()
    {
        return Integer.parseInt(this.container.getDomProperty("tabIndex")) >= 0;
    }

    /**
     * @return {@code true} if the diagram is wider than the space it is displayed in, and can get the focus so that it
     *     can be scrolled with the keyboard
     */
    public boolean isKeyboardScrollable()
    {
        return Integer.parseInt(this.container.getDomProperty("scrollWidth"))
            > Integer.parseInt(this.container.getDomProperty("clientWidth")) && isFocusable();
    }

    /**
     * @return the width of the drawn diagram, in pixels
     */
    public int getWidth()
    {
        return getDriver().findElementWithoutWaiting(this.container, DRAWING).getSize().getWidth();
    }
}
