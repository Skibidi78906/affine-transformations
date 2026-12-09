package com.cgvsu.model;

import java.util.ArrayList;
import java.util.List;

public class Polygon {
    private List<Integer> vertexIndices;
    private List<Integer> textureVertexIndices;
    private List<Integer> normalIndices;

    public Polygon() {
        this.vertexIndices = new ArrayList<>();
        this.textureVertexIndices = new ArrayList<>();
        this.normalIndices = new ArrayList<>();
    }

    public void setVertexIndices(List<Integer> vertexIndices) {
        if (vertexIndices == null || vertexIndices.size() < 3) {
            throw new IllegalArgumentException("Polygon must have at least 3 vertex indices.");
        }
        this.vertexIndices = new ArrayList<>(vertexIndices);
    }

    public void setTextureVertexIndices(List<Integer> textureVertexIndices) {
        if (textureVertexIndices == null) {
            throw new IllegalArgumentException("Texture vertex indices list cannot be null.");
        }
        if (!textureVertexIndices.isEmpty() && !vertexIndices.isEmpty()
                && textureVertexIndices.size() != vertexIndices.size()) {
            throw new IllegalArgumentException("Texture vertex indices count must match vertex indices count.");
        }
        this.textureVertexIndices = new ArrayList<>(textureVertexIndices);
    }

    public void setNormalIndices(List<Integer> normalIndices) {
        if (normalIndices == null) {
            throw new IllegalArgumentException("Normal indices list cannot be null.");
        }
        if (!normalIndices.isEmpty() && !vertexIndices.isEmpty()
                && normalIndices.size() != vertexIndices.size()) {
            throw new IllegalArgumentException("Normal indices count must match vertex indices count.");
        }
        this.normalIndices = new ArrayList<>(normalIndices);
    }

    public List<Integer> getVertexIndices() {
        return vertexIndices;
    }

    public List<Integer> getTextureVertexIndices() {
        return textureVertexIndices;
    }

    public List<Integer> getNormalIndices() {
        return normalIndices;
    }
}
