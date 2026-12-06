package com.petremihai.storyboard.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.petremihai.storyboard.model.image.ImageResource;
import com.petremihai.storyboard.model.image.StoryboardImageProxy;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Transient;

// Schita / imaginea unui cadru. In baza de date se salveaza doar URL-ul;
// imaginea reala este incarcata prin Proxy doar cand e nevoie de ea.
@Entity
@DiscriminatorValue("IMAGE")
public class StoryboardImage extends ShotElement {
    private String url;
    private String caption;

    @Transient
    @JsonIgnore
    private ImageResource resource;

    protected StoryboardImage() {}

    public StoryboardImage(String url, String caption) {
        this.url = url;
        this.caption = caption;
    }

    @JsonIgnore
    public ImageResource getResource() {
        if (resource == null) {
            resource = new StoryboardImageProxy(url);
        }
        return resource;
    }

    @Override
    public void accept(Visitor visitor) { visitor.visit(this); }

    public String getUrl() { return url; }
    public String getCaption() { return caption; }
}
