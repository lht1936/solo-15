package com.githubclient.model;

import java.io.File;

public class GitProject {
    private String name;
    private String path;
    private String currentBranch;
    private String remoteUrl;

    public GitProject(String name, String path) {
        this.name = name;
        this.path = path;
    }

    public GitProject(String name, String path, String currentBranch, String remoteUrl) {
        this.name = name;
        this.path = path;
        this.currentBranch = currentBranch;
        this.remoteUrl = remoteUrl;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getCurrentBranch() {
        return currentBranch;
    }

    public void setCurrentBranch(String currentBranch) {
        this.currentBranch = currentBranch;
    }

    public String getRemoteUrl() {
        return remoteUrl;
    }

    public void setRemoteUrl(String remoteUrl) {
        this.remoteUrl = remoteUrl;
    }

    public File getDirectory() {
        return new File(path);
    }

    @Override
    public String toString() {
        return name;
    }
}
