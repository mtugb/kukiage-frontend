package com.kukiage.client.client.network;
import java.io.EOFException;
import java.io.IOException;
import java.net.SocketAddress;
import java.net.StandardProtocolFamily;
import java.net.UnixDomainSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

public class ApiLikeUnixDomainClient {
	// APIみたいに、こっちが動的にたたいた時しかメッセージが帰ってこないという仮定
	SocketChannel socketChannel = null;
	ByteBuffer buf = null;

	public ApiLikeUnixDomainClient(SocketAddress uri) throws IOException {
		this.socketChannel = SocketChannel.open(StandardProtocolFamily.UNIX);
		socketChannel.connect(uri);
		buf = ByteBuffer.allocate(1024);
	}

	private String getNext(char messageDelimiter) throws IOException {
		if( (int) messageDelimiter >= (1<<7) ) throw new IllegalArgumentException("messageDelimiter must be ascii character");
		// 何もなし+\nはposition=0
		while (buf.position()==0 || buf.get(buf.position()-1) != messageDelimiter) {
			if (socketChannel.read(buf) == -1)
				throw new EOFException();
		}
		buf.flip();
		String temp = StandardCharsets.UTF_8.decode(buf).toString();
		buf.clear();
		return temp;
	}

	private String getNext() throws IOException {
		return getNext('\n');
	}

	public String sendText(String text) throws IOException {
		socketChannel.write(ByteBuffer.wrap(text.getBytes(StandardCharsets.UTF_8)));
		return getNext();
	}

	public void close() throws IOException {
		socketChannel.close();
	}

	public static void main(String[] args) throws IOException {
		var client = new ApiLikeUnixDomainClient(UnixDomainSocketAddress.of(Path.of("/tmp/.ttt")));
		try {
			for (int i = 1; i <= 5; i++) {
				final String txt = "hello%03d\n".formatted(i);
				System.out.println("Now Sended " + txt);
				System.out.println("Now Received " + client.sendText(txt));
				Thread.sleep(1000);
			}
		} catch (InterruptedException e) {
		} catch (EOFException e) {
			System.out.println("Server disconnected");
		} finally {
			client.close();
		}
	}
}
