package net.fryc.frycmua.screen;

import net.fryc.frycmua.action.client.PriorityManager;

public interface UseActionEntryWidgetHolder {

    PriorityManager getSelectedPriorityManager();

    void reorderAllEntries();
}
