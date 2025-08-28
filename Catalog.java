import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Catalog {
    
    static class Point {
        BigInteger x, y;
        
        Point(BigInteger x, BigInteger y) {
            this.x = x;
            this.y = y;
        }
        
        @Override
        public String toString() {
            return "(" + x + ", " + y + ")";
        }
    }
    
    // Convert from any base to decimal
    public static BigInteger convertFromBase(String value, int base) {
        BigInteger result = BigInteger.ZERO;
        BigInteger baseMultiplier = BigInteger.ONE;
        
        for (int i = value.length() - 1; i >= 0; i--) {
            char digit = value.charAt(i);
            int digitValue;
            
            if (Character.isDigit(digit)) {
                digitValue = digit - '0';
            } else {
                digitValue = Character.toLowerCase(digit) - 'a' + 10;
            }
            
            result = result.add(BigInteger.valueOf(digitValue).multiply(baseMultiplier));
            baseMultiplier = baseMultiplier.multiply(BigInteger.valueOf(base));
        }
        
        return result;
    }
    
    // Lagrange interpolation to find secret
    public static BigInteger lagrangeInterpolation(List<Point> points, int k) {
        List<Point> selectedPoints = points.subList(0, Math.min(k, points.size()));
        BigInteger secret = BigInteger.ZERO;
        
        for (int i = 0; i < selectedPoints.size(); i++) {
            Point pi = selectedPoints.get(i);
            BigInteger xi = pi.x;
            BigInteger yi = pi.y;
            
            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;
            
            for (int j = 0; j < selectedPoints.size(); j++) {
                if (i != j) {
                    Point pj = selectedPoints.get(j);
                    BigInteger xj = pj.x;
                    
                    numerator = numerator.multiply(xj.negate());
                    denominator = denominator.multiply(xi.subtract(xj));
                }
            }
            
            BigInteger term = yi.multiply(numerator).divide(denominator);
            secret = secret.add(term);
        }
        
        return secret;
    }
    
    // Simple JSON parser for our specific format
    public static void parseAndSolve(String filename) {
        try {
            String content = Files.readString(Paths.get(filename));
            
            // Extract n and k
            Pattern nPattern = Pattern.compile("\"n\":\\s*(\\d+)");
            Pattern kPattern = Pattern.compile("\"k\":\\s*(\\d+)");
            
            Matcher nMatcher = nPattern.matcher(content);
            Matcher kMatcher = kPattern.matcher(content);
            
            int n = 0, k = 0;
            if (nMatcher.find()) n = Integer.parseInt(nMatcher.group(1));
            if (kMatcher.find()) k = Integer.parseInt(kMatcher.group(1));
            
            List<Point> points = new ArrayList<>();
            
            // Extract points using regex
            Pattern pointPattern = Pattern.compile("\"(\\d+)\":\\s*\\{[^}]*\"base\":\\s*\"(\\d+)\"[^}]*\"value\":\\s*\"([^\"]+)\"");
            Matcher pointMatcher = pointPattern.matcher(content);
            
            while (pointMatcher.find()) {
                int x = Integer.parseInt(pointMatcher.group(1));
                int base = Integer.parseInt(pointMatcher.group(2));
                String value = pointMatcher.group(3);
                
                BigInteger xBig = BigInteger.valueOf(x);
                BigInteger y = convertFromBase(value, base);
                
                points.add(new Point(xBig, y));
            }
            
            BigInteger secret = lagrangeInterpolation(points, k);
            System.out.println(secret);
            
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
        }
    }
    
    public static void main(String[] args) {
        parseAndSolve("testcase1.json");
        parseAndSolve("testcase2.json");
    }
}