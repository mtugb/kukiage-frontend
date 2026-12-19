package com.kukiage.client.client.network;

import java.io.FileNotFoundException;
import java.io.IOException;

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

	public static void connect(String serverId) throws OldSessionExistsException, HelperBinaryIsNotRunningException {
		if (client != null)
			throw new OldSessionExistsException();
		try {
			client = new HelperClient(serverId);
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
}
