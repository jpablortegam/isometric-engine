package com.example.engine.command;

public final class UndoManager {

    private final CommandManager commandManager;

    public UndoManager(CommandManager commandManager) {
        this.commandManager = commandManager;
    }

    public void undo() {
        commandManager.undo();
    }

    public boolean canUndo() {
        return commandManager.canUndo();
    }
}
