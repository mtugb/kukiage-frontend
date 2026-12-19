package com.kukiage.client.client.network;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.UnixDomainSocketAddress;
import java.nio.file.Path;

/**
 * HelperClient
 * helperとコミュニケーションを行うためのクライアント
 */

public class HelperClient {
	private final Path helperSocketFilePath;
	private UnixDomainClient client = null;
	private volatile String lastState = null;
	private Thread msgAwaitingThread = null;

	public HelperClient(String serverId) throws FileNotFoundException {
		helperSocketFilePath = Path.of(System.getProperty("user.home"),
				".config/serverman/servers/test",
				serverId,
				"/control.sock"
				);
		try {
			client = new UnixDomainClient(UnixDomainSocketAddress.of(helperSocketFilePath));
		} catch (IOException _) {
			throw new FileNotFoundException(helperSocketFilePath.toAbsolutePath().toString());
		}
		msgAwaitingThread = new Thread(() -> {
			try {
				while (true) {
					lastState = client.readLine();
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

	public void close() throws IOException {
		msgAwaitingThread.interrupt();
		client.close();
	}

	public String getLastState() {
		return lastState;
	}

	public static void main(String[] args) {
		try {
			var client = new HelperClient("d28ff407-aa90-4bb7-b5bf-f3fa026c5c0a");
			client.hostMinecraftServer();
			Runtime.getRuntime().addShutdownHook(new Thread(() -> {
				try {
					client.stopMinecraftServer();
				} catch (Exception e) {
				}
				System.out.println("shutdown..");
			}));
			try {
				int i = 0;
				while (i < 40) {
					System.out.println(client.getLastState());
					Thread.sleep(1000);
					i++;
				}
			} catch (Exception e) {
				// TODO: handle exception
			}
		} catch (Exception _) {
		}
	}
}

class State {
	String state;
}
