package org.example.aescipher;

import java.util.ArrayList;
import java.util.List;


public class Aes {
    int [][] state=new int[4][4];
    char[] arr=arrayOfSymbols();
    Aes(){}
    char[] arrayOfSymbols(){
        List<Character> symbols = new ArrayList<>();

        // 1. الحروف الصغيرة a-z
        for (char c = 'a'; c <= 'z'; c++) {
            symbols.add(c);
        }

        // 2. الحروف الكبيرة A-Z
        for (char c = 'A'; c <= 'Z'; c++) {
            symbols.add(c);
        }

        // 3. الأرقام 0-9
        for (char c = '0'; c <= '9'; c++) {
            symbols.add(c);
        }

        // 4. الرموز الخاصة
        char[] specials = {'!', '@', '#', '$', '%', '^', '&', '*', '(', ')',
                '_', '+', '-', '/', '=', '{', '}', '[', ']', ' ', ':', '<', '>', '?'};
        for (char c : specials) {
            symbols.add(c);
        }

        // 5. نكمل لحد 256 باستخدام Unicode Symbols (مثلاً من U+2500 block)
        int start = 0x2500; // خطوط ورموز Box Drawing
        while (symbols.size() < 256) {
            symbols.add((char) start++);
        }

        // 6. تحويل ل Array
        char[] finalArray = new char[symbols.size()];
        for (int i = 0; i < symbols.size(); i++) {
            finalArray[i] = symbols.get(i);
        }
        return finalArray;
    }
    public  String toHexString(int[] arr) {
        StringBuilder sb = new StringBuilder();

        for (int num : arr) {
            // %02x يعني: حول num لـ hex بطول ثابت 2 (zero-padded)
            sb.append(String.format("%02x", num));
        }

        return sb.toString();
    }
    public String matrixToHexString(String[][] state) {
        StringBuilder sb = new StringBuilder();

        // AES state is column-major: iterate column first, then row
        for (int col = 0; col < 4; col++) {
            for (int row = 0; row < 4; row++) {
                sb.append(state[row][col]);
            }
        }

        return sb.toString();
    }
    // Function: Convert Hex String -> int[]
    public  int[] hexToIntArray(String hex) {
        // كل 2 char = رقم واحد
        int len = hex.length() / 2;
        int[] result = new int[len];

        for (int i = 0; i < len; i++) {
            // ناخد 2 digit من الـ string
            String sub = hex.substring(2 * i, 2 * i + 2);

            // نرجعها رقم عشري (base 16)
            result[i] = Integer.parseInt(sub, 16);
        }
        return result;
    }
    public String[][] hexStringToMatrix(String hex) {
        if (hex.length() != 32) {
            throw new IllegalArgumentException("Hex string must be 32 characters (16 bytes).");
        }

        String[][] matrix = new String[4][4];
        int idx = 0;

        // AES بيخزن العمود الأول الأول، بعدين العمود الثاني... (Column-major order)
        for (int col = 0; col < 4; col++) {
            for (int row = 0; row < 4; row++) {
                String byteHex = hex.substring(idx, idx + 2).toUpperCase();
                matrix[row][col] = byteHex;
                idx += 2;
            }
        }
        return matrix;
    }
    public  String[][] transpose(String[][] state) {
        int n = state.length;
        String[][] transposed = new String[n][n];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                transposed[j][i] = state[i][j];
            }
        }
        return transposed;
    }
    public  String[][] subBytes(String[][] state) {
        int n = state.length; // should be 4
        String[][] newState = new String[n][n];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                // Parse hex string ("19", "A0", "0x9A", etc.)
                int value = Integer.parseInt(state[i][j].replace("0x", ""), 16);

                // Split into row and column for S-box lookup
                int row = (value >> 4) & 0x0F;
                int col = value & 0x0F;

                // Lookup S-box value
                int sValue = Constants.sbox[row][col];

                // Store as 2-digit uppercase hex string
                newState[i][j] = String.format("%02X", sValue);
            }
        }
        return newState;
    }
    public String[][] invSubBytes(String[][] state) {
        int n = state.length; // should be 4
        String[][] newState = new String[n][n];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                // Parse hex string ("19", "A0", etc.)
                int value = Integer.parseInt(state[i][j].replace("0x", ""), 16);

                // Extract row and column for inverse S-box lookup
                int row = (value >> 4) & 0x0F;
                int col = value & 0x0F;

                // Lookup from inverse S-box
                int sValue = Constants.inverseSbox[row][col];

                // Store as 2-digit uppercase hex string
                newState[i][j] = String.format("%02X", sValue);
            }
        }
        return newState;
    }
    public static String padTo16(String input) {
        StringBuilder sb = new StringBuilder(input);
        while (sb.length() < 16) {
            sb.append("╥╕");  // نضيف الرمزين
        }
        // لو زاد عن 16 نقصه (عشان يكون بالظبط 16)
        if (sb.length() > 16) {
            sb.setLength(16);
        }
        return sb.toString();
    }
    public  String[][] shiftRows(String[][] state) {
        int n = state.length;

        for (int i = 0; i < n; i++) {
            String[] row = new String[n];
            for (int j = 0; j < n; j++) {
                row[j] = state[i][(j + i) % n]; // rotate row i by i steps
            }
            state[i] = row;
        }
        return state;
    }
    public String[][] invShiftRows(String[][] state) {
        int n = state.length;

        for (int i = 0; i < n; i++) {
            String[] row = new String[n];
            for (int j = 0; j < n; j++) {
                // rotate row i by i steps to the LEFT (undo right shift)
                row[(j + i) % n] = state[i][j];
            }
            state[i] = row;
        }
        return state;
    }

    private static int xtime(int a) {
        return ((a << 1) ^ (((a >> 7) & 1) * 0x1b)) & 0xFF;
    }
    private static int multiply(int a, int b) {
        int result = 0;
        while (b > 0) {
            if ((b & 1) != 0) {
                result ^= a;
            }
            a = xtime(a);
            b >>= 1;
        }
        return result & 0xFF;
    }
    public  String[][] mixColumns(String[][] state) {
        int n = state.length; // 4
        String[][] newState = new String[n][n];

        for (int c = 0; c < 4; c++) {
            int[] col = new int[4];
            for (int r = 0; r < 4; r++) {
                col[r] = Integer.parseInt(state[r][c].replace("0x", ""), 16);
            }

            for (int row = 0; row < 4; row++) {
                int value = 0;
                for (int k = 0; k < 4; k++) {
                    value ^= multiply(col[k], Constants.mixColumn[row][k]);
                }
                newState[row][c] = String.format("%02X", value);
            }
        }

        return newState;
    }
    public String[][] invMixColumns(String[][] state) {
        int n = state.length; // 4
        String[][] newState = new String[n][n];

        // AES inverse mix column matrix
        int[][] invMixColumn = {
                {14, 11, 13, 9},
                {9, 14, 11, 13},
                {13, 9, 14, 11},
                {11, 13, 9, 14}
        };

        for (int c = 0; c < 4; c++) {
            int[] col = new int[4];
            for (int r = 0; r < 4; r++) {
                col[r] = Integer.parseInt(state[r][c].replace("0x", ""), 16);
            }

            for (int row = 0; row < 4; row++) {
                int value = 0;
                for (int k = 0; k < 4; k++) {
                    value ^= multiply(col[k], invMixColumn[row][k]);
                }
                newState[row][c] = String.format("%02X", value);
            }
        }

        return newState;
    }
    public static String[][] addRoundKey(String[][] state, String[][] roundKey) {
        int n = state.length; // should be 4
        String[][] newState = new String[n][n];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                // Convert hex strings to integers
                int s = Integer.parseInt(state[i][j], 16);
                int k = Integer.parseInt(roundKey[i][j], 16);

                // XOR state with round key
                int result = s ^ k;

                // Store result back as 2-digit hex
                newState[i][j] = String.format("%02X", result);
            }
        }
        return newState;
    }
    public static void printMatrix(int round,String[][] matrix) {
        System.out.println("Round is:"+round);
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                System.out.print(matrix[i][j] + " ");
            }
            System.out.println(); // new line after each row
        }
    }
    public String[][]roundZeroEnc(String[][] state, String[][][] roundKey) {
        String[][] addRoundKey =addRoundKey(state, roundKey[0]);
        return addRoundKey;
    }
    public String[][]roundZeroDec(String[][] state, String[][][] roundKey) {

        state= invShiftRows(state);
        state=invSubBytes(state);
        String[][] addRoundKey =addRoundKey(state, roundKey[0]);
        return addRoundKey;
    }
    public String[][]roundOneTO9Enc(String[][] state, String[][][] roundKey) {
        for (int i = 1; i < 10; i++) {
            state=subBytes(state);
            state=shiftRows(state);
            state=mixColumns(state);
            state=addRoundKey(state, roundKey[i]);
        }
        return state;
    }
    public String[][]roundOneTO9Dec(String[][] state, String[][][] roundKey) {
        for (int i = 1; i < 10; i++) {
            state=invShiftRows(state);
            state=invSubBytes(state);
            state=addRoundKey(state, roundKey[10-i]);
            state=invMixColumns(state);
        }
        return state;
    }
    public String[][]roundTenDec(String[][] state, String[][][] roundKey) {
        String[][] addRoundKey =addRoundKey(state, roundKey[10]);
        return addRoundKey;
    }
    public String[][]roundTenEnc(String[][] state, String[][][] roundKey) {
        state=subBytes(state);
        state=shiftRows(state);
       String[][] addRoundKey =addRoundKey(state, roundKey[10]);
        return addRoundKey;
    }
    public static int[] getIndices(String text, char[] symbols) {
        int[] indices = new int[text.length()];

        for (int i = 0; i < text.length(); i++) {
            char currentChar = text.charAt(i);

            // ابحث عن مكان الحرف في الـ symbols
            int index = -1;
            for (int j = 0; j < symbols.length; j++) {
                if (symbols[j] == currentChar) {
                    index = j;
                    break;
                }
            }

            if (index == -1) {
                throw new IllegalArgumentException(
                        "Character '" + currentChar + "' not found in symbols array!");
            }

            indices[i] = index;
        }

        return indices;
    }
    public static String getString(int[] indices, char[] symbols) {
        StringBuilder sb = new StringBuilder();

        for (int idx : indices) {
            if (idx < 0 || idx >= symbols.length) {
                throw new IllegalArgumentException("Invalid index: " + idx);
            }
            sb.append(symbols[idx]);
        }

        return sb.toString();
    }
    public String encrypt(String plainText, String key) {
        int[] nums=getIndices(plainText,this.arr);
        String pt=toHexString(nums);
        int[] numsKey=getIndices(key,this.arr);
        String ptKey=toHexString(numsKey);
        KeyAesGeneration KeyAesGeneration = new KeyAesGeneration();
        String[][]matrixKeyTtoHex=hexStringToMatrix(ptKey);
        printMatrix(12,matrixKeyTtoHex);
        String[][][] expanded = KeyAesGeneration.expandKeyToRoundKeys(matrixKeyTtoHex);
        String[][]matrixPtTtoHex=hexStringToMatrix(pt);
        printMatrix(0,matrixPtTtoHex);
        String[][] state=roundZeroEnc(matrixPtTtoHex,expanded);
        printMatrix(1,state);
        state=roundOneTO9Enc(state,expanded);
        printMatrix(9,state);
        state=roundTenEnc(state,expanded);
        printMatrix(10,state);
        String finalito=matrixToHexString(state);
        int[] nums2=hexToIntArray(finalito);
        finalito=getString(nums2,arr);
        return finalito;
    }
    public String decrypt(String cipherText, String key) {
        int[] nums=getIndices(cipherText,this.arr);
        String ct=toHexString(nums);
        int[] numsKey=getIndices(key,this.arr);
        String ctKey=toHexString(numsKey);
        KeyAesGeneration KeyAesGeneration = new KeyAesGeneration();
        String[][]matrixKeyTtoHex=hexStringToMatrix(ctKey);
        printMatrix(12,matrixKeyTtoHex);
        String[][][] expanded = KeyAesGeneration.expandKeyToRoundKeys(matrixKeyTtoHex);
        String[][]matrixPtTtoHex=hexStringToMatrix(ct);
        printMatrix(10,matrixPtTtoHex);

        String[][] state=roundTenDec(matrixPtTtoHex,expanded);
        printMatrix(9,state);
        state=roundOneTO9Dec(state,expanded);
        printMatrix(1,state);
        state=roundZeroDec(state,expanded);
        printMatrix(0,state);
        String finalito=matrixToHexString(state);
        int[] nums2=hexToIntArray(finalito);
        finalito=getString(nums2,arr);
        return finalito;
    }
    public  String processEncrypt(String plainText, String key) {
            StringBuilder result = new StringBuilder();

            String fixedKey = padTo16(key);

            for (int i = 0; i < plainText.length(); i += 16) {
                String chunk;
                if (i + 16 <= plainText.length()) {
                    chunk = plainText.substring(i, i + 16);
                } else {
                    chunk = plainText.substring(i);
                    chunk = padTo16(chunk);
                }


                String encryptedChunk = encrypt(chunk, fixedKey);
                result.append(encryptedChunk);
            }

            return result.toString();
        }
    public  String processDecrypt(String cipherText, String key) {
        StringBuilder result = new StringBuilder();
        String fixedKey = padTo16(key);
        for (int i = 0; i < cipherText.length(); i += 16) {
            String chunk;
            if (i + 16 <= cipherText.length()) {
                chunk = cipherText.substring(i, i + 16);
            } else {
                chunk = cipherText.substring(i);
                chunk = padTo16(chunk);
            }
            String encryptedChunk = decrypt(chunk, fixedKey);
            result.append(encryptedChunk);
        }

        return removePaddingSymbols(result.toString());
    }
    public  String removePaddingSymbols(String input) {
        if (input == null) return null;
        // نمسح كل الرموز ╥ و ╕
        return input.replace("╥", "").replace("╕", "");
    }
}