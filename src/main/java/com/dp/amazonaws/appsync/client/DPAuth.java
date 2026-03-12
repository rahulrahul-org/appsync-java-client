package com.dp.amazonaws.appsync.client;

public interface DPAuth {

	public String signUp(String user, String pass) throws Exception;
	
	public String signIn(String user, String pass) throws Exception;
	
	public String refreshAuthToken(String refreshToken) throws Exception;
	
	public String signOut(String user);
	
	public String removeUser(String user, String pass);
	
}
