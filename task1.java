import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Scanner;
import java.io.BufferedWriter;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.FileReader;
import java.io.IOException;

public class task1 {
	static String uName;
	static String uPass;
	static Scanner userInput = new Scanner(System.in);
	static Integer passMinLen = 3;
	static Integer passMaxLen = 10;
	static boolean repeat1 = true;
	static boolean repeat2 = true;
	static boolean repeat3 = true;
	static boolean validRead1 = true;
	static boolean validRead2 = true;
	static boolean validRead3 = true;
	
	public static void main(String[] args) throws InvalidKeyException, NoSuchAlgorithmException {
		Boolean repeat = true;
		int menuInput = 0;
		
		while (repeat) {
			System.out.println("Task 1 Menu");
			System.out.println("====================");
			System.out.println("[1] Create Account");
			System.out.println("[2] Log In");
			System.out.println("[3] Quit program");
			System.out.println("====================");
			System.out.print("Option: ");
	
			try {
				menuInput = Integer.parseInt(userInput.nextLine());
			}
			catch (NumberFormatException e) {
				//e.printStackTrace();
				System.out.println("That's not a number!");
			}
					
			switch(menuInput) {
			case 1:	// Creating an account
				createAccount();
				repeat = false;
				break;
			case 2:	// Authenticating an account
				authenticateAccount();
				repeat = false;
				break;
			case 3:	// Exiting program
				exitProgram();
			default:	// If invalid menu option, display error message and prompt for menu selection again.
				System.out.println("Invalid menu option. Please select a valid option.\n");
			}
		}
		userInput.close();
	}	// end of main
	
	private static void createAccount() throws NoSuchAlgorithmException {	// Create an account with user provided username and password
		System.out.println("Creating an account. Please enter the following information:");
		System.out.print("Username: ");
		uName = uNameValidate();
		System.out.print("Password: ");
		uPass = uPassValidate();
		boolean valid1 = false;
		boolean valid2 = false;
		boolean valid3 = false;
		
		// Store plaintext username password pair.
		try {
			File f1 = new File("plainText.csv");
			BufferedWriter writer = new BufferedWriter(new FileWriter(f1.getName(), true));
			// Construct string to write.
			StringBuilder stringBuild = new StringBuilder();
			stringBuild.append(uName);
			stringBuild.append(',');
			stringBuild.append(uPass);
			stringBuild.append('\n');
			
			// Write string to file.
			writer.write(stringBuild.toString());
			writer.close();
			
			valid1 = true;
		}
		catch (FileNotFoundException e) {
			System.out.println("ERROR: " + e.getMessage());
			System.exit(1);
		}
		catch (IOException e) {
			System.out.println("ERROR: " + e.getMessage());
			System.exit(1);
		}
		
		// Store username and hashed password.
		try {
			File f2 = new File("hashedPass.csv");
			BufferedWriter writer = new BufferedWriter(new FileWriter(f2.getName(), true));
			
			// Generate hashed password.
			String hashedPass = hashPass(uPass);
			
			// Construct string to write.
			StringBuilder stringBuild = new StringBuilder();
			stringBuild.append(uName);
			stringBuild.append(',');
			stringBuild.append(hashedPass);
			stringBuild.append('\n');
			
			// Write string to file.
			writer.write(stringBuild.toString());
			writer.close();
			
			valid2 = true;
		}
		catch (FileNotFoundException e) {
			System.out.println("ERROR: " + e.getMessage());
			System.exit(1);
		}
		catch (IOException e) {
			System.out.println("ERROR: " + e.getMessage());
			System.exit(1);
		}
		
		// Store username, salt, and hashed result of password and salt.
		try {
			File f3 = new File("saltHashPass.csv");
			BufferedWriter writer = new BufferedWriter(new FileWriter(f3.getName(), true));
			// Generate salt value.
			byte[] salt = getSalt();
						
			//Generate hashed password.
			String hashedPass = saltHashPass(uPass, salt);
			
			// Convert salt to hexidecimal for storing.
			StringBuilder saltHex = new StringBuilder();
			for (byte s : salt) {
				saltHex.append(String.format("%02x", s));
			}
			
			StringBuilder stringBuild = new StringBuilder();
			stringBuild.append(uName);
			stringBuild.append(',');
			stringBuild.append(saltHex);
			stringBuild.append(',');
			stringBuild.append(hashedPass);
			stringBuild.append('\n');
			
			writer.write(stringBuild.toString());
			writer.close();
			
			valid3 = true;
		}
		catch (FileNotFoundException e) {
			System.out.println("ERROR: " + e.getMessage());
			System.exit(1);
		}
		catch (IOException e) {
			System.out.println("ERROR: " + e.getMessage());
			System.exit(1);
		}
		
		if (valid1 == true && valid2 == true && valid3 == true)
			System.out.println("Account created.");		
	}	// end of createAccount
	
