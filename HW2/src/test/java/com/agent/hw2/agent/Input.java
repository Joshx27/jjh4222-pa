package com.agent.hw2.agent;

import java.util.ArrayList;
import java.util.List;

public class Input {

    public static void main(String[] args) {
        System.out.println("Application started.");

        // Test the add and findPrimes functions
        int sum = add(5, 12);
        System.out.println("Sum: " + sum);

        System.out.println("Prime numbers up to " + sum + ": " + findPrimes(sum));
    }

    // Addition function
    public static int add(int a, int b) {
        return a + b;
    }

    // Function to find all prime numbers up to a given number
    public static List<Integer> findPrimes(int max) {
        List<Integer> primes = new ArrayList<>();
        for (int i = 2; i <= max; i++) {
            if (isPrime(i)) {
                primes.add(i);
            }
        }
        return primes;
    }

    // Helper function to check if a number is prime
    private static boolean isPrime(int num) {
        if (num < 2)
            return false;
        for (int i = 2; i <= Math.sqrt(num); i++) {
            if (num % i == 0)
                return false;
        }
        return true;
    }
}
