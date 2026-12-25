package com.kukiage.client.client.network;

import static com.kukiage.client.KukiageClientMod.LOGGER;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

class OldSessionExistsException extends Exception {
	OldSessionExistsException() {
		super("In advance, you need to terminate existing session using a disconnect() method.");
	}
}

class HelperBinaryIsNotRunningException extends Exception {
}

/**
 * HelperSession <br>
 * HelperClientは常に1つしか存在できない。<br>
 * それを管理するためのラッパークラス。<br>
 * disconnectで最後のhelperClientが閉じる
 */
public class HelperSession {
	private volatile static HelperClient client = null;
	private static String serverId = null;
	private static Path HELPER_DIR = Path.of(System.getProperty("user.home"), "kukiage-helper");
	static Gson gson = new Gson();
	volatile static String errorMessage = null;
	volatile static Role role = null;
	static Thread thread;
	volatile static String lastState = "empty";
	volatile static int lastPort = 0;

	private HelperSession() {
	}

	public static void start(String serverId) {
		if (thread != null && thread.isAlive()) {
			LOGGER.info("SKIPPED START METHOD because old server exists");
			return;
		}
		thread = new Thread(() -> {
			try {
				connect(serverId);
				// ループ
				while (true) {

					var newState = client.getLastState();
					lastPort = client.getLastPort();
					if (newState == null)
						lastState = "connecting";
					else if (!newState.equals(lastState)) {
						lastState = newState;
						switch (newState) {
							// ROLE=HOSTのための部分
							case "available" -> {
								role = Role.HOST;
								client.hostMinecraftServer();
							}
							case "eula" -> client.acceptEula();
							// ROLE=USERのための部分
							case "hosted" -> {
								client.joinMinecraftServer();
							}
							case "bridged" -> {
								// とくにすることはない。JoiningScreen内のtickがlastPortとかをみて、参加処理もする
							}
							// 共通部分
							case "error", "exiting", "disconnected" -> {
								return;
							}
							default -> {
								/* 不明なコマンド？ */
							}
						}
					}
					Thread.sleep(200);

				}
			} catch (HelperBinaryIsNotRunningException e) {
				errorMessage = "helperを起動できませんでした";
				LOGGER.warn("helper起動失敗", e);
			} catch (Exception e) {
				errorMessage = "予期しないエラーが起きました";
				LOGGER.warn("HelperSessionのエラー", e);
			} finally {
				try {
					disconnect();
				} catch (IOException _) {
				}
			}
		});
		thread.setDaemon(true);
		thread.start();

	}

	public static void stop() {
		try {
			if (client != null)
				client.stopMinecraftServer();
		} catch (IOException _) {
			LOGGER.warn("マイクラサーバーの停止に失敗!");
		}
	}

	public static String getServerId() {
		return serverId;
	}

	private static void disconnect() throws IOException {
		HelperSession.serverId = null;
		if (client == null)
			return;
		client.close();
		client = null;
	}

	private static void connect(String serverId)
			throws OldSessionExistsException, HelperBinaryIsNotRunningException {
		var sessionToken = BackendClient.getInstance().getSessionToken();
		if (sessionToken == null) {
			throw new IllegalStateException("ログイン前にHelperSessionが開始されました");
		}
		HelperStdOut helperStdOut;
		if (client != null)
			throw new OldSessionExistsException();
		try {
			String helperName = System.getProperty("os.name").startsWith("Windows") ? "helper.exe"
					: "helper";
			var command = new ArrayList<>(List.of(
					new String[] {
							HELPER_DIR.resolve(helperName).toString(),
							"-id", serverId,
							"-account",
							Minecraft.getInstance().getUser().getProfileId().toString(),
							"-token", sessionToken,
							"-url", BackendClient.API_URI.toString() //
					}));
			if (FabricLoader.getInstance().isDevelopmentEnvironment())
				command.add("-dev");
			var process = new ProcessBuilder(command)
					.directory(HELPER_DIR.toFile())
					.redirectError(ProcessBuilder.Redirect.INHERIT)
					.start();
			var reader = process.inputReader();
			String line;
			while (true) {
				line = reader.readLine();
				if (line == null)
					throw new HelperBinaryIsNotRunningException();
				if (line.contains("path"))
					break;
			}
			helperStdOut = gson.fromJson(line, HelperStdOut.class);
		} catch (IOException _) {
			LOGGER.warn("helperのバイナリがみつからないんだヨォ！チェケラ!");
			throw new HelperBinaryIsNotRunningException();
		}
		try {
			client = new HelperClient(serverId, helperStdOut.path);
			HelperSession.serverId = serverId;
		} catch (FileNotFoundException _) {
			throw new HelperBinaryIsNotRunningException();
		}
	}

	public static String getLastState() {
		return lastState;
	}

	public static int getLastPort() {
		return lastPort;
	}

	public static String getErrorMessage() {
		return errorMessage;
	}

	public static void main(String[] args) throws Exception {
		Runtime.getRuntime().addShutdownHook(new Thread(HelperSession::stop));
		start("31db3707-0d4e-426c-addd-67137cfd6f6f");
		for (int i = 0; i < 60; i++) {
			System.out.println(lastState + " " + role + " " + errorMessage);
			Thread.sleep(1000);
		}
	}

}

class HelperStdOut {
	String path;
}
