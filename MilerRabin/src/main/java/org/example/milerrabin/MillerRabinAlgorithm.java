package org.example.milerrabin;

import java.math.BigInteger;
import java.util.Random;

public class MillerRabinAlgorithm {

    /**
     * Checks if a number is probably prime using the Miller-Rabin test
     * @param n the number to test
     * @param k the number of iterations (accuracy)
     * @return true if probably prime, false if composite
     */
    public static boolean isPrime(BigInteger n, int k) {
        // Handle base cases
        if (n.equals(BigInteger.ZERO) || n.equals(BigInteger.ONE))
            return false;
        if (n.equals(BigInteger.TWO))
            return true;
        if (n.mod(BigInteger.TWO).equals(BigInteger.ZERO))
            return false;

        // Write n-1 as d*2^s
        BigInteger d = n.subtract(BigInteger.ONE);
        int s = 0;
        while (d.mod(BigInteger.TWO).equals(BigInteger.ZERO)) {
            d = d.divide(BigInteger.TWO);
            s++;
        }

        // Test for k iterations
        for (int i = 0; i < k; i++) {
            if (!millerTest(n, d, s))
                return false;
        }
        return true;
    }

    /**
     * Helper method for Miller-Rabin test
     */
    private static boolean millerTest(BigInteger n, BigInteger d, int s) {
        Random rand = new Random();
        BigInteger a;

        // Generate a random number between 2 and n-2
        do {
            a = new BigInteger(n.bitLength(), rand);
        } while (a.compareTo(BigInteger.TWO) < 0 || a.compareTo(n.subtract(BigInteger.TWO)) > 0);

        // Compute x = a^d mod n
        BigInteger x = a.modPow(d, n);

        if (x.equals(BigInteger.ONE) || x.equals(n.subtract(BigInteger.ONE)))
            return true;

        for (int j = 0; j < s - 1; j++) {
            x = x.modPow(BigInteger.TWO, n);
            if (x.equals(BigInteger.ONE))
                return false;
            if (x.equals(n.subtract(BigInteger.ONE)))
                return true;
        }

        return false;
    }

    /**
     * Generates a probably prime number of specified bit length
     * @param bitLength length of the prime in bits
     * @param k number of iterations for Miller-Rabin test
     * @return a probably prime number
     */
    public static BigInteger generatePrime(int bitLength, int k) {
        Random rand = new Random();
        BigInteger prime;

        do {
            prime = new BigInteger(bitLength, rand);
            // Make sure it's odd
            if (prime.mod(BigInteger.TWO).equals(BigInteger.ZERO))
                prime = prime.add(BigInteger.ONE);
        } while (!isPrime(prime, k));

        return prime;
    }
}
