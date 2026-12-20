package com.kukiage.client.client.network;

import static com.kukiage.client.KukiageClientMod.LOGGER;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpRequest.Builder;
import java.time.Duration;
import java.util.Arrays;

import com.google.gson.Gson;
import com.mojang.authlib.exceptions.AuthenticationException;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

/**
 * BackendClient
 */

public class BackendClient {
	// static final URI API_URI = URI.create(
	//                System.getProperty("kukiage.url", "http://localhost:8080"));
	static final URI API_URI = URI.create(
                System.getProperty("kukiage.url", "https://kukiage.chikyuu.liphium.dev"));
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

	private String requestInCommon(boolean withToken, Builder requestBuilder, Duration timeoutDuration)
			throws BackendException, InterruptedException {
		if (withToken) {
			requestBuilder = requestBuilder.header("Authorization", "Bearer " + this.sessionToken);
		}
		requestBuilder = requestBuilder.timeout(timeoutDuration);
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

	private String requestInCommon(boolean withToken, Builder requestBuilder)
			throws BackendException, InterruptedException {
		return requestInCommon(withToken, requestBuilder, Duration.ofSeconds(30));
	}

	// InterruptedExceptionはマイクラがわが勝手に終了したときとか
	private String get(String endpoint, boolean withToken) throws BackendException, InterruptedException {
		var requestBuilder = HttpRequest.newBuilder(API_URI.resolve(endpoint))
				.GET()
				.header("accept", "application/json");
		return requestInCommon(withToken, requestBuilder);
	}

	private String post(String endpoint, String body, boolean withToken)
			throws BackendException, InterruptedException {
		var requestBuilder = HttpRequest.newBuilder(API_URI.resolve(endpoint))
				.POST(HttpRequest.BodyPublishers.ofString(body))
				.header("accept", "application/json")
				.header("Content-Type", "application/json");
		return requestInCommon(withToken, requestBuilder);
	}

	private String delete(String endpoint, boolean withToken)
			throws BackendException, InterruptedException {
		var requestBuilder = HttpRequest.newBuilder(API_URI.resolve(endpoint))
				.DELETE()
				.header("accept", "application/json")
				.header("Content-Type", "application/json");
		return requestInCommon(withToken, requestBuilder);
	}

	public void signin() throws BackendException, InterruptedException {
		var minecraft = Minecraft.getInstance();
		var user = minecraft.getUser();
		String uuid = user.getProfileId().toString();
		var challengeRequestBody = gson.toJson(new ChallengeRequest(uuid));
		var challengeResRaw = post("auth/challenge", challengeRequestBody,
				false);
		var challengeResponse = gson.fromJson(challengeResRaw, ChallengeResponse.class);
		if (!FabricLoader.getInstance().isDevelopmentEnvironment()) {
			String challenge = challengeResponse.challenge;
			try {
				minecraft.services().sessionService()
						.joinServer(user.getProfileId(), user.getAccessToken(), challenge);
			} catch (AuthenticationException _) {
				throw new BackendException(BackendException.ExceptionType.MOJANG_LOGIN_FAILED);
			}
		}
		var confirmRequestBody = gson.toJson(new ConfirmRequest(uuid, user.getName(), challengeResponse.token));
		var confirmResRaw = post("auth/confirm",
				confirmRequestBody,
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

	public ServerInfo createServerAndGetServerInfo(String serverName)
			throws BackendException, InterruptedException {
		var requestBody = gson.toJson(new CreateServerRequest(serverName));
		var createServerResRaw = post("servers", requestBody, true);
		System.out.println(createServerResRaw);
		var createServerRes = gson.fromJson(createServerResRaw, ServerInfo.class);
		return createServerRes;
	}

	public void deleteServer(String serverId) throws BackendException, InterruptedException {
		var deleteServerResRaw = delete("servers/" + serverId, true);
		System.out.println(deleteServerResRaw);
	}

	// TODO: 書き直す。現状=AI-GENERATED
	public MemberInfo[] fetchMembers(String serverId) throws BackendException, InterruptedException {
		var resRaw = get("servers/" + serverId, true);
		return gson.fromJson(resRaw, ServerDetailResponse.class).members;
	}

	// TODO: 書き直す。現状=AI-GENERATED
	/** 追加できるのはオーナーだけ。相手が一度もログインしていないと404になる */
	public void addMember(String serverId, String name) throws BackendException, InterruptedException {
		post("servers/" + serverId + "/members", gson.toJson(new AddMemberRequest(name)), true);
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

	// 完全にパブリックではない。
	// 同じパッケージからだけ読める(network)
	String getSessionToken() {
	    return sessionToken;
	}

	public static void main(String[] args) throws BackendException, InterruptedException {
		System.out.println();
		var client = BackendClient.getInstance();
		client.signin();
		// printServersSummary(client.fetchServers());
		var servers = client.fetchServers();
		// client.createServerAndGetServerInfo("my second server");
		printServersSummary(client.fetchServers());
		System.out.printf("id=%s, name=%s", servers[0].ID, servers[0].Name);
		// client.deleteServer(servers[0].ID);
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

// TODO: 書き直す。現状=AI-GENERATED
class ServerDetailResponse {
	public MemberInfo[] members;
}

// 参考:
// https://it-biz.online/java/java-record/#:~:text=%E3%81%99%E3%80%82-,%E3%82%B3%E3%83%B3%E3%83%91%E3%82%AF%E3%83%88%E3%82%B3%E3%83%B3%E3%82%B9%E3%83%88%E3%83%A9%E3%82%AF%E3%82%BF
record CreateServerRequest(String name) {
}

record ChallengeRequest(String uuid) {
}

record ConfirmRequest(String uuid, String username, String token) {
}

// TODO: 書き直す。現状=AI-GENERATED
record AddMemberRequest(String name) {
}
