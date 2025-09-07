import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Random;
import java.util.Scanner;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;

public class task2 {
	static String uName;
	static String uPass;
	static Scanner userInput = new Scanner(System.in);
	static Random srand;
	static Integer passMinLen;
	static Integer passMaxLen;
	static Integer numUsers = 0;
	static boolean repeat1 = true;
	static boolean repeat2 = true;
	static boolean repeat3 = true;
	static boolean validRead1 = true;
	static boolean validRead2 = true;
	static boolean validRead3 = true;
	
	public static void main(String[] args) throws InvalidKeyException, NoSuchAlgorithmException {
		srand = new Random();
		
		System.out.println("Task 2 Settings");
		System.out.println("====================");
		System.out.println("What is the minimum password length?");
		System.out.print("Minimum Password Length: ");
		try {
			passMinLen = Integer.parseInt(userInput.nextLine());
		}
		catch (NumberFormatException e) {
			e.printStackTrace();
		}
		
		System.out.println("What is the maximum password length?");
		System.out.print("Maximum Password Length: ");
		try {
			passMaxLen = Integer.parseInt(userInput.nextLine());
		}
		catch (NumberFormatException e) {
			e.printStackTrace();
		}
		
		System.out.println("How many accounts to create?");
		System.out.print("Number of Accounts: ");
		try {
			numUsers = Integer.parseInt(userInput.nextLine());
		}
		catch (NumberFormatException e) {
			e.printStackTrace();
		}			
		
		for (int i = 0; i < numUsers; i++) {
			uName = nameGen(i);
			Integer tempPass = srand.nextInt(passMaxLen + 1 - passMinLen) + passMinLen;
			uPass = Integer.toString(tempPass);
			createAccount(uName, uPass);
			System.out.println("Account # " + i + " created.");
		}
		
		userInput.close();
	}	// end of main
	
	static String nameGen(int i) {
		String tempName = ""; 
		if (i < 0) {
			tempName = "";
		}
		else {
			tempName = nameGen((i / 26) - 1) + (char)(65 + i % 26);
		}
		return tempName;
	}	// end of nameGen
	
	private static void createAccount(String uName, String uPass) throws NoSuchAlgorithmException {	// Create an account with user provided username and password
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
		}
		catch (FileNotFoundException e) {
			System.out.println("ERROR: " + e.getMessage());
			System.exit(1);
		}
		catch (IOException e) {
			System.out.println("ERROR: " + e.getMessage());
			System.exit(1);
		}		
	}	// end of createAccount
	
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
