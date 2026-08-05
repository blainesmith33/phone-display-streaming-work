package com.example.phonestream.protocol;

/** Decoder limits advertised by the receiver before video configuration. */
public final class VideoCapabilities {
    private final int maxWidth;
    private final int maxHeight;
    private final int widthAlignment;
    private final int heightAlignment;
    private final int maxFrameRate;

    public VideoCapabilities(
            int maxWidth,
            int maxHeight,
            int widthAlignment,
            int heightAlignment,
            int maxFrameRate) {
        if (maxWidth <= 0 || maxHeight <= 0 || widthAlignment <= 0
                || heightAlignment <= 0 || maxFrameRate <= 0) {
            throw new IllegalArgumentException("Video capability values must be positive");
        }
        this.maxWidth = maxWidth;
        this.maxHeight = maxHeight;
        this.widthAlignment = widthAlignment;
        this.heightAlignment = heightAlignment;
        this.maxFrameRate = maxFrameRate;
    }

    public int getMaxWidth() {
        return maxWidth;
    }

    public int getMaxHeight() {
        return maxHeight;
    }

    public int getWidthAlignment() {
        return widthAlignment;
    }

    public int getHeightAlignment() {
        return heightAlignment;
    }

    public int getMaxFrameRate() {
        return maxFrameRate;
    }
}
