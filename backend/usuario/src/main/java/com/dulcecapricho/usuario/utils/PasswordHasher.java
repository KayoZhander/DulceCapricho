package com.dulcecapricho.usuario.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

public class PasswordHasher {

	private static final int SALT_SIZE = 16;

	public record HashedPassword(byte[] hashBytes, byte[] saltBytes) {
		public boolean verifyPassword(String password) {
			return PasswordHasher.verifyPassword(password, hashBytes, saltBytes);
		}

		public String hashBytesString() {
			StringBuilder sb = new StringBuilder();
			for (byte b : hashBytes)
				sb.append(String.format("%02x", b));
			return sb.toString();
		}

		public String saltBytesString() {
			StringBuilder sb = new StringBuilder();
			for (byte b : saltBytes)
				sb.append(String.format("%02x", b));
			return sb.toString();
		}
	}

	public static byte[] generateSalt() {
		SecureRandom random = new SecureRandom();
		byte[] salt = new byte[SALT_SIZE];
		random.nextBytes(salt);
		return salt;
	}

	public static byte[] hashPassword(String input, byte[] saltBytes) {
		MessageDigest digest;
		try {
			digest = MessageDigest.getInstance("SHA-256");
		} catch (NoSuchAlgorithmException ex) {
			throw new RuntimeException("Password hash failed: " + ex.getMessage());
		}
		digest.reset();
		digest.update(saltBytes);
		return digest.digest(input.getBytes());
	}

	public static HashedPassword buildPassword(byte[] hashBytes, byte[] saltBytes) {
		return new HashedPassword(hashBytes, saltBytes);
	}

	public static HashedPassword hashAndBuildPassword(String input) {
		byte[] saltBytes = generateSalt();
		return buildPassword(hashPassword(input, saltBytes), saltBytes);
	}

	public static boolean verifyPassword(String inputPassword, byte[] storedSalt, byte[] storedHash) {
		byte[] calculatedHash = hashPassword(inputPassword, storedSalt);
		return MessageDigest.isEqual(storedHash, calculatedHash);
	}

}
