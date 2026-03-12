package org.mrkf.dp.amazonaws.testing.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class TestingMenu {
	
	DPTestCases testCases = null;
	
	public TestingMenu() {
	}

	public void createProdMenu() {
		// TODO Auto-generated method stub
		System.out.println("==================PROD MENU================");
//		System.out.println("1. Get My Posts");
//		System.out.println("2. Get My Favorites");
//		System.out.println("3. Get A Post");
//		System.out.println("4. Search By Location");
//		System.out.println("5. Search By Coordinates");
//		System.out.println("6. Suggest Searchable Location");
//		System.out.println("7. Suggest Searchable Item");
//		System.out.println("8. Get Comments");
		testCases = new DPTestCases();
		testCases.createProdMenu();
		printMenu();
		System.out.println("============================================");
	}
	
	private void printMenu() {
		int index = 0;
		for (; index < testCases.getTestCases().size(); index++) {
			System.out.println((index+1) + ". " + testCases.getMenuItemName(index));
		}
		System.out.println((index + 1) + ". Exit");
	}

	public void createNonProdMenu(String env) {
		// TODO Auto-generated method stub
		System.out.println("==================" + env.toUpperCase() + " MENU================");
//		System.out.println("1. Get My Posts");
//		System.out.println("2. Get My Favorites");
//		System.out.println("3. Get A Post");
//		System.out.println("4. Search By Location");
//		System.out.println("5. Search By Coordinates");
//		System.out.println("6. Suggest Searchable Location");
//		System.out.println("7. Suggest Searchable Item");		
//		System.out.println("8. Get Comments");
//		System.out.println("9. Upload Post");
//		System.out.println("10. Post Comment");
//		System.out.println("11. Make Favorite");
//		System.out.println("12. Remove Favorite");
//		System.out.println("13. Share Post");
//		System.out.println("14. Close Account");
//		System.out.println("15. Exit");
		testCases = new DPTestCases();
		testCases.createNonProdMenu();
		printMenu();
		System.out.println("============================================");
	}

	public int promptUser() throws Exception {
		// TODO Auto-generated method stub
		int choice = getInput();
		while (choice < 1 || choice > (testCases.getTestCases().size() + 1)) {
			System.err.println("Invalid Choice!!!");
			choice = getInput();
		}
		return choice;
	}

	
//	public int getInputForProd() throws Exception {
//		// TODO Auto-generated method stub
//		int choice = getInput();
//		if (choice < 1 || choice > testCases.getTestCases().size())
//			throw new Exception("Invalid choice");
//		return choice;
//	}
//
//	public int getInputForNonProd() throws Exception {
//		// TODO Auto-generated method stub
//		int choice = getInput();
//		if (choice < 1 || choice > 15)
//			throw new Exception("Invalid choice");
//		return choice;
//	}

	private int getInput() throws IOException {
		System.out.println();
		System.out.print("Enter choice between 1 and " + (testCases.getTestCases().size() + 1) + ": ");
		BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
		String ch = br.readLine();
		return Integer.parseInt(ch);
	}

}