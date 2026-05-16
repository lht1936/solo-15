package com.githubclient.service;

import com.githubclient.model.GitProject;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class ProjectManager {
    private static final String CONFIG_FILE = System.getProperty("user.home") + "/.githubclient/projects.json";
    private List<GitProject> projects;
    private GitProject activeProject;

    public ProjectManager() {
        this.projects = new ArrayList<>();
        loadProjects();
    }

    public void addProject(GitProject project) {
        if (!projects.contains(project)) {
            projects.add(project);
            saveProjects();
        }
    }

    public void removeProject(GitProject project) {
        projects.remove(project);
        if (activeProject == project) {
            activeProject = null;
        }
        saveProjects();
    }

    public List<GitProject> getProjects() {
        return new ArrayList<>(projects);
    }

    public void setActiveProject(GitProject project) {
        this.activeProject = project;
    }

    public GitProject getActiveProject() {
        return activeProject;
    }

    private void saveProjects() {
        try {
            File configDir = new File(CONFIG_FILE).getParentFile();
            if (!configDir.exists()) {
                configDir.mkdirs();
            }

            Gson gson = new Gson();
            try (Writer writer = new FileWriter(CONFIG_FILE)) {
                gson.toJson(projects, writer);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadProjects() {
        File configFile = new File(CONFIG_FILE);
        if (!configFile.exists()) {
            return;
        }

        try {
            Gson gson = new Gson();
            try (Reader reader = new FileReader(configFile)) {
                Type listType = new TypeToken<List<GitProject>>() {}.getType();
                List<GitProject> loaded = gson.fromJson(reader, listType);
                if (loaded != null) {
                    projects = loaded;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
