package com.kukiage.client.client.network;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Arrays;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * BackendClient
 */

public class BackendClient {
	final URI API_URI = URI.create("http://localhost:8080");
	private HttpClient client = null;
	private volatile String sessionToken = null;
	private static BackendClient instance = null;
	Gson gson;

	private BackendClient() {
		client = HttpClient.newHttpClient();
		gson = new Gson();
	}

	public static BackendClient getInstance() {
		if (instance == null) {
			instance = new BackendClient();
		}
		return instance;
	}

	// InterruptedExceptionはマイクラがわが勝手に終了したときとか
	private String get(String endpoint, boolean withToken) throws BackendException, InterruptedException {
		var requestBuilder = HttpRequest.newBuilder(API_URI.resolve(endpoint))
				.GET()
				.header("accept", "application/json");
		if (withToken) {
			requestBuilder = requestBuilder.header("Authorization", "Bearer " + this.sessionToken);
		}
		var request = requestBuilder.build();
		try {
			var response = client.send(request, HttpResponse.BodyHandlers.ofString());
			var status = response.statusCode();
			if (status == 403) {
				throw new BackendException(BackendException.ExceptionType.LOGIN_SESSION_EXPIRATION);
			}
			if (status >= 200 && status < 300) {
				return response.body();
			}
			throw BackendException.otherBackendExceptionOf(status, response.body());

		} catch (IOException e) {
			throw new BackendException(BackendException.ExceptionType.FAILED_TO_REACH_API_SERVER);
		}
	}

	private String post(String endpoint, String body, boolean withToken)
			throws BackendException, InterruptedException {
		var requestBuilder = HttpRequest.newBuilder(API_URI.resolve(endpoint))
				.POST(HttpRequest.BodyPublishers.ofString(body))
				.header("accept", "application/json")
				.header("Content-Type", "application/json");
		if (withToken) {
			requestBuilder = requestBuilder.header("Authorization", "Bearer " + this.sessionToken);
		}
		var request = requestBuilder.build();
		try {
			var response = client.send(request, HttpResponse.BodyHandlers.ofString());
			var status = response.statusCode();
			if (status == 403) {
				throw new BackendException(BackendException.ExceptionType.LOGIN_SESSION_EXPIRATION);
			}
			if (status >= 200 && status < 300) {
				return response.body();
			}
			throw BackendException.otherBackendExceptionOf(status, response.body());

		} catch (IOException e) {
			throw new BackendException(BackendException.ExceptionType.FAILED_TO_REACH_API_SERVER);
		}
	}

	public void signin() throws BackendException, InterruptedException {
		var challengeResRaw = post("auth/challenge", "{\"uuid\": \"00000000-0000-0000-0000-000000000001\"}",
				false);
		var challengeResponse = gson.fromJson(challengeResRaw, ChallengeResponse.class);
		var confirmResRaw = post("auth/confirm",
				"{\"uuid\": \"00000000-0000-0000-0000-000000000001\", \"token\": \""
						+ challengeResponse.token + "\"}",
				false);
		var confirmRes = gson.fromJson(confirmResRaw, ConfirmResponse.class);
		this.sessionToken = confirmRes.token;
		System.out.println("Signed in successfully!!");
	}

	public ServerInfo[] fetchServers() throws BackendException, InterruptedException {
		var fetchServersResRaw = get("servers", true);
		var fetchServersRes = gson.fromJson(fetchServersResRaw, ServerInfo[].class);
		return fetchServersRes;
	}

	public ServerInfo createServerAndGetServerInfo(String serverName) throws BackendException, InterruptedException {
		var requestBody = gson.toJson(new CreateServerRequest(serverName));
		var createServerResRaw = post("servers", requestBody, true);
		System.out.println(createServerResRaw);
		var createServerRes = gson.fromJson(createServerResRaw, ServerInfo.class);
		return createServerRes;
	}

	private static void printServersSummary(ServerInfo[] ss) {
		System.out.println();
		System.out.println("=== 保有するサーバー一覧（一部の列だけ） ===");
		for (ServerInfo s : ss) {
			System.out.println("id              name");
			System.out.printf("[%s...] %s\n", s.ID.substring(0, 10), s.Name);
		}
		System.out.println();
	}

	public static void main(String[] args) throws BackendException, InterruptedException {
		System.out.println();
		var client = BackendClient.getInstance();
		client.signin();
		printServersSummary(client.fetchServers());
		// client.createServerAndGetServerInfo("my second server");
		// printServersSummary(client.fetchServers());

	}
}

class ChallengeResponse {
	public String challenge;
	public String token;
}

class ConfirmResponse {
	public String token;
}

// 参考: https://it-biz.online/java/java-record/#:~:text=%E3%81%99%E3%80%82-,%E3%82%B3%E3%83%B3%E3%83%91%E3%82%AF%E3%83%88%E3%82%B3%E3%83%B3%E3%82%B9%E3%83%88%E3%83%A9%E3%82%AF%E3%82%BF
record CreateServerRequest(String name) {}
