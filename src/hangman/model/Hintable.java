package hangman.model;

/** A question that can help the player. Not every question type can. */
public interface Hintable {
    boolean canHint();

    void giveHint();
}
