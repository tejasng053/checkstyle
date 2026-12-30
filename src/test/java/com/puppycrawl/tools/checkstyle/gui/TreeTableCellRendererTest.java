///////////////////////////////////////////////////////////////////////////////////////////////
// checkstyle: Checks Java source code and other text files for adherence to a set of rules.
// Copyright (C) 2001-2026 the original author or authors.
//
// This library is free software; you can redistribute it and/or
// modify it under the terms of the GNU Lesser General Public
// License as published by the Free Software Foundation; either
// version 2.1 of the License, or (at your option) any later version.
//
// This library is distributed in the hope that it will be useful,
// but WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
// Lesser General Public License for more details.
//
// You should have received a copy of the GNU Lesser General Public
// License along with this library; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA
///////////////////////////////////////////////////////////////////////////////////////////////

package com.puppycrawl.tools.checkstyle.gui;

import static com.google.common.truth.Truth.assertWithMessage;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;

import javax.swing.UIManager;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.TreeCellRenderer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractGuiTestSupport;

public class TreeTableCellRendererTest extends AbstractGuiTestSupport {

    private TreeTable treeTable;

    private TreeTableCellRenderer renderer;

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/gui/treetable";
    }

    @BeforeEach
    public void prepare() throws Exception {
        final MainFrameModel model = new MainFrameModel();
        model.openFile(new File(getPath("InputTreeTable.java")));
        treeTable = new TreeTable(model.getParseTreeTableModel());
        renderer = (TreeTableCellRenderer) treeTable.getTree();
    }

    /**
     * A default cell renderer gets the selection colors of the table.
     * This test checks the state of a Swing renderer, not violations,
     * so a verify method can not be used.
     */
    @Test
    public void testUpdateUiUsesTableSelectionColors() {
        final DefaultTreeCellRenderer cellRenderer = new DefaultTreeCellRenderer();
        cellRenderer.setBorderSelectionColor(Color.RED);
        cellRenderer.setTextSelectionColor(Color.RED);
        cellRenderer.setBackgroundSelectionColor(Color.RED);
        renderer.setCellRenderer(cellRenderer);

        renderer.updateUI();

        assertWithMessage("Border selection color")
                .that(cellRenderer.getBorderSelectionColor())
                .isNull();
        assertWithMessage("Text selection color")
                .that(cellRenderer.getTextSelectionColor())
                .isEqualTo(UIManager.getColor("Table.selectionForeground"));
        assertWithMessage("Background selection color")
                .that(cellRenderer.getBackgroundSelectionColor())
                .isEqualTo(UIManager.getColor("Table.selectionBackground"));
    }

    /**
     * A renderer that is not a default one is left as it is.
     * This test checks the state of a Swing renderer, not violations,
     * so a verify method can not be used.
     */
    @Test
    public void testUpdateUiKeepsCustomCellRenderer() {
        final TreeCellRenderer cellRenderer =
                (tree, value, selected, expanded, leaf, row, hasFocus) -> treeTable;
        renderer.setCellRenderer(cellRenderer);

        renderer.updateUI();

        assertWithMessage("Custom cell renderer should be kept")
                .that(renderer.getCellRenderer())
                .isSameInstanceAs(cellRenderer);
    }

    /**
     * A new row height of the tree is set on the table.
     * This test checks the state of a Swing renderer, not violations,
     * so a verify method can not be used.
     */
    @Test
    public void testRowHeightIsForwardedToTable() {
        final int newRowHeight = treeTable.getRowHeight() + 5;

        renderer.setRowHeight(newRowHeight);

        assertWithMessage("Row height of the tree")
                .that(renderer.getRowHeight())
                .isEqualTo(newRowHeight);
        assertWithMessage("Row height of the table")
                .that(treeTable.getRowHeight())
                .isEqualTo(newRowHeight);
    }

    /**
     * A new row height of the table is set on the tree.
     * This test checks the state of a Swing renderer, not violations,
     * so a verify method can not be used.
     */
    @Test
    public void testRowHeightIsTakenFromTable() {
        final int newRowHeight = treeTable.getRowHeight() + 5;

        treeTable.setRowHeight(newRowHeight);

        assertWithMessage("Row height of the tree")
                .that(renderer.getRowHeight())
                .isEqualTo(newRowHeight);
        assertWithMessage("Row height of the table")
                .that(treeTable.getRowHeight())
                .isEqualTo(newRowHeight);
    }

    /**
     * The look and feel can set the row height before the table is known.
     * This test checks the state of a Swing renderer, not violations,
     * so a verify method can not be used.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void testRowHeightOfLookAndFeelIsUsed() throws Exception {
        final int lookAndFeelRowHeight = 42;
        final Object originalRowHeight = UIManager.put("Tree.rowHeight", lookAndFeelRowHeight);
        try {
            prepare();

            assertWithMessage("Row height of the tree")
                    .that(renderer.getRowHeight())
                    .isEqualTo(lookAndFeelRowHeight);
        }
        finally {
            UIManager.put("Tree.rowHeight", originalRowHeight);
        }
    }

    /**
     * A row height that is not positive changes nothing.
     * This test checks the state of a Swing renderer, not violations,
     * so a verify method can not be used.
     */
    @Test
    public void testNonPositiveRowHeightIsIgnored() {
        final int rowHeight = treeTable.getRowHeight();

        renderer.setRowHeight(0);

        assertWithMessage("Row height of the tree")
                .that(renderer.getRowHeight())
                .isEqualTo(rowHeight);
        assertWithMessage("Row height of the table")
                .that(treeTable.getRowHeight())
                .isEqualTo(rowHeight);
    }

    /**
     * The renderer is always as tall as the table and starts at its top.
     * This test checks the state of a Swing renderer, not violations,
     * so a verify method can not be used.
     */
    @Test
    public void testBoundsMatchTableHeight() {
        treeTable.setSize(200, 300);

        renderer.setBounds(10, 20, 30, 40);

        assertWithMessage("Left position")
                .that(renderer.getX())
                .isEqualTo(10);
        assertWithMessage("Top position")
                .that(renderer.getY())
                .isEqualTo(0);
        assertWithMessage("Width")
                .that(renderer.getWidth())
                .isEqualTo(30);
        assertWithMessage("Height should match the table")
                .that(renderer.getHeight())
                .isEqualTo(300);
    }

    /**
     * The background color follows the selection of the row.
     * This test checks the state of a Swing renderer, not violations,
     * so a verify method can not be used.
     */
    @Test
    public void testBackgroundDependsOnSelection() {
        assertWithMessage("Renderer component")
                .that(treeTable.getCellRenderer(0, 0)
                        .getTableCellRendererComponent(treeTable, null, true, false, 0, 0))
                .isSameInstanceAs(renderer);
        assertWithMessage("Background of the selected row")
                .that(renderer.getBackground())
                .isEqualTo(UIManager.getColor("Table.selectionBackground"));

        renderer.getTableCellRendererComponent(treeTable, null, false, false, 0, 0);

        assertWithMessage("Background of the row that is not selected")
                .that(renderer.getBackground())
                .isEqualTo(UIManager.getColor("Table.background"));
    }

    /**
     * The requested row is painted at the top of the cell.
     * This test checks the state of a Swing renderer, not violations,
     * so a verify method can not be used.
     */
    @Test
    public void testPaintMovesRequestedRowToTop() {
        final int row = 2;
        renderer.getTableCellRendererComponent(treeTable, null, false, false, row, 0);
        final BufferedImage image = new BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB);
        final Graphics2D graphics = image.createGraphics();

        renderer.paint(graphics);

        assertWithMessage("Graphics should be moved up by the height of the previous rows")
                .that(graphics.getTransform().getTranslateY())
                .isEqualTo((double) -row * renderer.getRowHeight());
        graphics.dispose();
    }

}
