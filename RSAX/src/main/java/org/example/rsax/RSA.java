package org.example.rsax;

import java.math.BigInteger;
import java.security.SecureRandom;
import java.util.ArrayList;

public class RSA {

    // Function to compute base^expo mod m using BigInteger
    static BigInteger power(BigInteger base, BigInteger expo, BigInteger m) {
        return base.modPow(expo, m);
    }

    // Function to find modular inverse of e modulo phi(n)
    static BigInteger modInverse(BigInteger e, BigInteger phi) {
        return e.modInverse(phi);
    }

    // RSA Key Generation
    public static void generateKeys(BigInteger[] keys) {
        SecureRandom random = new SecureRandom();

        // Generate two random large primes (e.g., 512 bits)
        BigInteger p = BigInteger.probablePrime(512, random);
        BigInteger q = BigInteger.probablePrime(512, random);

        BigInteger n = p.multiply(q);
        BigInteger phi = p.subtract(BigInteger.ONE).multiply(q.subtract(BigInteger.ONE));

        BigInteger e;
        do {
            e = new BigInteger(phi.bitLength(), random);
        } while (e.compareTo(BigInteger.ONE) <= 0 ||
                e.compareTo(phi) >= 0 ||
                !e.gcd(phi).equals(BigInteger.ONE));

        BigInteger d = modInverse(e, phi);

        keys[0] = e;  // Public exponent
        keys[1] = d;  // Private exponent
        keys[2] = n;  // Modulus
    }
    // Encrypt a single number
    static BigInteger encrypt(BigInteger m, BigInteger e, BigInteger n) {
        return power(m, e, n);
    }

    // Decrypt a single number
    static BigInteger decrypt(BigInteger c, BigInteger d, BigInteger n) {
        return power(c, d, n);
    }

    // Convert text (A-Z/a-z) to BigInteger list
    public static ArrayList<BigInteger> convertStringToBigIntegerList(String input) {
        ArrayList<BigInteger> numberList = new ArrayList<>();

        for (char ch : input.toCharArray()) {
            if (Character.isLetter(ch)) {
                int num = Character.toUpperCase(ch) - 'A' + 1;
                numberList.add(BigInteger.valueOf(num));
            }
        }

        return numberList;
    }

    // Convert BigInteger list back to text
    public static String convertBigIntegerListToString(ArrayList<BigInteger> numberList) {
        StringBuilder result = new StringBuilder();

        for (BigInteger num : numberList) {
            int value = num.intValue();
            if (value >= 1 && value <= 26) {
                char ch = (char) ('A' + value - 1);
                result.append(ch);
            } else {
                result.append('?');
            }
        }

        return result.toString();
    }

    // Encrypt text to string format
    public static String encryptText(String input, BigInteger e, BigInteger n) {
        ArrayList<BigInteger> numberList = convertStringToBigIntegerList(input);
        StringBuilder encryptedText = new StringBuilder();

        for (int i = 0; i < numberList.size(); i++) {
            BigInteger encrypted = encrypt(numberList.get(i), e, n);
            String digitStr = encrypted.toString();  // e.g. "123456"
            String encodedStr = encodeDigitsToLetters(digitStr);  // e.g. "BCDEFG"
            encryptedText.append(encodedStr);
            if (i < numberList.size() - 1) encryptedText.append(",");  // separate words
        }

        return encryptedText.toString();
    }


    // Decrypt text from string format
    public static String decryptText(String encrypted, BigInteger d, BigInteger n) {
        String[] parts = encrypted.split(",");
        ArrayList<BigInteger> decryptedList = new ArrayList<>();

        for (String part : parts) {
            String digitStr = decodeLettersToDigits(part);  // e.g. "BCDE" → "1234"
            BigInteger encryptedNum = new BigInteger(digitStr);
            BigInteger decrypted = decrypt(encryptedNum, d, n);
            decryptedList.add(decrypted);
        }

        return convertBigIntegerListToString(decryptedList);
    }

    // Replace digits with letters: 0 → A, ..., 9 → J
    public static String encodeDigitsToLetters(String numberStr) {
        StringBuilder encoded = new StringBuilder();
        for (char ch : numberStr.toCharArray()) {
            encoded.append((char) ('A' + (ch - '0')));
        }
        return encoded.toString();
    }

    // Replace letters back to digits: A → 0, ..., J → 9
    public static String decodeLettersToDigits(String encodedStr) {
        StringBuilder decoded = new StringBuilder();
        for (char ch : encodedStr.toCharArray()) {
            decoded.append((char) ('0' + (ch - 'A')));
        }
        return decoded.toString();
    }


    // Main method
    public static void main(String[] args) {
        BigInteger[] keys = new BigInteger[3]; // e, d, n

        // Key Generation
        generateKeys(keys);

        System.out.println("Public Key (e, n): (" + keys[0] + ", " + keys[2] + ")");
        System.out.println("Private Key (d, n): (" + keys[1] + ", " + keys[2] + ")");

        // Test with text
        String inputText = "ahmed";
        String encryptedText = encryptText(inputText, keys[0], keys[2]);
        String decryptedText = decryptText(encryptedText, keys[1], keys[2]);

        System.out.println("Original Text: " + inputText);
        System.out.println("Encrypted Text: " + encryptedText);
        System.out.println("Decrypted Text: " + decryptedText);
    }
}

