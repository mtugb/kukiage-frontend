package com.kukiage.client.client.network;

public class BackendException extends Exception {
	public enum ExceptionType {
		FAILED_TO_REACH_API_SERVER("バックエンドが起動していないまたは、通信が届きませんでした"),
		LOGIN_SESSION_EXPIRATION("セッションが切れました。再ログインが必要です"),
		OTHER_REQUEST_EXCEPTION("その他の例外"),
		MOJANG_LOGIN_FAILED("Mojangアカウントの確認に失敗しました");

		final public String msg;

		private ExceptionType(String msg) {
			this.msg = msg;
		}
	}

	public ExceptionType backendExceptionType;

	public BackendException(ExceptionType backendExceptionType) {
		this.backendExceptionType = backendExceptionType;
		super(backendExceptionType.msg);
	}

	private BackendException(String msg) {
		backendExceptionType = ExceptionType.OTHER_REQUEST_EXCEPTION;
		super(msg);
	}

	public static BackendException otherBackendExceptionOf(int status, String message) {
		return new BackendException(String.format("[%d] %s", status, message));
	}
}
