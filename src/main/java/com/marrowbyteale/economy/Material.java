package com.marrowbyteale.economy;

/** The three alchemy materials (design §4.5, D197), with the names and descriptions players see. */
public enum Material {
    COFFEE_BEAN("Coffee Bean", "Fresh from the Annex coffee machine. Every enhancement needs some."),
    LUCKY_COMMIT("Lucky Commit", "Raises the success chance of one enhancement."),
    RUBBER_DUCK("Rubber Duck", "One of Gerald's cousins. Saves an item from a failed enhancement.");

    private final String displayName;
    private final String description;

    Material(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String displayName() {
        return displayName;
    }

    public String description() {
        return description;
    }
}
