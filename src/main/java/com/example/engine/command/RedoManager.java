package com.example.engine.command;

public final class RedoManager {

    private final CommandManager commandManager;

    public RedoManager(CommandManager commandManager) {
        this.commandManager = commandManager;
    }

    public void redo() {
        commandManager.redo();
    }

    public boolean canRedo() {
        return commandManager.canRedo();
    }
}
