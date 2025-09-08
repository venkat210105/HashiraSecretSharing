import java.io.FileReader;
import java.io.IOException;
import java.math.BigInteger;
import java.util.*;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

/**
 * Hashira Placements Assignment - Shamir's Secret Sharing
 * Finds the constant term 'c' of polynomial using Lagrange interpolation
 * Algorithm: Read JSON roots -> Decode bases -> Apply Lagrange -> Extract secret
 */
public class SecretSharing {

    /**
     * Data structure to hold coordinate points (x, y)
     */
    static class Point {
        long x, y;

        Point(long x, long y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public String toString() {
            return "(" + x + ", " + y + ")";
        }
    }

    /**
     * Decode value from given base to decimal
     * Handles bases 2-36, supports large numbers
     */
    public static long decodeValue(String value, int base) {
        try {
            return Long.parseLong(value, base);
        } catch (NumberFormatException e) {
            // Handle very large numbers using BigInteger, then convert to long
            try {
                return new BigInteger(value, base).longValue();
            } catch (Exception ex) {
                System.err.println("Warning: Number too large, using Long.MAX_VALUE");
                return Long.MAX_VALUE;
            }
        }
    }

    /**
     * Lagrange interpolation to find f(0) = constant term 'c'
     * Formula: f(0) = Σ(yi * Π((0-xj)/(xi-xj))) for j≠i
     */
    public static double lagrangeInterpolation(List<Point> points, int k) {
        double result = 0.0;

        // Use only first k points for polynomial of degree k-1
        for (int i = 0; i < k; i++) {
            double term = points.get(i).y;

            // Calculate Lagrange basis polynomial L_i(0)
            for (int j = 0; j < k; j++) {
                if (i != j) {
                    term *= (0.0 - points.get(j).x) / 
                           (double)(points.get(i).x - points.get(j).x);
                }
            }
            result += term;
        }
        return result;
    }

    /**
     * Process single test case file and find the secret
     */
    public static long processTestCase(String filename) {
        try {
            JSONParser parser = new JSONParser();
            JSONObject json = (JSONObject) parser.parse(new FileReader(filename));

            // Extract keys: n (total roots) and k (minimum needed)
            JSONObject keys = (JSONObject) json.get("keys");
            int k = ((Long) keys.get("k")).intValue();
            int n = ((Long) keys.get("n")).intValue();

            System.out.println("\nProcessing " + filename + ":");
            System.out.println("n = " + n + " (total roots), k = " + k + " (minimum needed)");

            // Collect and decode all points
            List<Point> points = new ArrayList<>();

            for (Object key : json.keySet()) {
                if (!key.equals("keys")) {
                    long x = Long.parseLong((String) key);
                    JSONObject root = (JSONObject) json.get(key);

                    int base = Integer.parseInt((String) root.get("base"));
                    String value = (String) root.get("value");

                    long y = decodeValue(value, base);
                    points.add(new Point(x, y));

                    System.out.println("Root " + x + ": base=" + base + 
                                     ", value=" + value + " -> y=" + y);
                }
            }

            // Sort points by x coordinate for consistency
            points.sort((a, b) -> Long.compare(a.x, b.x));

            System.out.println("\nUsing first " + k + " points for interpolation:");
            for (int i = 0; i < k && i < points.size(); i++) {
                System.out.println("Point " + (i+1) + ": " + points.get(i));
            }

            // Find constant term using Lagrange interpolation
            double c = lagrangeInterpolation(points, k);
            long secret = Math.round(c);

            System.out.println("\nCalculated secret (constant term c): " + secret);
            return secret;

        } catch (IOException | ParseException e) {
            System.err.println("Error processing " + filename + ": " + e.getMessage());
            return -1;
        }
    }

    /**
     * Main method - Entry point for Hashira Assignment
     */
    public static void main(String[] args) {
        System.out.println("=== HASHIRA PLACEMENTS ASSIGNMENT ===");
        System.out.println("Shamir's Secret Sharing - Polynomial Interpolation");
        System.out.println("Finding constant term 'c' using Lagrange method");
        System.out.println("==========================================");

        // Process both required test cases
        long secret1 = processTestCase("testcase1.json");
        long secret2 = processTestCase("testcase2.json");

        System.out.println("\n=== FINAL RESULTS ===");
        System.out.println("Secret for Test Case 1: " + secret1);
        System.out.println("Secret for Test Case 2: " + secret2);
        System.out.println("=====================");
    }
}