package org.mrkf.dp.amazonaws.appsync.auth;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import org.mrkf.dp.amazonaws.appsync.utils.AppSyncUtils;
import org.mrkf.dp.utils.CachingHandler;

import com.amazonaws.auth.AWSCredentials;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.cognitoidp.AWSCognitoIdentityProvider;
import com.amazonaws.services.cognitoidp.AWSCognitoIdentityProviderClientBuilder;
import com.amazonaws.services.cognitoidp.model.AttributeType;
import com.amazonaws.services.cognitoidp.model.AuthFlowType;
import com.amazonaws.services.cognitoidp.model.AuthenticationResultType;
import com.amazonaws.services.cognitoidp.model.ChallengeNameType;
import com.amazonaws.services.cognitoidp.model.GetUserRequest;
import com.amazonaws.services.cognitoidp.model.GetUserResult;
import com.amazonaws.services.cognitoidp.model.GlobalSignOutRequest;
import com.amazonaws.services.cognitoidp.model.GlobalSignOutResult;
import com.amazonaws.services.cognitoidp.model.InitiateAuthRequest;
import com.amazonaws.services.cognitoidp.model.InitiateAuthResult;
import com.amazonaws.services.cognitoidp.model.NotAuthorizedException;
import com.amazonaws.services.cognitoidp.model.RespondToAuthChallengeRequest;
import com.amazonaws.services.cognitoidp.model.RespondToAuthChallengeResult;
import com.amazonaws.services.cognitoidp.model.SignUpRequest;
import com.amazonaws.services.cognitoidp.model.SignUpResult;
import com.amazonaws.services.cognitoidp.model.UpdateUserAttributesRequest;
import com.amazonaws.services.cognitoidp.model.UpdateUserAttributesResult;
import com.amazonaws.services.cognitoidp.model.UserNotFoundException;
import com.amazonaws.services.cognitoidp.model.UsernameExistsException;
import com.amazonaws.services.cognitoidp.model.InvalidParameterException;

public class AppSyncCognitoOTPAuth implements DPAuth {

	private AuthType authType;
	private String cognitoPoolId;
	private String cognitoIdentityId;
	private String cognitoPoolClientId;
	private AWSCredentials credentials;
	private String phoneNumber;
	private String authToken;
	private String refreshToken;
	private String idToken;
	private String sessionToken;

	static AWSCognitoIdentityProvider cognitoIdProviderClient = AWSCognitoIdentityProviderClientBuilder.standard()
			.withRegion(Regions.AP_SOUTHEAST_2).build();

	public AppSyncCognitoOTPAuth(String env) throws Exception {
		authType = AuthType.COGNITO_USER_POOL;
		this.loadConfiguration("dpappsync_" + env + ".properties");
	}

	private String authenticateWithPhoneNumber(String phoneNumber)
			throws IOException, ParseException, InterruptedException {
		RespondToAuthChallengeResult result;
		result = constructAuthResult(phoneNumber);
		this.authToken = result.getAuthenticationResult().getAccessToken();
		this.idToken = result.getAuthenticationResult().getIdToken();
		this.refreshToken = result.getAuthenticationResult().getRefreshToken();
		this.sessionToken = result.getSession();
		return result.getAuthenticationResult().getAccessToken();
	}

	private RespondToAuthChallengeResult constructAuthResult(String phoneNumber)
			throws IOException, ParseException, InterruptedException {

		RespondToAuthChallengeResult result = null;

		result = authenticateUserWithOTP(phoneNumber);

		saveInCache(result.getAuthenticationResult().getAccessToken(), result.getAuthenticationResult().getIdToken(),
				result.getAuthenticationResult().getRefreshToken(), result.getSession());
		return result;
	}

