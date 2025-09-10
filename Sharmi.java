import java.io.*;
import java.math.BigInteger;
import java.nio.file.*;
import java.util.*;
import org.json.JSONObject;

public class Sharmi {
    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.out.println("Usage: java -cp .;json-20210307.jar Sharmi <input.json>");
            return;
        }

        // Read JSON from file given in args[0]
        String fileName = args[0];
        String content = new String(Files.readAllBytes(Paths.get(fileName)));
        JSONObject json = new JSONObject(content);

        int n = json.getJSONObject("keys").getInt("n");
        int k = json.getJSONObject("keys").getInt("k");

        // Store first k points (x,y)
        List<Integer> xs = new ArrayList<>();
        List<BigInteger> ys = new ArrayList<>();

        for (int i = 1; i <= k; i++) {
            JSONObject point = json.getJSONObject(String.valueOf(i));
            int base = point.getInt("base");
            String valueStr = point.getString("value");
            BigInteger y = new BigInteger(valueStr, base);
            xs.add(i);
            ys.add(y);
        }

        // Perform Lagrange interpolation at x=0
        BigInteger secret = lagrangeInterpolation(xs, ys, BigInteger.ZERO);

        // Print only the constant c
        System.out.println(secret);
    }

    // Lagrange interpolation at given x
    private static BigInteger lagrangeInterpolation(List<Integer> xs, List<BigInteger> ys, BigInteger x) {
        BigInteger result = BigInteger.ZERO;
        int k = xs.size();

        for (int i = 0; i < k; i++) {
            BigInteger term = ys.get(i);
            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;

            for (int j = 0; j < k; j++) {
                if (i != j) {
                    numerator = numerator.multiply(x.subtract(BigInteger.valueOf(xs.get(j))));
                    denominator = denominator.multiply(BigInteger.valueOf(xs.get(i) - xs.get(j)));
                }
            }
            term = term.multiply(numerator).divide(denominator);
            result = result.add(term);
        }
        return result;
    }
}
