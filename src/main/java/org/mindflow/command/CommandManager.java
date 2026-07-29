package org.mindflow.command;

import java.util.ArrayDeque;
import java.util.Deque;

public class CommandManager {
    private final Deque<Command> undoStack;
    private final Deque<Command> redoStack;
    private final int maxSize;
    private boolean dirty;

    public CommandManager() {
        this.undoStack = new ArrayDeque<>();
        this.redoStack = new ArrayDeque<>();
        this.maxSize = 100;
        this.dirty = false;
    }

    public void execute(Command cmd) {
        cmd.execute();
        undoStack.push(cmd);
        redoStack.clear();
        dirty = true;
        while (undoStack.size() > maxSize) {
            undoStack.removeLast();
        }
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    public void undo() {
        if (!canUndo()) return;
        Command cmd = undoStack.pop();
        cmd.undo();
        redoStack.push(cmd);
    }

    public void redo() {
        if (!canRedo()) return;
        Command cmd = redoStack.pop();
        cmd.redo();
        undoStack.push(cmd);
    }

    public boolean isDirty() { return dirty; }
    public void markClean() { dirty = false; }

    public String getUndoDescription() {
        if (undoStack.isEmpty()) return "";
        return undoStack.peek().getDescription();
    }

    public String getRedoDescription() {
        if (redoStack.isEmpty()) return "";
        return redoStack.peek().getDescription();
    }

    public void clear() {
        undoStack.clear();
        redoStack.clear();
        dirty = false;
    }
}
