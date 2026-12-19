package com.kukiage.client.client.network;

import static com.kukiage.client.KukiageClientMod.LOGGER;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Path;

import com.google.gson.Gson;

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
	private static HelperClient client = null;
	private static String serverId = null;
	private static Path HELPER_DIR = Path.of(System.getProperty("user.home"), "kukiage-helper");
	static Gson gson = new Gson();

	private HelperSession() {
	}

	public static String getServerId() {
		return serverId;
	}

	public static void disconnect() throws IOException {
		HelperSession.serverId = null;
		if (client == null)
			return;
		client.close();
		client = null;
	}

	public static void connect(String serverId)
			throws OldSessionExistsException, HelperBinaryIsNotRunningException {
		HelperStdOut helperStdOut;
		if (client != null)
			throw new OldSessionExistsException();
		try {
			var process = new ProcessBuilder(
					HELPER_DIR.resolve("helper").toString(),
					"-id", serverId,
					"-url", "http://localhost:8080")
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
			return;
		}
		try {
			client = new HelperClient(serverId, helperStdOut.path);
			HelperSession.serverId = serverId;
		} catch (FileNotFoundException _) {
			throw new HelperBinaryIsNotRunningException();
		}
	}

	public static void hostMinecraftServer() throws IOException {
		client.hostMinecraftServer();
	}

	public static void stopMinecraftServer() throws IOException {
		client.stopMinecraftServer();
	}

	public static void acceptEula() throws IOException {
		client.acceptEula();
	}

	public static void main(String[] args) throws Exception {
		connect("31db3707-0d4e-426c-addd-67137cfd6f6f");
		Runtime.getRuntime().addShutdownHook(new Thread(() -> {
			try {
				stopMinecraftServer();
			} catch (IOException _) {
			}
		}));
		String prev = null;
		for (int i = 0; i < 300; i++) {
			var lastState = client.getLastState();
			if (lastState != null && !lastState.equals(prev)) {
				prev = lastState;
				System.out.println(lastState + " " + client.getLastPort());
				if (lastState.equals("available"))
					hostMinecraftServer();
				if (lastState.equals("eula"))
					acceptEula();
			}
			Thread.sleep(1000);
		}
	}
}

class HelperStdOut {
	String path;
}
