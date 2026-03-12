package com.dp.amazonaws.appsync.client;

import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;

import javax.imageio.ImageIO;
import javax.net.ssl.HttpsURLConnection;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class DPAppSyncClient {
	private String cdnURL = null;
	private String apiURL = null;

	AppSyncUtils helper = null;

	private AppSyncCognitoOTPAuth appsyncAuth = null;

	private static Properties props = new Properties();

	private DPAppSyncClient() {

	}

	public DPAppSyncClient(String apiEndPoint, String cdnEndPoint, String env) throws Exception {
		helper = AppSyncUtils.getAppsyncHelper(env);
		this.apiURL = apiEndPoint;
		this.cdnURL = cdnEndPoint;
	}
	
	
	public void testAddUser(String endpoint) throws Exception {
		String addUserResponse = helper.sendRequest(endpoint, null);
		if (addUserResponse == null)
			throw new NullPointerException();

		JSONObject jsonResponse = new JSONObject(addUserResponse);

		if (jsonResponse == null)
			throw new NullPointerException();
		JSONArray errors = null;
		if (!jsonResponse.isNull("errors")) {
			errors = jsonResponse.getJSONArray("errors");
			if (!errors.isNull(0)) {
				throw new Exception("An error occurred!!");
			}
		}
		Object o = ((JSONObject) jsonResponse.get("data")).get("addUser");
		if (o == null)
			throw new NullPointerException();
		JSONObject addUser = (JSONObject) o;
		String deviceId = addUser.getString("id");
		System.out.println(deviceId);
	}

	public void testAddPost() throws Exception {
		String addPostRequest = Mutations.getAddPost();
		JSONObject jsonRequest = new JSONObject(addPostRequest);
		JSONArray mediaKeys = jsonRequest.getJSONArray("mediaKeys");
		String devId = jsonRequest.getString("deviceId");
		JSONArray newMediaKeys = null;
		Set keys = new HashSet();
		for (int index = 0; index < mediaKeys.length(); ++index) {
			String mediaKey = (String) mediaKeys.get(index);

			uploadMedia(mediaKey, this.cdnURL, devId);

			mediaKey = devId + "_" + System.currentTimeMillis();
			keys.add(mediaKey);
			newMediaKeys = new JSONArray(keys);
		}
		jsonRequest.put("mediaKeys", newMediaKeys);
		jsonRequest.put("resizedKeys", newMediaKeys);
		System.out.println("Converted the request to add the post Metadata as: " + jsonRequest.toString());
		String addPostResponse = helper.sendRequest(this.apiURL, Mutations.convertToAddPostAPI(jsonRequest.toString()));
		JSONObject jsonResponse = new JSONObject(addPostResponse);
		if (jsonResponse == null)
			throw new NullPointerException("No JSON Response found");
		JSONObject data = (JSONObject) jsonResponse.get("data");
		if (data == null)
			throw new RuntimeException("No Data Returned");
		Object addPost = ((JSONObject) jsonResponse.get("data")).get("addPost");
		if (addPost == null || addPost.toString().equalsIgnoreCase("null")) {
			JSONArray errors = (JSONArray) jsonResponse.get("errors");
			if (errors != null) {
				JSONObject addPostPath = (JSONObject) errors.get(0);
				String errorMessage = (String) addPostPath.get("message");
				System.out.println("Error: " + errorMessage);
				System.out.println("Complete Error: " + errors.toString());
				return;
			} else {
				System.err.println("No Errors Found!");
			}
			return;
		}
		String postId = ((JSONObject) addPost).getString("id");
		System.out.println(postId);
	}

	private void uploadMedia(String mediaKey, String cdn, String devId) throws Exception {

		BufferedImage bi = ImageIO.read(new File("res/" + mediaKey));

		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		ImageIO.write(bi, "jpg", baos);
		byte[] bytes = baos.toByteArray();

		mediaKey = devId + "_" + System.currentTimeMillis();

		this.helper.uploadMediaRequest(bytes, mediaKey, cdn, devId);
	}


	private static JSONObject readJsonFile() throws IOException {
		BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream("posts.json")));
		StringBuffer buff = new StringBuffer();
		String line = reader.readLine();
		while (line != null) {
			buff.append(line);
			line = reader.readLine();
		}
		JSONObject jsonObj = new JSONObject(buff.toString());
		return jsonObj;
	}

	private static void deleteAllPosts(String table) {

	}

	public void testGetMyPost() throws IOException, Exception {
		String nextToken = null;
		while (true) {
			String myPostsResponse = helper.sendRequest(this.apiURL,
					Queries.convertToMyPostsAPI(nextToken));
			JSONObject response = new JSONObject(myPostsResponse);
			if (response.has("nextToken")) {
				nextToken = response.getString("nextToken");
				if (nextToken == null || nextToken.equals("null") || nextToken == "null")
					break;
			} else
				break;
		}
	}

	public void testSearchPostsByLocation(String location, String item) throws Exception {
		if (location == null && item == null)
			throw new NullPointerException("Both location and item cannot be null! ");
		String nextToken = null;
		while (true) {
			String searchPostsByLocationResponse = helper.sendRequest(this.apiURL, 
					Queries.convertToSearchPostsByLocationsAPI(location, item, nextToken));
			JSONObject response = new JSONObject(searchPostsByLocationResponse);
			if (response.has("data")) {
				if (response.getJSONObject("data").has("searchPostsByLocation")) {
					if (response.getJSONObject("data").getJSONObject("searchPostsByLocation").has("nextToken")
							&& !response.getJSONObject("data").getJSONObject("searchPostsByLocation")
									.isNull("nextToken")) {
						nextToken = response.getJSONObject("data").getJSONObject("searchPostsByLocation")
								.getString("nextToken");
						if (nextToken == null || nextToken.equals("null") || nextToken == "null")
							break;
					} else
						break;
				} else
					break;

			} else
				break;
		}
	}

	private List getListOfPostIds(String location, String item) throws Exception {
		List listOfPosts = new ArrayList();
		// TODO Auto-generated method stub
		if (location == null && item == null)
			throw new NullPointerException("Both location and item cannot be null! ");
		String nextToken = null;
		while (true) {
		String searchPostsByLocationResponse = helper.sendRequest(this.apiURL,
					Queries.convertToSearchPostsByLocationsAPI(location, item, nextToken));
			JSONObject response = new JSONObject(searchPostsByLocationResponse);
			if (response.has("data")) {
				if (response.getJSONObject("data").has("searchPostsByLocation")) {
					if (response.getJSONObject("data").getJSONObject("searchPostsByLocation").has("nextToken")
							&& !response.getJSONObject("data").getJSONObject("searchPostsByLocation")
									.isNull("nextToken")) {
						nextToken = response.getJSONObject("data").getJSONObject("searchPostsByLocation")
								.getString("nextToken");
						JSONArray items = response.getJSONObject("data").getJSONObject("searchPostsByLocation")
								.getJSONArray("items");
						for (Object postItem : items) {
							String postId = ((JSONObject) postItem).getString("id");
							listOfPosts.add(postId);
						}
						if (nextToken == null || nextToken.equals("null") || nextToken == "null")
							break;
					} else
						break;
				} else
					break;

			} else
				break;
		}
		return listOfPosts;
	}

	public void testSuggestSearchableLocation(String characters) throws Exception {
		// TODO Auto-generated method stub
		if (characters == null || characters.length() == 1) {
			System.out.println("Please enter at least 2 characters");
		}
		
		String suggestSearchableLocationResponse = helper.sendRequest(this.apiURL, Queries.convertToSuggestSearchableLocationsAPI(characters));
		JSONObject response = new JSONObject(suggestSearchableLocationResponse);
		System.out.println(response.toString());

		if (response.has("data")) {
			if (response.getJSONObject("data").has("suggestSearchableLocations")) {
				if (response.getJSONObject("data").getJSONObject("suggestSearchableLocations").has("items") && !response
						.getJSONObject("data").getJSONObject("suggestSearchableLocations").isNull("items")) {
					JSONArray items = response.getJSONObject("data").getJSONObject("suggestSearchableLocations")
							.getJSONArray("items");
					int size = items.length();
					for (int i = 0; i < size; ++i) {
						System.out.println(items.getString(i));
					}
				}
			}
		}
	}

	public void testSuggestSearchableItems(String characters) throws Exception {
		// TODO Auto-generated method stub
		if (characters == null || characters.length() == 1) {
			System.out.println("Please enter at least 2 characters");
		}
		String suggestSearchableLocationResponse = helper.sendRequest(this.apiURL, Queries.convertToSuggestSearchableItemsAPI(characters));
		JSONObject response = new JSONObject(suggestSearchableLocationResponse);
		System.out.println(response.toString());

		if (response.has("data")) {
			if (response.getJSONObject("data").has("suggestSearchableLocations")) {
				if (response.getJSONObject("data").getJSONObject("suggestSearchableLocations").has("items") && !response
						.getJSONObject("data").getJSONObject("suggestSearchableLocations").isNull("items")) {
					JSONArray items = response.getJSONObject("data").getJSONObject("suggestSearchableLocations")
							.getJSONArray("items");
					int size = items.length();
					for (int i = 0; i < size; ++i) {
						System.out.println(items.getString(i));
					}
				}
			}
		}
	}

	private String getPostIdFromUser() throws Exception {
		System.out.println("Enter the suburb - R for Ringwood and T for Truganina (R/T): ");
		BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
		String l = br.readLine();
		if (l != null && l.equalsIgnoreCase("R")) {
			List posts = getListOfPostIds("Ringwood, VIC, 3134", null);
			for (Object post : posts) {
				System.out.println((String) post);
			}
			System.out.println("Enter one of the post IDs from above: ");
			br = new BufferedReader(new InputStreamReader(System.in));
			l = br.readLine();
		}
		return l;
	}

	public void testGetPost() throws Exception {
		String l = getPostIdFromUser();
		getPost(l);
	}

	private JSONObject getPost(String l) throws Exception {
		// TODO Auto-generated method stub
		if (l == null)
			throw new NullPointerException("Both location and item cannot be null! ");
		String nextToken = null;
		String getPostResponse = helper.sendRequest(this.apiURL, Queries.convertToGetPostAPI(l));
		JSONObject response = new JSONObject(getPostResponse);
		System.out.println(response);
		return response;
	}

	public void testGetMyFavorites() throws JSONException, IOException, Exception {
		String nextToken = null;
		while (true) {
			String myFavoritesResponse = helper.sendRequest(this.apiURL,
					Queries.convertToMyFavoritesAPI(nextToken));
			JSONObject response = new JSONObject(myFavoritesResponse);
			if (response.has("nextToken")) {
				nextToken = response.getString("nextToken");
				if (nextToken == null || nextToken.equals("null") || nextToken == "null")
					break;
			} else
				break;
		}

	}

	public void testSearchPostsByCoordinates(float lat, float lon, float radius) throws Exception {
		String nextToken = null;
		while (true) {
			String searchPostsByCoordinatesResponse = helper.sendRequest(this.apiURL,
					Queries.convertToSearchPostsByCoordinatesAPI(lat, lon, radius, nextToken));
			JSONObject response = new JSONObject(searchPostsByCoordinatesResponse);
			if (response.has("data")) {
				if (response.getJSONObject("data").has("searchPostsByCoordinates")) {
					if (response.getJSONObject("data").getJSONObject("searchPostsByCoordinates").has("nextToken")
							&& !response.getJSONObject("data").getJSONObject("searchPostsByCoordinates")
									.isNull("nextToken")) {
						nextToken = response.getJSONObject("data").getJSONObject("searchPostsByCoordinates")
								.getString("nextToken");
						if (nextToken == null || nextToken.equals("null") || nextToken == "null")
							break;
					} else
						break;
				} else
					break;

			} else
				break;
		}
	}

	public void testGetComments() throws Exception {
		String postId = getPostIdFromUser();
		String nextToken = null;
		while (true) {

			String getCommentsResponse = helper.sendRequest(this.apiURL,
					Queries.convertToGetCommentsAPI(postId, nextToken));
			JSONObject response = new JSONObject(getCommentsResponse);
			if (response.has("data")) {
				if (response.getJSONObject("data").has("getComments")) {
					if (response.getJSONObject("data").getJSONObject("getComments").has("nextToken")
							&& !response.getJSONObject("data").getJSONObject("getComments").isNull("nextToken")) {
						nextToken = response.getJSONObject("data").getJSONObject("getComments").getString("nextToken");
						if (nextToken == null || nextToken.equals("null") || nextToken == "null")
							break;
					} else
						break;
				} else
					break;

			} else
				break;
		}

	}

	protected void testMakeFavorite() throws Exception{
		// TODO Auto-generated method stub
		String postId = getPostIdFromUser();
		
	}

	protected void testPostComment(String string) {
		// TODO Auto-generated method stub
		
	}

	protected void testRemoveFavorite() {
		// TODO Auto-generated method stub
		
	}

	protected void testCloseAccount() throws Exception {
		// TODO Auto-generated method stub
		String searchPostsByCoordinatesResponse = helper.sendRequest(this.apiURL,
					Queries.convertToCloseAccountAPI());
		helper.signOut(CachingHandler.get("DEVICE_ID"));
		
	}
}
