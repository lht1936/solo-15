package com.githubclient.service;

import com.githubclient.model.GitUser;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;

public class GitHubAuthService {
    private static final String GITHUB_API_URL = "https://api.github.com";
    private final OkHttpClient httpClient;
    private final Gson gson;

    public GitHubAuthService() {
        this.httpClient = new OkHttpClient();
        this.gson = new Gson();
    }

    public boolean validateToken(String token) {
        Request request = new Request.Builder()
                .url(GITHUB_API_URL + "/user")
                .header("Authorization", "token " + token)
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            return response.isSuccessful();
        } catch (IOException e) {
            return false;
        }
    }

    public GitUser authenticate(String token) throws IOException {
        Request request = new Request.Builder()
                .url(GITHUB_API_URL + "/user")
                .header("Authorization", "token " + token)
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Authentication failed: " + response.code());
            }

            String responseBody = response.body().string();
            JsonObject userJson = gson.fromJson(responseBody, JsonObject.class);

            String username = userJson.get("login").getAsString();
            String email = userJson.has("email") && !userJson.get("email").isJsonNull()
                    ? userJson.get("email").getAsString()
                    : username + "@users.noreply.github.com";

            return new GitUser(username, email, token);
        }
    }

    public String getUsernameFromToken(String token) {
        try {
            GitUser user = authenticate(token);
            return user.getUsername();
        } catch (IOException e) {
            return null;
        }
    }
}
