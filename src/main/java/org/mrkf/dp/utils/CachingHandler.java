package org.mrkf.dp.utils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Properties;

import org.mrkf.dp.amazonaws.appsync.utils.AppSyncUtils;

public class CachingHandler {

	public static CachingHandler initHandler(String env) throws Exception {
		CachingHandler handler = new CachingHandler();
		tokenFile = new File("tokens." + env);
		init(env);
		return handler;
	}

	private CachingHandler() {
	}

	static File tokenFile = null;
	static FileInputStream fis = null;
	static FileOutputStream fos = null;
	static String apiEndPoint = null;
	static String cdnEndPoint = null;
	static Properties props = new Properties();
	private static String appSyncAuthType;
	private static String cognitoIdentityPoolId;
	private static String cognitoUserPoolClientId;
	private static String cognitoUserPoolId;

	private static void init(String env) throws Exception {
		initConfigFile(env);
		initTokenFile(env);
	}

	private static void initTokenFile(String env) throws Exception {
		if (isNewTokenRequired())
			signIn(env);

		if (isTokenEntriesRefreshRequired()) {
			System.out.println("Token Refresh is required!!");
			refreshTokenEntries(env);
		}
	}

	private static void loadProps() throws IOException {
		// TODO Auto-generated method stub

		fis = new FileInputStream(tokenFile);
		props.load(fis);
		fis.close();
	}

	private static boolean isNewTokenRequired() throws IOException {
		// TODO Auto-generated method stub
		if (!tokenFile.exists()) {
			tokenFile.createNewFile();
			// create entries
			return true;
		}

		loadProps();

		if (get("ACCESS_TOKEN") == null || get("ID_TOKEN") == null || get("DEVICE_ID") == null
				|| get("REFRESH_TOKEN") == null)
			return true;

		return false;
	}

	private static boolean isTokenEntriesRefreshRequired() throws IOException, ParseException {
		// If Token is expired but the essential values exist, just refresh the token.
		if (isAccessTokenExpired() && (get("ACCESS_TOKEN") != null && get("ID_TOKEN") != null
				|| get("DEVICE_ID") != null || get("REFRESH_TOKEN") != null)) {
			return true;
		}
		return false;
	}

	private static void initConfigFile(String env) throws IOException {
		try {
			Properties props = new Properties();

			ClassLoader classLoader = CachingHandler.class.getClassLoader();
			
			System.out.println(classLoader.getName());
			System.out.println(CachingHandler.class.getClass().getResource("dpappsync_" + env + ".properties"));
			props.load(classLoader.getResourceAsStream("dpappsync_" + env + ".properties"));
			apiEndPoint = props.getProperty("APPSYNC_ENDPOINT");
			cdnEndPoint = props.getProperty("CDN_URL");
			appSyncAuthType = props.getProperty("AUTH_TYPE");
			cognitoIdentityPoolId = props.getProperty("COGNITO_IDENTITY_POOL_ID");
			cognitoUserPoolClientId = props.getProperty("COGNITO_USER_POOL_CLIENT_ID");
			cognitoUserPoolId = props.getProperty("COGNITO_USER_POOL_ID");
		} catch (FileNotFoundException e) {
			// TODO Auto-generated catch block
			System.err.println("File: dpappsync_" + env + ".properties MUST exist with apppropriate values for: ");
			System.err.println(
					"APPSYNC_ENDPOINT, CDN_URL, AUTH_TYPE, COGNITO_IDENTITY_POOL_ID, COGNITO_USER_POOL_CLIENT_ID, COGNITO_USER_POOL_ID");
			e.printStackTrace();
			System.exit(1);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			System.exit(1);
		}
	}

	public static String get(String cacheKey) throws IOException {
		System.out.println("Looking for: " + cacheKey);
		System.out.println("Value: " + (String) props.get(cacheKey));
		return (String) props.get(cacheKey);
	}

	public static void refreshTokenEntries(String env) throws Exception {
		AppSyncUtils helper = AppSyncUtils.getAppsyncHelper(env);
		helper.refreshAuthToken();
	}

	public static void signIn(String env) throws Exception {
		AppSyncUtils helper = AppSyncUtils.getAppsyncHelper(env);
		helper.generateAuthToken();
	}

	public static String getApiEndPoint() {
		return apiEndPoint;
	}

	public static String getCdnEndPoint() {
		return cdnEndPoint;
	}

	public static String getAuthType() {
		return appSyncAuthType;
	}

	public static String getCognitoIdentityPoolId() {
		return cognitoIdentityPoolId;
	}

	public static String getCognitoUserPoolClientId() {
		return cognitoUserPoolClientId;
	}

	public static String getCognitoUserPoolId() {
		return cognitoUserPoolId;
	}

	public static void put(String cacheKey, String cacheValue, String comments) throws IOException {
		props.put(cacheKey, cacheValue);
		fos = new FileOutputStream(tokenFile);
		props.store(fos, comments);
		fos.close();
	}

	public static void main(String args[]) throws Exception {
		initHandler("dev");
		remove("REFRESH_TOKEN");
	}

	public static void remove(String cacheKey) throws IOException {
		if (props.get(cacheKey) != null) {
			props.remove(cacheKey);
			fos = new FileOutputStream(tokenFile);
			props.store(fos, "Updated");
			fos.close();
		}
	}

	public static Date getCacheCreationDate() throws IOException, ParseException {
		fis = new FileInputStream(tokenFile);
		BufferedReader br = new BufferedReader(new InputStreamReader(fis));
		String commentLine = br.readLine();
		if (commentLine.startsWith("#")) {
			commentLine = commentLine.substring(1);
			SimpleDateFormat sdf = new SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy");
			Date d = sdf.parse(commentLine);
			fis.close();
			return d;
		}

		return null;
	}

	public static void refresh(String env) throws Exception {
		// TODO Auto-generated method stub
		initTokenFile(env);
	}

	public static boolean isAccessTokenExpired() throws IOException, ParseException {
		Date creationDate = CachingHandler.getCacheCreationDate();
		if (creationDate == null)
			return true;
		Date current = new Date();
		long secs = (current.getTime() - creationDate.getTime()) / 1000;
		int hours = (int) (secs / 3600);
		secs = secs % 3600;
		int mins = (int) (secs / 60);
		secs = secs % 60;
		System.out.println("Hours: " + hours);
		System.out.println("Minutes: " + mins);
		System.out.println("Seconds: " + secs);
		if (hours >= 1) {
			System.out.println("Hours exceeded threshold in token cache.");
			return true;
		}
		return false;
	}

	public static void removeCache() {
		// TODO Auto-generated method stub
		props = null;
		tokenFile.delete();
	}
}