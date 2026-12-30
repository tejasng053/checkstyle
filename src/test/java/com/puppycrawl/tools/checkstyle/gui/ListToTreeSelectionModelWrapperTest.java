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

import java.io.File;

import javax.swing.JTextArea;
import javax.swing.JTree;
import javax.swing.ListSelectionModel;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractGuiTestSupport;

public class ListToTreeSelectionModelWrapperTest extends AbstractGuiTestSupport {

    private JTree tree;

    private ListSelectionModel listSelectionModel;

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/gui/treetable";
    }

    @BeforeEach
    public void prepare() throws Exception {
        final MainFrameModel model = new MainFrameModel();
        model.openFile(new File(getPath("InputTreeTable.java")));
        final TreeTable treeTable = new TreeTable(model.getParseTreeTableModel());
        treeTable.setEditor(new JTextArea(model.getText()));
        tree = treeTable.getTree();
        tree.expandRow(0);
        listSelectionModel = treeTable.getSelectionModel();
    }

    /**
     * The table and the tree use the same list selection model.
     * This test checks the selection state of Swing components, not violations,
     * so a verify method can not be used.
     */
    @Test
    public void testTableSharesSelectionWithTree() {
        final ListToTreeSelectionModelWrapper wrapper =
                (ListToTreeSelectionModelWrapper) tree.getSelectionModel();

        assertWithMessage("Table and tree should share the list selection model")
                .that(wrapper.getListSelectionModel())
                .isSameInstanceAs(listSelectionModel);
    }

    /**
     * Selecting a row in the list selects the path in the tree.
     * This test checks the selection state of Swing components, not violations,
     * so a verify method can not be used.
     */
    @Test
    public void testListSelectionUpdatesTree() {
        listSelectionModel.setSelectionInterval(1, 1);

        assertWithMessage("Selected tree rows")
                .that(tree.getSelectionRows())
                .isEqualTo(new int[] {1});
        assertWithMessage("Selected tree path")
                .that(tree.getSelectionPath())
                .isEqualTo(tree.getPathForRow(1));
    }

    /**
     * Rows between two selected rows stay unselected in the tree.
     * This test checks the selection state of Swing components, not violations,
     * so a verify method can not be used.
     */
    @Test
    public void testNonContiguousListSelectionUpdatesTree() {
        listSelectionModel.setSelectionInterval(0, 0);
        listSelectionModel.addSelectionInterval(2, 2);

        assertWithMessage("Only the selected rows should be selected in the tree")
                .that(tree.getSelectionPaths())
                .asList()
                .containsExactly(tree.getPathForRow(0), tree.getPathForRow(2));
    }

    /**
     * Clearing the list selection clears the tree selection.
     * This test checks the selection state of Swing components, not violations,
     * so a verify method can not be used.
     */
    @Test
    public void testClearedListSelectionClearsTree() {
        listSelectionModel.setSelectionInterval(1, 1);
        listSelectionModel.clearSelection();

        assertWithMessage("Tree selection should be empty")
                .that(tree.isSelectionEmpty())
                .isTrue();
    }

    /**
     * A selected row that has no path in the tree is skipped.
     * This test checks the selection state of Swing components, not violations,
     * so a verify method can not be used.
     */
    @Test
    public void testListSelectionOutsideOfTreeIsIgnored() {
        final int missingRow = tree.getRowCount();
        listSelectionModel.setSelectionInterval(missingRow - 1, missingRow);

        assertWithMessage("Only the existing row should be selected in the tree")
                .that(tree.getSelectionPaths())
                .asList()
                .containsExactly(tree.getPathForRow(missingRow - 1));
    }

    /**
     * Selecting a row in the tree selects it in the list.
     * This test checks the selection state of Swing components, not violations,
     * so a verify method can not be used.
     */
    @Test
    public void testTreeSelectionUpdatesList() {
        tree.setSelectionRow(2);

        assertWithMessage("First selected list index")
                .that(listSelectionModel.getMinSelectionIndex())
                .isEqualTo(2);
        assertWithMessage("Last selected list index")
                .that(listSelectionModel.getMaxSelectionIndex())
                .isEqualTo(2);
        assertWithMessage("Tree selection should be kept")
                .that(tree.getSelectionPath())
                .isEqualTo(tree.getPathForRow(2));
    }

    /**
     * The list still follows the tree after a selection made in the list.
     * This test checks the selection state of Swing components, not violations,
     * so a verify method can not be used.
     */
    @Test
    public void testListFollowsTreeAfterListSelection() {
        listSelectionModel.setSelectionInterval(1, 1);
        tree.setSelectionRow(2);

        assertWithMessage("List selection should follow the tree")
                .that(listSelectionModel.getMinSelectionIndex())
                .isEqualTo(2);
    }

}
