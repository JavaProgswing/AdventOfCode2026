import java.math.BigInteger;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Solution11 extends Solution {
    private static final Pattern INSTRUCTION = Pattern.compile(
            "acc\\s*=\\s*(?:acc\\s*\\+\\s*([+-]?\\d+)|([+-]?\\d+)\\s*-\\s*acc)"
                    + "(?:\\s+if\\s+acc\\s*([<>])\\s*([+-]?\\d+))?"
    );

    public Solution11() {
        super(11);
    }

    public static void main(String[] args) {
        Solution11 solution = new Solution11();
        solution.testPartTwo();
    }

    @Override
    String solvePartOne(String inputData) {
        BigInteger acc = BigInteger.valueOf(2026);

        for (String line : inputData.split("\\R")) {
            String instruction = line.trim();
            if (instruction.isEmpty()) {
                continue;
            }

            Matcher matcher = INSTRUCTION.matcher(instruction);
            if (!matcher.matches()) {
                throw new IllegalArgumentException("Invalid instruction: " + line);
            }

            String operator = matcher.group(3);
            if (operator != null) {
                BigInteger threshold = new BigInteger(matcher.group(4));
                int comparison = acc.compareTo(threshold);

                if (("<".equals(operator) && comparison >= 0)
                        || (">".equals(operator) && comparison <= 0)) {
                    continue;
                }
            }

            String addend = matcher.group(1);
            if (addend != null) {
                acc = acc.add(new BigInteger(addend));
            } else {
                acc = new BigInteger(matcher.group(2)).subtract(acc);
            }
        }

        return acc.toString();
    }

    @Override
    String solvePartTwo(String inputData) {
        BigInteger target = BigInteger.valueOf(2026);
        List<IdRange> candidates = new ArrayList<>();
        candidates.add(new IdRange(target, target));

        String[] lines = inputData.split("\\R");
        for (int index = lines.length - 1; index >= 0; index--) {
            String line = lines[index].trim();
            if (line.isEmpty()) {
                continue;
            }

            Matcher matcher = INSTRUCTION.matcher(line);
            if (!matcher.matches()) {
                throw new IllegalArgumentException("Invalid instruction: " + line);
            }

            String addend = matcher.group(1);
            boolean addition = addend != null;
            BigInteger operand = new BigInteger(
                    addition ? addend : matcher.group(2));

            String operator = matcher.group(3);
            BigInteger threshold = operator == null
                    ? null : new BigInteger(matcher.group(4));

            List<IdRange> previous = new ArrayList<>();

            for (IdRange output : candidates) {
                BigInteger first = addition
                        ? output.first.subtract(operand)
                        : operand.subtract(output.last);
                BigInteger last = addition
                        ? output.last.subtract(operand)
                        : operand.subtract(output.first);

                if (operator == null) {
                    previous.add(new IdRange(first, last));
                } else if ("<".equals(operator)) {
                    // Run for inputs below the threshold. Skip at or above it.
                    addRange(previous, first, last.min(threshold.subtract(BigInteger.ONE)));
                    addRange(previous, output.first.max(threshold), output.last);
                } else {
                    // Run for inputs above the threshold. Skip at or below it.
                    addRange(previous, first.max(threshold.add(BigInteger.ONE)), last);
                    addRange(previous, output.first, output.last.min(threshold));
                }
            }

            if (previous.isEmpty()) {
                return "0";
            }
            candidates = mergeRanges(previous);
        }

        BigInteger count = BigInteger.ZERO;
        for (IdRange range : candidates) {
            count = count.add(range.last.subtract(range.first).add(BigInteger.ONE));
        }
        return count.toString();
    }

    private static void addRange(
            List<IdRange> ranges, BigInteger first, BigInteger last) {
        if (first.compareTo(last) <= 0) {
            ranges.add(new IdRange(first, last));
        }
    }

    private static List<IdRange> mergeRanges(List<IdRange> ranges) {
        ranges.sort(Comparator.comparing(range -> range.first));

        List<IdRange> merged = new ArrayList<>();
        BigInteger first = ranges.get(0).first;
        BigInteger last = ranges.get(0).last;

        for (int index = 1; index < ranges.size(); index++) {
            IdRange next = ranges.get(index);
            if (next.first.compareTo(last.add(BigInteger.ONE)) <= 0) {
                last = last.max(next.last);
            } else {
                merged.add(new IdRange(first, last));
                first = next.first;
                last = next.last;
            }
        }

        merged.add(new IdRange(first, last));
        return merged;
    }

    private static final class IdRange {
        final BigInteger first;
        final BigInteger last;

        IdRange(BigInteger first, BigInteger last) {
            this.first = first;
            this.last = last;
        }
    }
}