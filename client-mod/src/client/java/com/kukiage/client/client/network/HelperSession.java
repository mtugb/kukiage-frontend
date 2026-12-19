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

	static public String getServerId() {
		return serverId;
	}

	static void disconnect() throws IOException {
		if (client == null) return;
		client.close();
		client = null;
	}

	static void connect(String serverId) throws OldSessionExistsException, HelperBinaryIsNotRunningException {
		if (client != null)
			throw new OldSessionExistsException();
		try {
			client = new HelperClient();
		} catch (FileNotFoundException _) {
			throw new HelperBinaryIsNotRunningException();
		}
	}

	public void hostMinecraftServer() throws IOException {
		client.hostMinecraftServer();
	}

	public void stopMinecraftServer() throws IOException {
		client.stopMinecraftServer();
	}
}
