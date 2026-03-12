package com.dp.amazonaws.appsync.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class TestingMenu {

	public static void createProdMenu() {
		// TODO Auto-generated method stub
		System.out.println("==================PROD MENU================");
		System.out.println("1. Get My Posts");
		System.out.println("2. Get My Favorites");
		System.out.println("3. Get A Post");
		System.out.println("4. Search By Location");
		System.out.println("5. Search By Coordinates");
		System.out.println("6. Suggest Searchable Location");
		System.out.println("7. Suggest Searchable Item");
		System.out.println("8. Get Comments");
		System.out.println("============================================");
	}

	public static void createNonProdMenu(String env) {
		// TODO Auto-generated method stub
		System.out.println("==================" + env.toUpperCase() + " MENU================");
		System.out.println("1. Get My Posts");
		System.out.println("2. Get My Favorites");
		System.out.println("3. Get A Post");
		System.out.println("4. Search By Location");
		System.out.println("5. Search By Coordinates");
		System.out.println("6. Suggest Searchable Location");
		System.out.println("7. Suggest Searchable Item");		
		System.out.println("8. Get Comments");
		System.out.println("9. Upload Post");
		System.out.println("10. Post Comment");
		System.out.println("11. Make Favorite");
		System.out.println("12. Remove Favorite");
		System.out.println("13. Close Account");
		System.out.println("============================================");
	}

	public static int getInputForProd() throws Exception {
		// TODO Auto-generated method stub
		int choice = getInput();
		if (choice < 1 || choice > 6)
			throw new Exception("Invalid choice");
		return choice;
	}

	public static int getInputForNonProd() throws Exception {
		// TODO Auto-generated method stub
		int choice = getInput();
		if (choice < 1 || choice > 13)
			throw new Exception("Invalid choice");
		return choice;
	}

	private static int getInput() throws IOException {
		System.out.println();
		System.out.print("Enter choice: ");
		
		
		BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
		String ch = br.readLine();
		return Integer.parseInt(ch);
	}

}