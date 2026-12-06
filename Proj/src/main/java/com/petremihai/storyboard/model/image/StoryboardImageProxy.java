package com.petremihai.storyboard.model.image;

// Proxy: creeaza RealImage abia la primul apel load(). Visitor-ii care doar
// numara imaginile (summary, render) nu platesc costul incarcarii.
public class StoryboardImageProxy implements ImageResource {
    private final String url;
    private RealImage realImage;

    public StoryboardImageProxy(String url) {
        this.url = url;
    }

    @Override
    public String getUrl() { return url; }

    @Override
    public String load() {
        if (realImage == null) {
            realImage = new RealImage(url);
        }
        return realImage.load();
    }

    public boolean isLoaded() {
        return realImage != null;
    }
}