	private void updateAttributes(String phoneNumber) throws IOException {
		// TODO Auto-generated method stub
		System.out.println("Updating user attributes...");
		UpdateUserAttributesRequest updateRequest = new UpdateUserAttributesRequest();
		updateRequest.setAccessToken(CachingHandler.get("ACCESS_TOKEN"));
//		updateRequest.setAccessToken(CachingHandler.get("ACCESS_TOKEN"));
		List<AttributeType> attrs = new ArrayList<AttributeType>();
		AttributeType attr = new AttributeType();
		attr.setName("custom:Flatporm");
		attr.setValue("KAVA");
		attrs.add(attr);
		updateRequest.setUserAttributes(attrs);
		UpdateUserAttributesResult res = cognitoIdProviderClient.updateUserAttributes(updateRequest);
		System.out.println(res);
	}

	private RespondToAuthChallengeResult readTokensFromCache()
			throws IOException, ParseException, InterruptedException {
		// TODO Auto-generated method stub
		String accessToken = CachingHandler.get("ACCESS_TOKEN");
		String idToken = CachingHandler.get("ID_TOKEN");
		String refreshToken = CachingHandler.get("REFRESH_TOKEN");
		if (accessToken == null || idToken == null || refreshToken == null)
			return null;
		if (CachingHandler.isAccessTokenExpired()) {
			System.out.println("Token expired! Refreshing...");
			accessToken = this.refreshAuthToken(refreshToken);
		}
		RespondToAuthChallengeResult result = new RespondToAuthChallengeResult();
		result.setAuthenticationResult(new AuthenticationResultType());
		result.getAuthenticationResult().setAccessToken(accessToken);
		result.getAuthenticationResult().setIdToken(idToken);
		result.getAuthenticationResult().setRefreshToken(refreshToken);
		return result;
	}

	private static void saveInCache(String accessToken, String idToken, String refreshToken, String sessionToken)
			throws IOException {
		CachingHandler.put("ACCESS_TOKEN", accessToken, "Access Credentials");
		CachingHandler.put("ID_TOKEN", idToken, null);
		CachingHandler.put("REFRESH_TOKEN", refreshToken, null);
		if (sessionToken != null)
			CachingHandler.put("SESSION_TOKEN", sessionToken, null);
	}

	private RespondToAuthChallengeResult authenticateUserWithOTP(String username)
			throws IOException, InterruptedException {

		InitiateAuthRequest initiateAuthRequest = new InitiateAuthRequest();
		initiateAuthRequest.setAuthFlow(AuthFlowType.CUSTOM_AUTH);
		initiateAuthRequest.setClientId(this.cognitoPoolClientId);
		initiateAuthRequest.addAuthParametersEntry("USERNAME", username);
		initiateAuthRequest.addAuthParametersEntry("PHONE_NUMBER", username);
		initiateAuthRequest.addAuthParametersEntry("PASSWORD", "xxxxxxxx");
		initiateAuthRequest.addClientMetadataEntry("custom:Platform", "web");

		InitiateAuthResult res = null;
		int retryCount = 0;
		RespondToAuthChallengeResult result = null;
		while (retryCount <= 3) {
			try {
				res = cognitoIdProviderClient.initiateAuth(initiateAuthRequest);
			} catch (UserNotFoundException unfe) {
				System.out.println(unfe.getErrorMessage());
				cognitoIdProviderClient.signUp(createSignUpRequest(username));
				res = cognitoIdProviderClient.initiateAuth(initiateAuthRequest);
			} catch (InvalidParameterException ipe) {
				System.err.println(ipe.getErrorMessage());
				System.out.println("Incorrect Phone number. Please try again!");
			}

			System.out.print("Please Enter your OTP sent on " + username + " : ");
			BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
			String code = br.readLine();
			System.out.println("Sending session: " + res.getSession());
			RespondToAuthChallengeRequest response = new RespondToAuthChallengeRequest();

			response.addChallengeResponsesEntry("ANSWER", code);
			response.setClientId(this.cognitoPoolClientId);
			response.setChallengeName(ChallengeNameType.CUSTOM_CHALLENGE);
			response.setSession(res.getSession());
			response.addChallengeResponsesEntry("USERNAME", username);

			try {
				result = cognitoIdProviderClient.respondToAuthChallenge(response);
			}catch(InvalidParameterException ipe) {
				System.err.println("Code is incorrect. Please verify and try again. Retrying " + retryCount + " of 3.");
				Thread.sleep(3000);
				continue;
			}
			if (result == null || result.getAuthenticationResult() == null
					|| result.getAuthenticationResult().getAccessToken() == null) {
				retryCount++;
				if (retryCount > 3) {
					System.err.println(
							"You have exceeded retries. Please try launching the app again after a few minutes. Exiting.. ");
					Thread.sleep(5000);
					System.exit(1);
				}
				System.err.println("Code is incorrect. Please verify and try again. Retrying " + retryCount + " of 3.");
				Thread.sleep(3000);
				continue;
			} else
				break;

		}
		System.out.println("Auth Result: " + result.getAuthenticationResult());
		System.out.println("Access Token:: " + result.getAuthenticationResult().getAccessToken());

		saveUUIDInCache(result.getAuthenticationResult().getAccessToken());
		return result;

	}

