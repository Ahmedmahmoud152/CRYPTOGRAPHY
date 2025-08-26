package org.example.aescipher;

import java.util.*;

public class CustomBase256 {
//
//    public static void main(String[] args) {
//        String[] base256 = buildCustomBase256().toArray(new String[0]);
//        System.out.println(Arrays.toString(base256));
//        System.out.println(base256.length);
//    }


    public  ArrayList<String> buildCustomBase256() {
        ArrayList<String> chars = new ArrayList<>(256);
        // 1. A-Z
        for (char c = 'A'; c <= 'Z'; c++) {
            chars.add(String.valueOf(c));
        }

        // 2. a-z
        for (char c = 'a'; c <= 'z'; c++) {
            chars.add(String.valueOf(c));
        }

        String[] base256 = {"!", "@", "$", "%", "^",
                "&", "*", "(", ")", "?",
                "<", ">", "+", "-"
                , "δ", "ε", "θ", "λ",
                "μ", "π", "σ", " "};
        for (int i = 0; i < 14; i++) {
            for (int j = 0; j < 14; j++) {

                chars.add(base256[i] + base256[j]);
            }
        }
        for (int i = 14; i <= 21; i++) {
            chars.add(base256[i]);
        }


        return chars;
    }
}

