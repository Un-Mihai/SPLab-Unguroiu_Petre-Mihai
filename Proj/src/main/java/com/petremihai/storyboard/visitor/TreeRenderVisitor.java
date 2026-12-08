package com.petremihai.storyboard.visitor;

import com.petremihai.storyboard.model.*;

// Visitor care construieste o reprezentare text, indentata, a arborelui
// (echivalentul RenderContentVisitor din book project).
public class TreeRenderVisitor implements Visitor {
    private final StringBuilder out = new StringBuilder();
    private int depth = 0;
    private int sceneNo = 0;
    private int shotNo = 0;

    public String getResult() {
        return out.toString();
    }

    private void line(String text) {
        out.append("    ".repeat(depth)).append(text).append('\n');
    }

    @Override
    public void visit(Film film) {
        line("FILM: " + film.getTitle()
                + (film.getDirector() != null ? " (regia: " + film.getDirector() + ")" : "")
                + (film.getGenre() != null ? " [" + film.getGenre() + "]" : ""));
        depth++;
    }

    @Override
    public void leave(Film film) { depth--; }

    @Override
    public void visit(Scene scene) {
        sceneNo++;
        shotNo = 0;
        line("Scena " + sceneNo + ": " + scene.getTitle()
                + (scene.getLocation() != null ? " - " + scene.getLocation() : ""));
        depth++;
    }

    @Override
    public void leave(Scene scene) { depth--; }

    @Override
    public void visit(Shot shot) {
        shotNo++;
        line("Cadru " + sceneNo + "." + shotNo + " [" + shot.getShotType() + "] " + shot.getTitle());
        depth++;
    }

    @Override
    public void leave(Shot shot) { depth--; }

    @Override
    public void visit(ScriptLine scriptLine) {
        line(scriptLine.getCharacterName() + ": \"" + scriptLine.getText() + "\"");
    }

    @Override
    public void visit(StoryboardImage image) {
        // nu incarcam imaginea reala aici (Proxy) - afisam doar URL-ul
        line("Imagine: " + image.getUrl()
                + (image.getCaption() != null ? " (" + image.getCaption() + ")" : ""));
    }

    @Override
    public void visit(BudgetItem budgetItem) {
        line("Buget: " + budgetItem.getAmount() + " EUR - " + budgetItem.getDescription());
    }

    @Override
    public void visit(ShotDuration duration) {
        line("Durata: " + duration.getSeconds() + " sec");
    }
}