	private static void saveUUIDInCache(String accessToken) throws IOException {
		// TODO Auto-generated method stub
		GetUserRequest r = new GetUserRequest();
		r.setAccessToken(accessToken);
		GetUserResult userResult = cognitoIdProviderClient.getUser(r);

		System.out.println("====>User Attributes<====\n" + userResult.getUserAttributes());
		List<AttributeType> attrs = userResult.getUserAttributes();
		for (AttributeType attr : attrs) {
			System.out.println(attr);
			if (attr.getName().equals("sub")) {
				save("DEVICE_ID", attr.getValue());
			}
		}

	}

	private static void save(String key, String value) throws IOException {
		System.out.println("Saving Device ID: " + key + " Value: " + value);
		CachingHandler.put(key, value, "Device ID For Further requests");
	}

	@Override
	public String signUp(String user, String pass) throws IOException, ParseException {
		// TODO Auto-generated method stub
		if (user == null || pass == null)
			throw new IOException("User or password cannot be null");
		this.phoneNumber = user;
		SignUpResult signUpResult = cognitoIdProviderClient.signUp(createSignUpRequest(user));
		return signUpResult.getUserSub();
	}

	private SignUpRequest createSignUpRequest(String user) {
		// TODO Auto-generated method stub
		SignUpRequest r = new SignUpRequest();
		r.setClientId(this.cognitoPoolClientId);
		r.setPassword("xxxxxxxx");
		r.setUsername(user);
		List<AttributeType> attrs = new ArrayList<AttributeType>();
		AttributeType attr = new AttributeType();
		attr.setName("custom:Platform");
		attr.setValue("Java");
		attrs.add(attr);
		r.setUserAttributes(attrs);
//		cognitoIdProviderClient.signUp(r);
		return r;
	}

	@Override
	public String signIn(String user, String pass) throws IOException, ParseException, InterruptedException {
		// TODO Auto-generated method stub
		this.phoneNumber = user;
		return authenticateWithPhoneNumber(user);
	}

