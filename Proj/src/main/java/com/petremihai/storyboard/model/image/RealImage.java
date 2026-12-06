package com.petremihai.storyboard.model.image;

import java.util.concurrent.TimeUnit;

// RealSubject: simuleaza incarcarea costisitoare a unei imagini mari
// (ca Image din book project, cu delay in constructor).
public class RealImage implements ImageResource {
    private final String url;

    public RealImage(String url) {
        this.url = url;
        try {
            TimeUnit.MILLISECONDS.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public String getUrl() { return url; }

    @Override
    public String load() {
        return "Image loaded from " + url;
    }
}
