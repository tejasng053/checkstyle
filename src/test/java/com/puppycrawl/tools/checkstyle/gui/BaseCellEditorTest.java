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

import java.util.ArrayList;
import java.util.EventObject;
import java.util.List;

import javax.swing.event.CellEditorListener;
import javax.swing.event.ChangeEvent;

import org.junit.jupiter.api.Test;

public class BaseCellEditorTest {

    @Test
    public void testToString() {

        final BaseCellEditor cellEditor = new BaseCellEditor();

        assertWithMessage("Should return null")
                .that(cellEditor.getCellEditorValue() == null)
                .isTrue();
    }

    @Test
    public void testStopCellEditing() {

        final BaseCellEditor cellEditor = new BaseCellEditor();

        assertWithMessage("Should be true")
                .that(cellEditor.stopCellEditing())
                .isTrue();
    }

    @Test
    public void testFireEditingStoppedAndCanceled() {

        final BaseCellEditor cellEditor = new BaseCellEditor();

        final boolean[] cellEditorListenerStopped = {false};
        final boolean[] cellEditorListenerCanceled = {false};

        final CellEditorListener cellEditorListener1 = new CellEditorListener() {

            @Override
            public void editingStopped(ChangeEvent e) {
                cellEditorListenerStopped[0] = true;
            }

            @Override
            public void editingCanceled(ChangeEvent e) {
                cellEditorListenerCanceled[0] = true;
            }

        };

        cellEditor.addCellEditorListener(cellEditorListener1);
        cellEditor.fireEditingStopped();
        assertWithMessage("Editor listener should be stopped")
                .that(cellEditorListenerStopped[0])
                .isTrue();
        cellEditor.fireEditingCanceled();
        assertWithMessage("Editor listener should be canceled")
                .that(cellEditorListenerCanceled[0])
                .isTrue();

    }

    /**
     * Cells are editable and not selected by default.
     * This test checks a Swing cell editor, which does not process input files,
     * so a verify method can not be used.
     */
    @Test
    public void testDefaultBehavior() {
        final BaseCellEditor cellEditor = new BaseCellEditor();
        final EventObject event = new EventObject(this);

        assertWithMessage("Cell should be editable by default")
                .that(cellEditor.isCellEditable(event))
                .isTrue();
        assertWithMessage("Cell should not be selected by default")
                .that(cellEditor.shouldSelectCell(event))
                .isFalse();
    }

    /**
     * Canceling does nothing, because the tree is read-only.
     * This test checks a Swing cell editor, which does not process input files,
     * so a verify method can not be used.
     */
    @Test
    public void testCancelCellEditingDoesNotNotifyListeners() {
        final BaseCellEditor cellEditor = new BaseCellEditor();
        final List<String> notifications = new ArrayList<>();
        cellEditor.addCellEditorListener(new RecordingListener("listener", notifications));

        cellEditor.cancelCellEditing();

        assertWithMessage("Read-only editor should not notify listeners")
                .that(notifications)
                .isEmpty();
    }

    /**
     * The last added listener is notified first.
     * This test checks a Swing cell editor, which does not process input files,
     * so a verify method can not be used.
     */
    @Test
    public void testListenersAreNotifiedLastToFirst() {
        final BaseCellEditor cellEditor = new BaseCellEditor();
        final List<String> notifications = new ArrayList<>();
        cellEditor.addCellEditorListener(new RecordingListener("first", notifications));
        cellEditor.addCellEditorListener(new RecordingListener("second", notifications));

        cellEditor.fireEditingStopped();
        cellEditor.fireEditingCanceled();

        assertWithMessage("Listeners should be notified from last to first")
                .that(notifications)
                .containsExactly("second stopped", "first stopped",
                        "second canceled", "first canceled")
                .inOrder();
    }

    /**
     * A removed listener gets no more notifications.
     * This test checks a Swing cell editor, which does not process input files,
     * so a verify method can not be used.
     */
    @Test
    public void testRemovedListenerIsNotNotified() {
        final BaseCellEditor cellEditor = new BaseCellEditor();
        final List<String> notifications = new ArrayList<>();
        final CellEditorListener removed = new RecordingListener("removed", notifications);
        cellEditor.addCellEditorListener(removed);
        cellEditor.addCellEditorListener(new RecordingListener("remaining", notifications));

        cellEditor.removeCellEditorListener(removed);
        cellEditor.fireEditingStopped();
        cellEditor.fireEditingCanceled();

        assertWithMessage("Only the remaining listener should be notified")
                .that(notifications)
                .containsExactly("remaining stopped", "remaining canceled")
                .inOrder();
    }

    /**
     * Listener that records every notification it receives.
     *
     * @param name name of the listener
     * @param notifications list to add received notifications to
     */
    private record RecordingListener(String name, List<String> notifications)
            implements CellEditorListener {

        @Override
        public void editingStopped(ChangeEvent event) {
            notifications.add(name + " stopped");
        }

        @Override
        public void editingCanceled(ChangeEvent event) {
            notifications.add(name + " canceled");
        }

    }

}
