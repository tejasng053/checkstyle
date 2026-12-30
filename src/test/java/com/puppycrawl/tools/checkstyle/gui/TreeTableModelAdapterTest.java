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
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.JTree;
import javax.swing.SwingUtilities;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TreeModelEvent;
import javax.swing.event.TreeModelListener;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractGuiTestSupport;
import com.puppycrawl.tools.checkstyle.api.DetailAST;

public class TreeTableModelAdapterTest extends AbstractGuiTestSupport {

    private final List<TableModelEvent> events = new ArrayList<>();

    private final List<TreeModelListener> treeModelListeners = new ArrayList<>();

    private JTree tree;

    private TreeTableModelAdapter adapter;

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/gui/treetable";
    }

    @BeforeEach
    public void prepare() throws Exception {
        final MainFrameModel model = new MainFrameModel();
        model.openFile(new File(getPath("InputTreeTable.java")));
        final DetailAST root = (DetailAST) model.getParseTreeTableModel().getRoot();
        final ParseTreeTableModel treeTableModel = new ParseTreeTableModel(root) {
            @Override
            public void addTreeModelListener(TreeModelListener listener) {
                super.addTreeModelListener(listener);
                treeModelListeners.add(listener);
            }
        };
        tree = new JTree(treeTableModel);
        treeModelListeners.clear();
        adapter = new TreeTableModelAdapter(treeTableModel, tree);
        adapter.addTableModelListener(events::add);
    }

    /**
     * The columns of the tree table model are exposed to the table.
     * This test checks a Swing table model and its events, not violations,
     * so a verify method can not be used.
     */
    @Test
    public void testColumns() {
        final List<String> columnNames = new ArrayList<>();
        for (int column = 0; column < adapter.getColumnCount(); column++) {
            columnNames.add(adapter.getColumnName(column));
        }

        assertWithMessage("Column names")
                .that(columnNames)
                .containsExactly("Tree", "Type", "Line", "Column", "Text")
                .inOrder();
    }

    /**
     * Collapsing and expanding the tree updates the table.
     * This test checks a Swing table model and its events, not violations,
     * so a verify method can not be used.
     */
    @Test
    public void testTableIsUpdatedWhenTreeIsCollapsedAndExpanded() {
        final int expandedRowCount = adapter.getRowCount();

        tree.collapseRow(0);

        assertWithMessage("Row count of the collapsed tree")
                .that(adapter.getRowCount())
                .isEqualTo(1);
        verifyTableDataChanged(1);

        tree.expandRow(0);

        assertWithMessage("Row count of the expanded tree")
                .that(adapter.getRowCount())
                .isEqualTo(expandedRowCount);
        verifyTableDataChanged(2);
    }

    /**
     * Every tree model event updates the table after pending events are processed.
     * This test checks a Swing table model and its events, not violations,
     * so a verify method can not be used.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void testTableIsUpdatedAfterTreeModelEvents() throws Exception {
        assertWithMessage("Adapter should listen to the tree model")
                .that(treeModelListeners)
                .hasSize(1);
        final TreeModelListener listener = treeModelListeners.get(0);
        final TreeModelEvent event =
                new TreeModelEvent(this, new Object[] {tree.getModel().getRoot()});
        final List<Consumer<TreeModelEvent>> notifications = List.of(
                listener::treeNodesChanged,
                listener::treeNodesInserted,
                listener::treeNodesRemoved,
                listener::treeStructureChanged);

        for (int index = 0; index < notifications.size(); index++) {
            final int eventCount = index;
            final Consumer<TreeModelEvent> notification = notifications.get(index);
            SwingUtilities.invokeAndWait(() -> {
                notification.accept(event);
                assertWithMessage("Table update should wait for pending events")
                        .that(events)
                        .hasSize(eventCount);
            });
            // the update is queued behind the notification, so wait for the queue to be processed
            SwingUtilities.invokeAndWait(() -> verifyTableDataChanged(eventCount + 1));
        }
    }

    /**
     * Verifies that every event received so far reports a change of the whole table.
     *
     * @param expectedCount expected number of received events
     */
    private void verifyTableDataChanged(int expectedCount) {
        assertWithMessage("Number of table events")
                .that(events)
                .hasSize(expectedCount);
        final TableModelEvent lastEvent = events.get(expectedCount - 1);
        assertWithMessage("Event type")
                .that(lastEvent.getType())
                .isEqualTo(TableModelEvent.UPDATE);
        assertWithMessage("Last changed row")
                .that(lastEvent.getLastRow())
                .isEqualTo(Integer.MAX_VALUE);
    }

}