	@Override
	public String refreshAuthToken(String refreshToken) throws IOException, ParseException, InterruptedException {
		// TODO Auto-generated method stub
		System.out.println("In refresh auth token");
		AWSCognitoIdentityProvider cognitoIdProviderClient = AWSCognitoIdentityProviderClientBuilder.standard()
				.withRegion(Regions.AP_SOUTHEAST_2).build();
		System.out.println("Cognito Provider");
		// String refToken =
		// "eyJjdHkiOiJKV1QiLCJlbmMiOiJBMjU2R0NNIiwiYWxnIjoiUlNBLU9BRVAifQ.elXsChe_4XlO5I5RXCmuPfNdaly4JhCUFckYXSOb9kDXRHt-tiE8Z4x0f9jdnuL7EIEXCF32lifLuHWqqA0oFMFTYMpTUdwU-L7R7hHeeTzAxqTIrh_V4cvtD-8bAhQngdbIUBQoSIAMA8NPHiCChumN-MaGczvHLOSgfIoIcLiLVqTtb2sYuzqQWsVrNmHoEHcWKR1bzYVzokpv9anNo0yty_CbYGNB2LAD7Qo6t24wM3XaoFY7c4WC6o-vFejnzXpfSJf4y8t22kQ8zOCwrVShZzYNO8fiZo_fck2mp1NpChbIfdutjsPAGmzeiV4K-ez0lzGyNbtFCE860feT0w.5LY7Zfp4mJW0LSsq.-4YQQ6uaMWHk1UF15fzGqPC2Y-DU_ox3DLkTSZcDaUa3MX_viiJlQU4jyGDF9s255c7xPkSX_3VmxGfXYB4aGHzJ6xyJ_efyLeC-KGnMq32pekIySI0UxmuyPM2DSAhSdPf71HfROBTIg6HpQsHsKxfXM7MZM64XP5HHE_lJoywNhMpFDhUW-gCblTlm5vGv3Q8oxzA-Vna9RPD_2EQVcOX4YRjfGGJCZZxk1Sb43aQOzNlDQ_acUgQDtlbcaxEKiayMOfFvU3gzYw1FZ8mFLlP2LMuEKyE8PCf13YCAT5M_E8cRpfy1Q4YiCIADAHOpsNbQyYqRHfr-Sje8ezoibkTzFj0ZUhR2fFcNLM8ZtMQHDeC4E1XbqtNjemfs1nqdZMq--BB2LlGGxZUWCyGRXUF7kSWKumdzkLKHKWyJm9oGX1soBEj6WPDl0KYhT85IHAHq8qQDKZd7fqyUlmnLV4QysJ7pUuM6rk5-JK3gsSw5apQSlOK5SHH9d4uOUz_hmt74g6G-0G3YMTbHX9fMHkgL1UruGyiqHTnVaLMlS1ebzA117vSZANq-7RTfW9pai4XJYwySGExpNY2ezQ3kAoz9k_XxPpe1Y5zDcBWHIC-jxk1LVazjBrY-h0SeqFMrXwk1GbPpBSKYa3mVamH2wVKJeFp9eJh1Jgl0NQjMXAZtKokXg_iOibB0EzjCVJ4a_U52x8faWBBGf_njRLmdlgdJrAWC62Qgq88rJzVLbtY6EPgWGcJK_qYKpMQSJKLmgQP8GujyUK7joOY2kx824vTcjFAEGyYIxDRSkYaE73QdiTEJkjKGXjMORrWtN309bzs_LLIdoSeZVXrfDZNADSOYznsp3zUM3P4LDWfSCn8No68hIBF2AK_jA1VI5iWUh-ieIqmiXKZOYL4ryFJOMrpM419Isa4hlJj-0v9TMEXleaRejYU7TxTna64RO0Bqpqf8DkpO-INI03OJ19YuWbNMRXe_uR2UMXanfNBi76ZVfTBmbNJUjuQRBsD6ZqKn4Hbo_KrQc9fL56VKjAEdTVpx-G0fPjNb-9Kg_DPjUVOqZcm_g-Jnitprc68yfS54t8GanchHLOy7pXf6Dq__iIDkC_Um_g3DtWrgWjLsXbCb_YmGjeqkOS3wHFAyJWQzijoDMIICKrojE9dc2pZd2Qjr8KQLNQDmHzosM3aS9uNsXbaom1YbuKbDwYEP7LbgBTYlPgoOvkc7JnI_n1lkbOAPcQswhAEQx_dUsxBuh1lf3v0yLveww7ueu2q1M_T6EaKJc0xqU7TZnvzd3-_EgTI5l8OJAwu0CdauI3_xOWYmx0vo29bathrXXQDDN7hhlR2p6xrlKJDhsQ.aqiEsD7WE9U22xw04dv2Zw";

		System.out.println("Refresh token...");
		InitiateAuthRequest initiateAuthRequest = new InitiateAuthRequest();
		initiateAuthRequest.setAuthFlow(AuthFlowType.REFRESH_TOKEN);
		initiateAuthRequest.setClientId(this.cognitoPoolClientId);
		initiateAuthRequest.addAuthParametersEntry("REFRESH_TOKEN", refreshToken);

		InitiateAuthResult res = null;
		try {
			res = cognitoIdProviderClient.initiateAuth(initiateAuthRequest);
		} catch (NotAuthorizedException nae) { // Case 1: When the refresh token becomes invalid
			nae.printStackTrace();
			this.phoneNumber = AppSyncUtils.getMobileNumber();
			this.authenticateWithPhoneNumber(phoneNumber);
			res = new InitiateAuthResult();
			AuthenticationResultType authResultType = new AuthenticationResultType();
			authResultType.setAccessToken(this.authToken);
			authResultType.setIdToken(this.idToken);
			authResultType.setRefreshToken(this.refreshToken);
			res.setAuthenticationResult(authResultType);
			refreshToken = res.getAuthenticationResult().getRefreshToken();
		} catch (UserNotFoundException unfe) { // Case 2: User is gone from Cognito OR Tokens invalid
			System.out.println("In UserNotFoundException");
			System.out.println(unfe.getErrorMessage());
			try {
				this.phoneNumber = AppSyncUtils.getMobileNumber();
				System.out.println("Trying signing up..");
				this.signUp(this.phoneNumber, "xxxxxxx"); // Assuming user is gone
				System.out.println("Signup Done");
				return this.signIn(phoneNumber, "xxxxxxx");
			} catch (UsernameExistsException unee) { // Tokens were invalid
				System.out.println("User Name Exists");
				CachingHandler.remove("REFRESH_TOKEN");
				return this.signIn(phoneNumber, "xxxxxxx");
			}
		}
		if (initiateAuthRequest.getAuthParameters().containsKey("REFRESH_TOKEN")) {
			initiateAuthRequest.getAuthParameters().remove("REFRESH_TOKEN");
			initiateAuthRequest.addAuthParametersEntry("REFRESH_TOKEN", CachingHandler.get("REFRESH_TOKEN"));
		}

		res = cognitoIdProviderClient.initiateAuth(initiateAuthRequest);

		System.out.println(res.getAuthenticationResult());
		saveInCache(res.getAuthenticationResult().getAccessToken(), res.getAuthenticationResult().getIdToken(),
				refreshToken, res.getSession());
		return res.getAuthenticationResult().getAccessToken();
	}

	@Override
	public String signOut(String user) {
		// TODO Auto-generated method stub
		GlobalSignOutRequest request = new GlobalSignOutRequest();
		try {
			request.setAccessToken(CachingHandler.get("ACCESS_TOKEN"));
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		GlobalSignOutResult res = cognitoIdProviderClient.globalSignOut(request);
		System.out.println("Sign out ... done!!");
		GetUserRequest req = new GetUserRequest();
		try {
			req.setAccessToken(CachingHandler.get("ACCESS_TOKEN"));
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		GetUserResult r = cognitoIdProviderClient.getUser(req);
		System.out.println(r.getUserAttributes());
		return null;
	}

	@Override
	public String removeUser(String user, String pass) {
		// TODO Auto-generated method stub
		return null;
	}

	private void loadConfiguration(String configFile) {
		// TODO Auto-generated method stub
		this.authType = AuthType.valueOf(CachingHandler.getAuthType());
		this.cognitoIdentityId = CachingHandler.getCognitoIdentityPoolId();
		this.cognitoPoolClientId = CachingHandler.getCognitoUserPoolClientId();
		this.cognitoPoolId = CachingHandler.getCognitoUserPoolId();
	}
}