package org.mrkf.dp.amazonaws.appsync.utils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.MalformedURLException;
import java.net.ProtocolException;
import java.net.URI;
import java.net.URL;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Date;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

import javax.net.ssl.HttpsURLConnection;

import org.json.JSONException;
import org.json.JSONObject;
import org.mrkf.dp.amazonaws.appsync.auth.AppSyncCognitoOTPAuth;
import org.mrkf.dp.amazonaws.appsync.auth.DPAuth;
import org.mrkf.dp.amazonaws.appsync.client.Mutations;
import org.mrkf.dp.amazonaws.appsync.schema.APIRequest;
import org.mrkf.dp.utils.CachingHandler;
import org.mrkf.dp.utils.DPLogger;

import com.amazonaws.AmazonClientException;
import com.amazonaws.ClientConfiguration;
import com.amazonaws.DefaultRequest;
import com.amazonaws.Request;
import com.amazonaws.Response;

import com.amazonaws.auth.EnvironmentVariableCredentialsProvider;
import com.amazonaws.http.AmazonHttpClient;
import com.amazonaws.http.ExecutionContext;
import com.amazonaws.http.HttpMethodName;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.cognitoidentity.AmazonCognitoIdentity;
import com.amazonaws.services.cognitoidentity.AmazonCognitoIdentityClientBuilder;
import com.amazonaws.services.cognitoidentity.model.Credentials;
import com.amazonaws.services.cognitoidentity.model.GetCredentialsForIdentityRequest;
import com.amazonaws.services.cognitoidentity.model.GetCredentialsForIdentityResult;
import com.amazonaws.services.cognitoidentity.model.GetIdRequest;
import com.amazonaws.services.cognitoidentity.model.GetIdResult;
import com.amazonaws.services.cognitoidp.AWSCognitoIdentityProvider;
import com.amazonaws.services.cognitoidp.AWSCognitoIdentityProviderClientBuilder;
import com.amazonaws.util.StringInputStream;

public class AppSyncUtils {

	private static DPAuth dpAuth = null;
	private Credentials credentials;
	static AWSCognitoIdentityProvider cognitoIdProviderClient = AWSCognitoIdentityProviderClientBuilder.standard()
			.withRegion(Regions.AP_SOUTHEAST_2).build();

	static AppSyncCognitoOTPAuth appsyncAuth = null;

	protected static String phoneNumber = null;

	public static AppSyncUtils getAppsyncHelper(String env) throws Exception {
		dpAuth = new AppSyncCognitoOTPAuth(env);
		return new AppSyncUtils();
	}

	public static String getAuthToken() throws Exception {
		if (CachingHandler.isAccessTokenExpired())
			return dpAuth.refreshAuthToken(CachingHandler.get("REFRESH_TOKEN"));
		return CachingHandler.get("ACCESS_TOKEN");
	}

	public static String refreshAuthToken() throws Exception {
//		getMobileNumber();
		return dpAuth.refreshAuthToken(CachingHandler.get("REFRESH_TOKEN"));
	}

	public static String generateAuthToken() throws Exception {
		getMobileNumber();
		return dpAuth.signIn(phoneNumber, "xxxxxxxxxxxx");
	}

	public static String getMobileNumber() throws IOException {
		// TODO Auto-generated method stub
		while (true) {
			System.out
					.print("Please enter your mobile number for authentication (Including country code with + sign): ");
			String allCountryRegex = "^\\+\\d{1,3}((\\(\\d{1,3}\\))|\\d{1,3})[- .]?\\d{3,4}[- .]?\\d{4}$";

			BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
			phoneNumber = reader.readLine();

			if (phoneNumber == null || !phoneNumber.matches(allCountryRegex)) {
				System.err
						.println("Invalid phone number. Please make sure to enter valid number with no spaces after +<country code>.");
				continue;
			} else {
				phoneNumber = phoneNumber.trim().replaceAll("\\s", "");
				break;
			}
		}
		return phoneNumber;
	}

