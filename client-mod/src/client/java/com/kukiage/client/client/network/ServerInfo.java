package com.kukiage.client.client.network;
public class ServerInfo {
	public String ID;
	public String Name;
	public String OwnerID;
	public String CreatedAt;
	public String UpdatedAt;

	@Override
	public String toString() {
		return String.format("id(%s) name(%s) owner_id(%s), created_at(%s) updated_at(%s)", ID, Name, OwnerID, CreatedAt, UpdatedAt);
	}
}
