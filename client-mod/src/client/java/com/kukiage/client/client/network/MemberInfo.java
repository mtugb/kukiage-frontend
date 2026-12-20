// TODO: 書き直す。現状=AI-GENERATED
package com.kukiage.client.client.network;

/**
 * GET /servers/:id の members の1要素。<br>
 * 名前は入れ子の Account の中にある
 */
public class MemberInfo {
	public String AccountID;
	public AccountInfo Account;

	public static class AccountInfo {
		public String ID;
		public String Username;
	}
}