	public void uploadMediaRequest(byte[] bytes, String mediaKey, String cdn, String devId) throws Exception {
		String ep = cdn + "/raw/images/" + mediaKey;
		URL url = new URL(ep);
		System.out.println("Uploading at: " + ep);
		HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();

		conn.setRequestMethod("PUT");
		conn.setRequestProperty("X-Forwarded-DP-DeviceId", devId);
		conn.setRequestProperty("Content-Type", "image/jpeg; charset=utf-8");
		conn.setRequestProperty("x-amz-acl", "bucket-owner-full-control");
		conn.setRequestProperty("authorization", "Bearer " + getAuthToken());

		conn.setDoOutput(true);

		OutputStream os = conn.getOutputStream();

		os.write(bytes);
		os.flush();

		InputStream is = conn.getInputStream();
		BufferedReader br1 = new BufferedReader(new InputStreamReader(is));

		System.out.println("Response Code:" + conn.getResponseCode());
		System.out.println("Response Message:" + conn.getResponseMessage());
		os.close();
		is.close();
	}

	public String sendRequest(String endpoint, APIRequest requestBody) throws Exception {
		System.out.println("Inside SendGetRequest" + requestBody);
		AppSyncServiceErrorHandler handler = new AppSyncServiceErrorHandler();
		Response<String> rsp = null;
		Request<Void> request = new DefaultRequest<Void>("appsync");
		String authToken = getAuthToken();
		// We need to refresh device ID in the request after this.
		refreshDeviceId(requestBody);
		try {
			request.setHttpMethod(HttpMethodName.POST);
			request.setEndpoint(URI.create(endpoint));
			request.setResourcePath("graphql");
			request.addHeader("authorization", authToken);
			request.addHeader("Content-type", "application/json; charset=utf-8");
			// Fill with other request body
			JSONObject json = new JSONObject();

			// Special case for AddUser -> Will be called automatically if there is no
			// requestBody
//			if (requestBody == null) {
//				String devId = CachingHandler.get("DEVICE_ID");
//				requestBody = Mutations.getAddUserV2(devId);
//			}

			json.put("query", requestBody);

			System.out.println("Request Body..." + json.toString());

			request.setContent(new StringInputStream(json.toString()));

			DPLogger.logInfo(request.toString() + json.toString(), this.getClass().getName(),
					new Throwable().getStackTrace()[0].getMethodName());
			// Execute and get the response
			rsp = new AmazonHttpClient(new ClientConfiguration()).requestExecutionBuilder()
					.executionContext(new ExecutionContext(true)).request(request).errorResponseHandler(handler)
					.execute(new AppSyncServiceResponseHandler());
		} catch (AmazonClientException ace) {
			ace.getMessage();
			int statusCode = handler.getStatusCode();
			if (statusCode == 401) {
				System.out.println("Trying to get refresh token from cache...");
				authToken = dpAuth.refreshAuthToken(null);
				request.addHeader("authorization", authToken);
				rsp = new AmazonHttpClient(new ClientConfiguration()).requestExecutionBuilder()
						.executionContext(new ExecutionContext(true)).request(request).errorResponseHandler(handler)
						.execute(new AppSyncServiceResponseHandler());
			}
		}
		String response = null;
		if (rsp != null)
			response = rsp.getAwsResponse();
		System.out.println("Response = " + response);

		return response;
	}

	private void refreshDeviceId(APIRequest requestBody) throws JSONException, IOException {
		// TODO Auto-generated method stub
		System.out.println("Refreshing device ID....");
		if (requestBody.getInput() != null)
			requestBody.getInput().put("deviceId", CachingHandler.get("DEVICE_ID"));
	}

	public Credentials authenticate(String identityPool) throws FileNotFoundException, IOException, ParseException {
		if (identityPool == null || identityPool.trim().isEmpty()) {
			throw new RuntimeException("Identity Pool cannot be null or empty");
		}
		login(identityPool);
		return this.credentials;
	}

