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

import java.util.List;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
import org.xwiki.test.ui.po.ViewPage;

/**
 * A page displaying diagrams of the Mermaid Macro.
 *
 * @version $Id$
 * @since 2.0.0
 */
public class MermaidPage extends ViewPage
{
    /**
     * @return the diagrams of the page, once mermaid.js has drawn them
     */
    public List<MermaidDiagram> getDiagrams()
    {
        return getDriver().findElementsWithoutWaiting(By.className("xwiki-mermaid-diagram")).stream()
            .map(MermaidDiagram::new).map(MermaidDiagram::waitUntilDrawn).collect(Collectors.toList());
    }

    /**
     * Clicks a link of the page content, such as one showing a collapsed section.
     *
     * @param label the label of the link
     * @return this page
     */
    public MermaidPage clickLink(String label)
    {
        getDriver().findElement(By.id("xwikicontent")).findElement(By.linkText(label)).click();
        return this;
    }
}
