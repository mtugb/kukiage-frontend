package com.kukiage.client.client.network;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.UnixDomainSocketAddress;
import java.nio.file.Path;

import com.google.gson.Gson;

/**
 * HelperClient
 * helperとコミュニケーションを行うためのクライアント
 */

public class HelperClient {
	private final Path helperSocketFilePath;
	private UnixDomainClient client = null;
	private volatile String lastState = "connecting";
	private volatile int lastPort;
	private Thread msgAwaitingThread = null;
	private Gson gson = new Gson();

	public HelperClient(String serverId, String socketPath) throws FileNotFoundException {
		helperSocketFilePath = Path.of(socketPath);
		try {
			client = new UnixDomainClient(UnixDomainSocketAddress.of(helperSocketFilePath));
		} catch (IOException _) {
			throw new FileNotFoundException(helperSocketFilePath.toAbsolutePath().toString());
		}
		msgAwaitingThread = new Thread(() -> {
			try {
				while (true) {
					var res = gson.fromJson(client.readLine(), State.class);
					lastPort = res.port;
					lastState = res.state;
				}
			} catch (IOException _) {
				lastState = "disconnected";
			}
		});
		// HelperClientとかが止まった時にmsgAwaitingThreadがゾンビプロセスになるのを防ぐ
		msgAwaitingThread.setDaemon(true);
		msgAwaitingThread.start();
	}

	public void hostMinecraftServer() throws IOException {
		client.sendMessage("host\n");
	}

	public void stopMinecraftServer() throws IOException {
		client.sendMessage("stop\n");
	}

	public void joinMinecraftServer() throws IOException {
		client.sendMessage("join\n");
	}

	public void acceptEula() throws IOException {
		client.sendMessage("accept\n");
	}

	public void close() throws IOException {
		msgAwaitingThread.interrupt();
		client.close();
	}

	public String getLastState() {
		return lastState;
	}

	public int getLastPort() {
	    return lastPort;
	}

	public static void main(String[] args) {
		/* HelperSessionの方にテストを任せる */
	}
}

class State {
	String state;
	int port;
}
