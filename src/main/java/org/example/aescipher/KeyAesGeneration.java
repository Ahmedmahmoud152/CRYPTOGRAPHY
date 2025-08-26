package org.example.aescipher;

public class KeyAesGeneration {
    public  int[] stringToIntArray(String hex) {
        if (hex.length() % 2 != 0) {
            throw new IllegalArgumentException("Hex string must have even length");
        }

        int[] result = new int[hex.length() / 2];

        for (int i = 0; i < hex.length(); i += 2) {
            String byteStr = hex.substring(i, i + 2);
            result[i / 2] = Integer.parseInt(byteStr, 16);
        }

        return result;
    }public String[][][] expandKeyToRoundKeys(String[][] keyState) {
        int Nk = 4;
        int Nr = 10;
        int Nb = 4;


        int[] key = new int[16];
        int idx = 0;
        for (int col = 0; col < 4; col++) {
            for (int row = 0; row < 4; row++) {
                key[idx++] = Integer.parseInt(keyState[row][col], 16);
            }
        }


        int[][] w = new int[Nb * (Nr + 1)][Nk];


        for (int i = 0; i < Nk; i++) {
            w[i][0] = key[Nk*i];
            w[i][1] = key[Nk*i+1];
            w[i][2] = key[Nk*i+2];
            w[i][3] = key[Nk*i+3];
        }


        for (int i = Nk; i < Nb * (Nr + 1); i++) {
            int[] temp = w[i-1].clone();

            if (i % Nk == 0) {
                temp = rotWord(temp);
                temp = subWord(temp);
                temp[0] ^= Constants.Rcon[i / Nk];
            }

            for (int j = 0; j < 4; j++) {
                w[i][j] = w[i-Nk][j] ^ temp[j];
            }
        }


        String[][][] roundKeys = new String[Nr+1][4][4];

        for (int round = 0; round <= Nr; round++) {
            for (int col = 0; col < 4; col++) {
                int[] word = w[round*4 + col];
                for (int row = 0; row < 4; row++) {
                    roundKeys[round][row][col] = String.format("%02X", word[row] & 0xFF);
                }
            }
        }

        return roundKeys;
    }



    private  int[] rotWord(int[] word) {
        return new int[]{word[1], word[2], word[3], word[0]};
    }
    private  int[] subWord(int[] word) {
        int[] result = new int[4];
        for (int i = 0; i < 4; i++) {
            int val = word[i];
            int row = (val >> 4) & 0x0F;
            int col = val & 0x0F;
            result[i] = Constants.sbox[row][col];
        }
        return result;
    }

}
