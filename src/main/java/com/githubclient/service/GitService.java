package com.githubclient.service;

import com.githubclient.model.GitProject;
import com.githubclient.model.GitUser;
import org.eclipse.jgit.api.*;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.lib.Ref;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.storage.file.FileRepositoryBuilder;
import org.eclipse.jgit.transport.CredentialsProvider;
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class GitService {
    private GitUser currentUser;
    private GitProject currentProject;

    public void setUser(GitUser user) {
        this.currentUser = user;
    }

    public GitUser getCurrentUser() {
        return currentUser;
    }

    public void setCurrentProject(GitProject project) {
        this.currentProject = project;
    }

    public GitProject getCurrentProject() {
        return currentProject;
    }

    private CredentialsProvider getCredentialsProvider() {
        if (currentUser != null && currentUser.getToken() != null) {
            return new UsernamePasswordCredentialsProvider(currentUser.getToken(), "");
        }
        return null;
    }

    public List<String> getBranches(GitProject project) throws IOException, GitAPIException {
        try (Git git = Git.open(project.getDirectory())) {
            List<Ref> branches = git.branchList().call();
            return branches.stream()
                    .map(ref -> ref.getName().replace("refs/heads/", ""))
                    .collect(Collectors.toList());
        }
    }

    public String getCurrentBranch(GitProject project) throws IOException {
        try (Repository repository = new FileRepositoryBuilder()
                .setGitDir(new File(project.getPath(), ".git"))
                .build()) {
            return repository.getBranch();
        }
    }

    public void checkoutBranch(GitProject project, String branchName) throws IOException, GitAPIException {
        try (Git git = Git.open(project.getDirectory())) {
            git.checkout()
                    .setName(branchName)
                    .call();
            project.setCurrentBranch(branchName);
        }
    }

    public void createBranch(GitProject project, String branchName) throws IOException, GitAPIException {
        try (Git git = Git.open(project.getDirectory())) {
            git.branchCreate()
                    .setName(branchName)
                    .call();
        }
    }

    public Set<String> getChangedFiles(GitProject project) throws IOException, GitAPIException {
        try (Git git = Git.open(project.getDirectory())) {
            return git.status().call().getUncommittedChanges();
        }
    }

    public void commit(GitProject project, String message) throws IOException, GitAPIException {
        try (Git git = Git.open(project.getDirectory())) {
            git.add().addFilepattern(".").call();
            git.commit()
                    .setMessage(message)
                    .setAuthor(currentUser.getUsername(), currentUser.getEmail())
                    .call();
        }
    }

    public void push(GitProject project) throws IOException, GitAPIException {
        try (Git git = Git.open(project.getDirectory())) {
            PushCommand pushCommand = git.push();
            if (getCredentialsProvider() != null) {
                pushCommand.setCredentialsProvider(getCredentialsProvider());
            }
            pushCommand.call();
        }
    }

    public void pull(GitProject project) throws IOException, GitAPIException {
        try (Git git = Git.open(project.getDirectory())) {
            PullCommand pullCommand = git.pull();
            if (getCredentialsProvider() != null) {
                pullCommand.setCredentialsProvider(getCredentialsProvider());
            }
            pullCommand.call();
        }
    }

    public GitProject loadProjectFromPath(String path) throws IOException {
        File dir = new File(path);
        if (!dir.exists()) {
            throw new IOException("Directory does not exist: " + path);
        }

        File gitDir = new File(dir, ".git");
        if (!gitDir.exists()) {
            throw new IOException("Not a git repository: " + path);
        }

        String name = dir.getName();
        try (Git git = Git.open(dir)) {
            String currentBranch = git.getRepository().getBranch();
            String remoteUrl = git.getRepository().getConfig().getString("remote", "origin", "url");
            return new GitProject(name, path, currentBranch, remoteUrl);
        }
    }

    public List<String> getCommitHistory(GitProject project, int limit) throws IOException, GitAPIException {
        try (Git git = Git.open(project.getDirectory())) {
            List<String> commits = new ArrayList<>();
            git.log().setMaxCount(limit).call().forEach(commit -> {
                commits.add(commit.getShortMessage() + " - " + commit.getAuthorIdent().getName());
            });
            return commits;
        }
    }
}
