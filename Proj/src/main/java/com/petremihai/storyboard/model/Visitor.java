package com.petremihai.storyboard.model;

// Sablonul Visitor: operatiile pe arbore (render, summary, ...) sunt
// implementate in afara claselor modelului.
public interface Visitor {
    void visit(Film film);
    void visit(Scene scene);
    void visit(Shot shot);
    void visit(ScriptLine scriptLine);
    void visit(StoryboardImage image);
    void visit(BudgetItem budgetItem);
    void visit(ShotDuration duration);

    // apelate dupa ce au fost vizitati copiii unui nod compus
    default void leave(Film film) {}
    default void leave(Scene scene) {}
    default void leave(Shot shot) {}
}