	private void login(String identityPoolId) throws FileNotFoundException, IOException, ParseException {

		if (!cachedCredentials(identityPoolId)) {

			AmazonCognitoIdentity client = AmazonCognitoIdentityClientBuilder.standard()
					.withRegion(Regions.AP_SOUTHEAST_2).withCredentials(new EnvironmentVariableCredentialsProvider())
					.build();

			GetIdRequest request = new GetIdRequest();

			request.setIdentityPoolId(identityPoolId);

			GetIdResult result = client.getId(request);

			String identityId = result.getIdentityId();

			GetCredentialsForIdentityRequest getCredentialsForIdentityRequest = new GetCredentialsForIdentityRequest();
			getCredentialsForIdentityRequest.setIdentityId(identityId);
			GetCredentialsForIdentityResult getCredentialsForIdentityResult = client
					.getCredentialsForIdentity(getCredentialsForIdentityRequest);
			this.credentials = getCredentialsForIdentityResult.getCredentials();

			System.out.println(this.credentials);
			cacheCredentials(identityPoolId);

		} else {
			System.out.println("Printing cached credentials...");
			System.out.println(this.credentials);
		}

	}

	private void cacheCredentials(String identityPoolId) throws FileNotFoundException, IOException {
		// TODO Auto-generated method stub
		// System.out.println(this.credentials);
		Properties props = new Properties();
		props.setProperty("ACCESS_KEY_ID", credentials.getAccessKeyId());
		props.setProperty("SECRET_ACCESS_KEY", credentials.getSecretKey());
		props.setProperty("SESSION_TOKEN", credentials.getSessionToken());
		props.setProperty("EXPIRATION_DATE", credentials.getExpiration().toString());
		props.store(new FileOutputStream(new File(getFileName(identityPoolId))), "Some Comments");
	}

	private boolean cachedCredentials(String identityPoolId) throws FileNotFoundException, IOException, ParseException {
		// TODO Auto-generated method stub
		File cache = new File(getFileName(identityPoolId));
		Properties props = new Properties();
		if (cache.exists()) {
			props.load(new FileInputStream(cache));
			if (props.getProperty("ACCESS_KEY_ID") != null && props.getProperty("SECRET_ACCESS_KEY") != null
					&& props.getProperty("SESSION_TOKEN") != null && props.getProperty("EXPIRATION_DATE") != null) {
				if (!isCredentialsExpired(props.getProperty("EXPIRATION_DATE"))) {
					System.out.println("Credentials in Cache still valid...");
					credentials = new Credentials();
					credentials.setAccessKeyId(props.getProperty("ACCESS_KEY_ID"));
					credentials.setSecretKey(props.getProperty("SECRET_ACCESS_KEY"));
					credentials.setSessionToken(props.getProperty("SESSION_TOKEN"));

					Date expiration = new SimpleDateFormat("EEE MMM dd HH:mm:ss zzz yyyy")
							.parse(props.getProperty("EXPIRATION_DATE"));
					credentials.setExpiration(expiration);
				} else {
					System.out.println("Credentials in Cache Expired. Refreshing the creds...");
					return false;
				}

			} else {
				cache.createNewFile();
				return false;
			}
		} else {
			cache.createNewFile();
			return false;
		}
		return true;

	}

	private boolean isCredentialsExpired(String expirationDate) throws ParseException {
		// TODO Auto-generated method stub
		Date expiration = new SimpleDateFormat("EEE MMM dd HH:mm:ss zzz yyyy").parse(expirationDate);

		long expiryTime = expiration.getTime();
		long now = new Date().getTime();
		long diff = TimeUnit.MINUTES.convert((expiryTime - now), TimeUnit.MILLISECONDS);
		System.out.println("Expiry Time: " + expiryTime);
		System.out.println("Current Time: " + now);
		System.out.println("Diff: " + diff);

		if (diff > 0) {
			return false;
		}
		return true;
	}

	private String getFileName(String identityPoolId) {
		// TODO Auto-generated method stub
		return identityPoolId.substring(identityPoolId.indexOf(":") + 1);
	}

	public void signOut(String user) {
		// TODO Auto-generated method stub
		dpAuth.signOut(user);
	}

}