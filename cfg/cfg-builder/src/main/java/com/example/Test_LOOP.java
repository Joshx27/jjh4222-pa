package com.example;

public class Test_LOOP {
    public static void main(String[] args) {
        int y = 0;
        for (int i = 0; i < 40; i++) {
            if (i == 5) {
                i = 7; // Exits the loop
            } else if (i == 3) {
                i = 4; // Skips the rest of the loop iteration
            }
            System.out.println(i);
        }
    }
}
