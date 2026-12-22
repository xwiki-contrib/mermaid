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
package org.xwiki.contrib.mermaid.test.ui;

import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.xwiki.contrib.mermaid.test.po.MermaidDiagram;
import org.xwiki.contrib.mermaid.test.po.MermaidPage;
import org.xwiki.edit.test.po.InplaceEditablePage;
import org.xwiki.model.reference.DocumentReference;
import org.xwiki.test.docker.junit5.TestReference;
import org.xwiki.test.docker.junit5.UITest;
import org.xwiki.test.ui.TestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests of the Mermaid Macro.
 *
 * @version $Id$
 */
@UITest
class MermaidIT
{
    private static final String DIAGRAMS = String.join("\n",
        "{{mermaid}}",
        "graph LR",
        "    A[Start] --> B{Decision} --> C[End]",
        "{{/mermaid}}",
        "",
        "{{mermaid}}",
        "not a diagram",
        "{{/mermaid}}",
        "",
        "{{mermaid}}",
        "sequenceDiagram",
        "    Alice->>Bob: Hello Bob",
        "{{/mermaid}}",
        "",
        "{{mermaid}}",
        "  ---",
        "  title: Events",
        "  ---",
        "  eventmodeling",
        "  tf 01 evt Start",
        "{{/mermaid}}");

    // A link showing a section that is collapsed when the page is loaded.
    private static final String HIDDEN_DIAGRAM = String.join("\n",
        "[[Show the diagram>>||anchor=\"hiddenDiagram\" data-toggle=\"collapse\"]]",
        "",
        "(% id=\"hiddenDiagram\" class=\"collapse\" %)(((",
        "{{mermaid}}",
        "graph LR",
        "    A[Start] --> B{Decision} --> C[End]",
        "{{/mermaid}}",
        ")))");

    @BeforeAll
    static void beforeAll(TestUtils setup)
    {
        // A user without script right: the macro needs none. The WYSIWYG editor is the one that edits in place.
        setup.loginAsSuperAdmin();
        setup.createUserAndLogin("MermaidUser", "MermaidPassword", "editor", "Wysiwyg");
    }

    /**
     * Draws the diagrams of a page, an invalid one not preventing the others from being drawn, and draws them again
     * when the page content is updated without reloading the page.
     * <ol>
     * <li>Create a page with four {@code mermaid} macros: a flowchart, an invalid diagram, a sequence diagram and
     * an event modeling diagram (indented, with a title), a type the macro doesn't support.</li>
     * <li>View the page: the flowchart and the sequence diagram are drawn, with their labels (not in bold, which is how
     * the skin styles the elements having the "label" class that Mermaid uses); the invalid diagram is
     * replaced by a message saying it can't be drawn, and the event modeling diagram by a message saying its type
     * isn't supported.</li>
     * <li>Edit the page in place: the diagrams of the edited content are drawn as when viewing the page.</li>
     * <li>Save the page: its content is rendered again, without reloading the page.</li>
     * <li>The diagrams of the new content are drawn as before.</li>
     * </ol>
     */
    @Test
    @Order(1)
    void drawDiagrams(TestUtils setup, TestReference testReference)
    {
        setup.createPage(testReference, DIAGRAMS);
        assertDiagrams(new MermaidPage().getDiagrams());

        InplaceEditablePage editedPage = new InplaceEditablePage().editInplace();
        assertDiagrams(new MermaidPage().getDiagrams());

        editedPage.saveAndView();
        assertDiagrams(new MermaidPage().getDiagrams());
    }

    /**
     * Draws a diagram that isn't displayed when the page is loaded once it is displayed, since its layout depends on
     * the size of its text.
     * <ol>
     * <li>Create a page with a flowchart in a collapsed section, and a link showing that section.</li>
     * <li>View the page, and click the link: the flowchart is drawn at its full size, with its labels.</li>
     * </ol>
     */
    @Test
    @Order(2)
    void drawHiddenDiagram(TestUtils setup, TestReference testReference)
    {
        setup.createPage(new DocumentReference("Hidden", testReference.getLastSpaceReference()), HIDDEN_DIAGRAM);

        List<MermaidDiagram> diagrams = new MermaidPage().clickLink("Show the diagram").getDiagrams();
        assertEquals(1, diagrams.size());
        MermaidDiagram flowchart = diagrams.get(0);
        assertFalse(flowchart.isInvalid());
        assertTrue(flowchart.getText().contains("Decision"), flowchart.getText());
        // A flowchart drawn while hidden is an empty drawing, 16 pixels wide.
        assertTrue(flowchart.getWidth() > 100, "Width: " + flowchart.getWidth());
    }

    private void assertDiagrams(List<MermaidDiagram> diagrams)
    {
        assertEquals(4, diagrams.size());

        MermaidDiagram flowchart = diagrams.get(0);
        assertFalse(flowchart.isInvalid());
        String flowchartText = flowchart.getText();
        assertTrue(
            flowchartText.contains("Start") && flowchartText.contains("Decision") && flowchartText.contains("End"),
            flowchartText);
        assertFalse(flowchart.isLabelBold("Start"));

        MermaidDiagram invalid = diagrams.get(1);
        assertTrue(invalid.isInvalid());
        assertTrue(invalid.getText().startsWith("Failed to draw the diagram: "), invalid.getText());

        MermaidDiagram sequenceDiagram = diagrams.get(2);
        assertFalse(sequenceDiagram.isInvalid());
        assertTrue(sequenceDiagram.getText().contains("Hello Bob"), sequenceDiagram.getText());

        MermaidDiagram unsupported = diagrams.get(3);
        assertTrue(unsupported.isInvalid());
        assertEquals("The eventmodeling diagram type isn't supported.", unsupported.getText());
    }
}
