package com.pdfconverter;

public class HelperMethods {
    public static int naturalCompare(String a, String b) {
        int i = 0;
        int j = 0;

        while (i < a.length() && j < b.length()) {
            char c1 = a.charAt(i);
            char c2 = b.charAt(j);

            if (Character.isDigit(c1) && Character.isDigit(c2)) {
                int startI = i;
                int startJ = j;

                while (i < a.length() && Character.isDigit(a.charAt(i)))
                    i++;

                while (j < b.length() && Character.isDigit(b.charAt(j)))
                    j++;

                String n1 = a.substring(startI, i);
                String n2 = b.substring(startJ, j);

                int cmp = new java.math.BigInteger(n1)
                        .compareTo(new java.math.BigInteger(n2));

                if (cmp != 0)
                    return cmp;

            } else {
                int cmp = Character.compare(
                        Character.toLowerCase(c1),
                        Character.toLowerCase(c2)
                );

                if (cmp != 0)
                    return cmp;

                i++;
                j++;
            }
        }
        return Integer.compare(
                a.length() - i,
                b.length() - j
        );
    }
}
