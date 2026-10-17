package org.lts.cleanstands.render;

public interface NameOnlyState {
    boolean cleanstands$nameOnly();

    void cleanstands$setNameOnly(boolean nameOnly);

    static boolean isNameOnly(Object state) {
        return state instanceof NameOnlyState nameOnly && nameOnly.cleanstands$nameOnly();
    }
}