	private static void readPlainText(BufferedReader br, String line, String delimit) throws IOException {
		while ((line = br.readLine()) != null) {
			String[] plainCred = line.split(delimit);
			if (plainCred[0].equals(uName)) {
				if (plainCred[1].equals(uPass)) {
					System.out.println("Plaintext username and password verified.");
					repeat1 = false;
					break;
				}
				else {
					System.out.println("ERROR: No match to plaintext password!");
					validRead1 = false;
				}
			}
			else if (!plainCred[0].equals(uName)) {
				
			}
			else {
				System.out.println("ERROR: Username not found in plaintext database!");
				validRead1 = false;
			}
		}
	}	// end of readPlainText
	
	private static void readHashedPass(BufferedReader br, String line, String delimit) throws IOException {
		while ((line = br.readLine()) != null) {
			String[] hashCred = line.split(delimit);
			
			String hashedPass = hashPass(uPass);	// Recreate hash of password.
			
			if (hashCred[0].equals(uName)) {	// Compare entered username to stored username.
				if (hashCred[1].equals(hashedPass)) {	// Compare hash of entered password to stored password hash.
					System.out.println("Username and hashed password verified.");
					repeat2 = false;
					break;
				}
				else {
					System.out.println("ERROR: No match to hashed password!");
					validRead2 = false;
				}
			}
			else if (!hashCred[0].equals(uName)) {
				
			}
			else {
				System.out.println("ERROR: Username not found in hashed database!");
				validRead2 = false;
			}
		}
	}	// end of readHashedPass
	
	private static void readSaltHash(BufferedReader br, String line, String delimit) throws IOException {
		while ((line = br.readLine()) != null) {
			String[] saltCred = line.split(delimit);
							
			if (saltCred[0].equals(uName)) {	// If uName matches database...
				String saltHex = saltCred[1];	// Find salt value
				int len = saltHex.length();		// Determine salt length					
				byte[] salt = new byte[len / 2];	// Create new byte[] salt variable
				for (int i = 0; i < len; i += 2) {	// Write hexidecimal values for salt to byte[] salt values
					salt[i / 2] = (byte) ((Character.digit(saltHex.charAt(i), 16) << 4) + Character.digit(saltHex.charAt(i + 1), 16));
				}
				
				// Recreate hashed password based on entered password and stored hash of password and salt.
				String hashedPass = saltHashPass(uPass, salt);
									
				if (saltCred[2].equals(hashedPass)) {	// Compare recreated hash with stored hash.
					System.out.println("Username, salt, and hashed password verified.");
					repeat3 = false;
					break;
				}
				else {
					System.out.println("ERROR: No match to hashed password with salt!");
					validRead3 = false;
				}
			}
			else if (!saltCred[0].equals(uName)) {
				
			}
			else {
				System.out.println("ERROR: Username not found in the hashed database with salt!");
				validRead3 = false;
			}
		}
	}	// end of readSaltHash
	
