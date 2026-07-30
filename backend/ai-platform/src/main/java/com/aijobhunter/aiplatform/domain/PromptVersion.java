package com.aijobhunter.aiplatform.domain;

import java.util.Objects;

public final class PromptVersion implements Comparable<PromptVersion> {

    private final int major;
    private final int minor;
    private final int patch;

    public PromptVersion(int major, int minor, int patch) {
        if (major < 0 || minor < 0 || patch < 0) {
            throw new IllegalArgumentException("version parts must be >= 0");
        }
        this.major = major;
        this.minor = minor;
        this.patch = patch;
    }

    public static PromptVersion of(int major, int minor, int patch) {
        return new PromptVersion(major, minor, patch);
    }

    public static PromptVersion parse(String text) {
        String[] p = text.trim().split("\\.");
        if (p.length != 3) {
            throw new IllegalArgumentException("Expected major.minor.patch: " + text);
        }
        return new PromptVersion(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2]));
    }

    public int major() {
        return major;
    }

    public int minor() {
        return minor;
    }

    public int patch() {
        return patch;
    }

    @Override
    public int compareTo(PromptVersion o) {
        int c = Integer.compare(major, o.major);
        if (c != 0) {
            return c;
        }
        c = Integer.compare(minor, o.minor);
        if (c != 0) {
            return c;
        }
        return Integer.compare(patch, o.patch);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof PromptVersion that
                && major == that.major
                && minor == that.minor
                && patch == that.patch;
    }

    @Override
    public int hashCode() {
        return Objects.hash(major, minor, patch);
    }

    @Override
    public String toString() {
        return major + "." + minor + "." + patch;
    }
}