	private static void authenticateAccount() throws InvalidKeyException {
		System.out.println("Please enter your credentials.");
		System.out.print("Username: ");
		uName = uNameValidate();
		System.out.print("Password: ");
		uPass = uPassValidate();
		
		String line = "";
		String delimit = ",";
		
		// Verify if username and password matches plainText.csv database.
		try {
			BufferedReader br = new BufferedReader(new FileReader("plainText.csv"));
			
			line = br.readLine();
			while (repeat1) {
				if (line != null) {
					readPlainText(br, line, delimit);
					line = br.readLine();
				}
				else if (line == null) {
					System.out.println("ERROR: Username not found in plaintext database!");
					validRead1 = false;
					break;
				}
			}
		}
		catch (IOException e) {
			e.printStackTrace();
		}
		
		// Verify if username and hashed password matches hashedPass.csv database.
		try {
			BufferedReader br = new BufferedReader(new FileReader("hashedPass.csv"));
			
			line = br.readLine();
			while (repeat2) {
				if (line != null) {
					readHashedPass(br, line, delimit);
					line = br.readLine();
				}
				else if (line == null) {
					System.out.println("ERROR: Username not found in hashed database!");
					validRead2 = false;
					break;
				}
			}
		}
		catch (IOException e) {
			e.printStackTrace();
		}
		
		// Verify if username, salt, and hashed (password + salt) matches saltHashPass.csv database.
		try {
			BufferedReader br = new BufferedReader(new FileReader("saltHashPass.csv"));
			
			line = br.readLine();
			while (repeat3) {
				if (line != null) {
					readSaltHash(br, line, delimit);
					line = br.readLine();
				}
				else if (line == null) {
					System.out.println("ERROR: Username not found in the hashed database with salt!");
					validRead3 = false;
					break;
				}
			}
		}
		catch (IOException e) {
			e.printStackTrace();
		}
		
		if (validRead1 == true && validRead2 == true && validRead3 == true) {
			System.out.println("Account verified.");
		}
		else {
			System.out.println("Account NOT verified.");
		}
		
	}	// end of authenticateAccount
	
	private static void exitProgram() {	// Exit program
		System.out.println("Exiting program...");
		System.exit(0);
	}	// end of exitProgram
	
	private static String uNameValidate() {	// Validate if user input was a valid number.
		while (!userInput.hasNext("[A-Za-z]{1,10}")) {
			System.out.println("Usernames must be a max of 10 characters and contain alphabetic characters only.");
			System.out.print("Username: ");
			userInput.nextLine();
		}
		
		return userInput.nextLine();
	}	// end of uNameValidate
	
	private static String uPassValidate() {	// Validate if user input was a valid number.		
		while (!userInput.hasNext("[0-9]{" + passMinLen + "," + passMaxLen + "}")) {
			System.out.println("Passwords must be between " + passMinLen + " and " + passMaxLen + " characters and contain numeric characters only.");
			System.out.print("Password: ");
			userInput.nextLine();
		}
		
		return userInput.nextLine();
	}	// end of uPassValidate
	
	private static String hashPass(String pass) {	// Generate hashed password with no salt value.
        String hashedPass = null;
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            md.update(pass.getBytes());
            byte[] bytes = md.digest();
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < bytes.length; i++) {
                sb.append(Integer.toString((bytes[i] & 0xff) + 0x100, 16).substring(1));
            }
            hashedPass = sb.toString();
        } 
        catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        return hashedPass;
    }	// end of hashPass
	
    private static String saltHashPass(String pass, byte[] salt) {	// Generate hashed password with salt value.
        String hashedPass = null;
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            md.update(salt);
            byte[] bytes = md.digest(pass.getBytes());
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < bytes.length; i++) {
                sb.append(Integer.toString((bytes[i] & 0xff) + 0x100, 16).substring(1));
            }
            hashedPass = sb.toString();
        } 
        catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        return hashedPass;
    }	// end of saltHashPass
	
	private static byte[] getSalt() throws NoSuchAlgorithmException {	// Generate salt value.
	    SecureRandom sr = SecureRandom.getInstance("SHA1PRNG");
	    byte[] salt = new byte[1];
	    sr.nextBytes(salt);
	    return salt;
	}	// end of getSalt
}
