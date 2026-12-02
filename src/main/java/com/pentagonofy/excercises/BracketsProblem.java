package com.pentagonofy.excercises;

import java.util.*;

/**
 Given n pairs of parentheses, write a function to generate all combinations of well-formed parentheses.

 Example 1:

 Input: n = 3  Output: ["((()))","(()())","(())()","()(())","()()()"]

 Example 2:

 Input: n = 1  Output: ["()"]
 */
public class BracketsProblem {
    static void main() {
        int n = 5;
        int probes = 10000;

        long start;
        long end;

        start = System.currentTimeMillis();
        BracketsGeneratorHomeCooked homeCoockedBracketGegenerator = new BracketsGeneratorHomeCooked(n, probes);
        homeCoockedBracketGegenerator.solve();
        end = System.currentTimeMillis();
        System.out.println("BracketsProblem using Monte Carlo approach with " + probes + " probes: " + (end - start) + "ms");

        start = System.currentTimeMillis();
        BracketsGeneratorHomeCookedWithEarlyStop bracketsGeneratorHomeCookedWithEarlyStop = new BracketsGeneratorHomeCookedWithEarlyStop(n);
        bracketsGeneratorHomeCookedWithEarlyStop.solve();
        end = System.currentTimeMillis();
        System.out.println("BracketsProblem using precalculated stop condition with Monte Carlo hit/miss approach: " + (end - start) + "ms");

        start = System.currentTimeMillis();
        BracketsGeneratorAISuggestedRecursive bracketsGeneratorAIRecursive = new BracketsGeneratorAISuggestedRecursive(n);
        List<String> combinations = bracketsGeneratorAIRecursive.generateCombinations();
        System.out.println(combinations + "\n and length: " + combinations.size());
        end = System.currentTimeMillis();
        System.out.println("BracketsProblem using AI suggested recursive solution (llama3.1:latest) running locally: " + (end - start) + "ms");

        start = System.currentTimeMillis();
        BracketsGeneratorAISuggestedRecursiveBacktrack solution = new BracketsGeneratorAISuggestedRecursiveBacktrack();
        System.out.println(solution.generateParenthesis(n) + "\n and length: " + combinations.size());
        end = System.currentTimeMillis();
        System.out.println("BracketsProblem using AI suggested stack backtrack solution (GPT-6, Reasoning model): " + (end - start) + "ms");
    }

    /**
     * This class represents solution I have came up with without using any helping resources.
     * Only small refactor being done, to wrap solution into separate class to separate it from other solutions.
     */
    public static class BracketsGeneratorHomeCooked {
        private static final char OPEN_BRACKET = '(';
        private static final char CLOSE_BRACKET = ')';
        private static final char[] BRACKETS = new char []{OPEN_BRACKET, CLOSE_BRACKET};
        int maxBrackets;
        int poolOfOpenBrackets = maxBrackets;
        int poolOfClosedBrackets = 0;
        int probes;

        public BracketsGeneratorHomeCooked(int n, int probes) {
            this.maxBrackets = n;
            this.probes = probes;
        }

        private void solve() {
            Set<String> results = new HashSet<>();
            StringBuilder sb;
            for (int k = 0; k < this.probes; k++) {
                sb = new StringBuilder();
                this.reset();
                for (int i = 0; i < this.maxBrackets * 2; i++) {
                    sb.append(this.next());
                }
                results.add(sb.toString());
            }
            System.out.println(results + "\n and length: " + results.size());
        }

        /**
         * Returns the next character in a sequence of well-formed parentheses.
         *
         * @return The next character, which may be an open or closed bracket.
         */
        private char next() {
            int nextBracketIndex = (int)Math.floor(Math.random()*10)%2;
            char result;


            if(poolOfOpenBrackets == maxBrackets) {
                result = OPEN_BRACKET;
                poolOfClosedBrackets++;
                poolOfOpenBrackets--;
            } else if (poolOfOpenBrackets > 0 && poolOfClosedBrackets < maxBrackets) {
                result = BRACKETS[nextBracketIndex];
                if (result == OPEN_BRACKET) {
                    poolOfOpenBrackets--;
                    poolOfClosedBrackets++;
                }  else if (poolOfClosedBrackets <= 0){
                    result = OPEN_BRACKET;
                    poolOfOpenBrackets--;
                    poolOfClosedBrackets++;
                } else  {
                    poolOfClosedBrackets--;
                }
            } else if (poolOfOpenBrackets == 0 && poolOfClosedBrackets > 0){
                result = CLOSE_BRACKET;
            } else {
                result = OPEN_BRACKET;
            }

            return result;
        }

        private void reset () {
            poolOfOpenBrackets = maxBrackets;
            poolOfClosedBrackets = 0;
        }
    }

    /**
     * This class represents improved approach, since it obviously was a combinatorics problem, I looked up for
     * formula to calculate expected size of the results array when increasing total number of combinations. Implementation
     * of logic is of own cooking here still.
     */
    public static class BracketsGeneratorHomeCookedWithEarlyStop {
        private static final char OPEN_BRACKET = '(';
        private static final char CLOSE_BRACKET = ')';
        private static final char[] BRACKETS = new char []{OPEN_BRACKET, CLOSE_BRACKET};

        int maxBrackets;
        int poolOfOpenBrackets = maxBrackets;
        int poolOfClosedBrackets = 0;
        long expectedTotal;

        BracketsGeneratorHomeCookedWithEarlyStop(int n) {
            this.maxBrackets = n;
            this.expectedTotal = this.getExpectedTotalResults();
        }

        private void solve() {
            Set<String> results = new HashSet<>();
            StringBuilder sb;
            int iterationsCount = 0;
            while(results.size() < expectedTotal) {
                sb = new StringBuilder();
                this.reset();
                for (int i = 0; i < this.maxBrackets * 2; i++) {
                    sb.append(this.next());
                }
                results.add(sb.toString());
                iterationsCount++;
            }
            System.out.println(results + "\n and length: " + results.size());
            System.out.println("Iterations: " + iterationsCount);
        }

        /**
         * Returns the next character in a sequence of well-formed parentheses.
         *
         * @return The next character, which may be an open or closed bracket.
         */
        private char next() {
            int nextBracketIndex = (int)Math.floor(Math.random()*10)%2;
            char result;


            if(poolOfOpenBrackets == maxBrackets) {
                result = OPEN_BRACKET;
                poolOfClosedBrackets++;
                poolOfOpenBrackets--;
            } else if (poolOfOpenBrackets > 0 && poolOfClosedBrackets < maxBrackets) {
                result = BRACKETS[nextBracketIndex];
                if (result == OPEN_BRACKET) {
                    poolOfOpenBrackets--;
                    poolOfClosedBrackets++;
                }  else if (poolOfClosedBrackets <= 0){
                    result = OPEN_BRACKET;
                    poolOfOpenBrackets--;
                    poolOfClosedBrackets++;
                } else  {
                    poolOfClosedBrackets--;
                }
            } else if (poolOfOpenBrackets == 0 && poolOfClosedBrackets > 0){
                result = CLOSE_BRACKET;
            } else {
                result = OPEN_BRACKET;
            }

            return result;
        }

        private void reset () {
            poolOfOpenBrackets = maxBrackets;
            poolOfClosedBrackets = 0;
        }

        /**
         * Calculates the expected total number of well-formed parentheses sequences
         * given a maximum number of brackets. (ref: #catalan_number)
         *
         * @return The expected total number of well-formed parentheses sequences.
         */
        private long getExpectedTotalResults() {
            long result = 1;

            for (int i = 1; i <= this.maxBrackets; i++) {
                result = result * 2 * (2L * i - 1) / (i + 1);
            }

            return result;
        }
    }

    /**
     * This is a solution suggested by llama3.1:latest running locally
     */
    public static class BracketsGeneratorAISuggestedRecursive {
        private static final char OPEN_BRACKET = '(';
        private static final char CLOSE_BRACKET = ')';
        private final int maxBrackets;
        private final Set<String> results;

        public BracketsGeneratorAISuggestedRecursive(int n) {
            this.maxBrackets = n;
            this.results = new HashSet<>();
        }

        public List<String> generateCombinations() {
            generateCombinations("", 0, 0);
            return new ArrayList<>(results);
        }

        private void generateCombinations(String currentString, int openCount, int closeCount) {
            if (openCount == maxBrackets && closeCount == maxBrackets) {
                results.add(currentString);
                return;
            }
            if (openCount < maxBrackets) {
                generateCombinations(currentString + OPEN_BRACKET, openCount + 1, closeCount);
            }
            if (closeCount < openCount) {
                generateCombinations(currentString + CLOSE_BRACKET, openCount, closeCount + 1);
            }
        }
    }

    /**
     * This is chat gpt-6 reasoning model solution proposal
     */
    public static class BracketsGeneratorAISuggestedRecursiveBacktrack {

        public List<String> generateParenthesis(int n) {
            List<String> result = new ArrayList<>();

            backtrack(result, new StringBuilder(), 0, 0, n);

            return result;
        }

        private void backtrack(
                List<String> result,
                StringBuilder current,
                int open,
                int close,
                int n) {

            // Base case: all brackets have been used
            if (current.length() == 2 * n) {
                result.add(current.toString());
                return;
            }

            // Add opening bracket if we still have some available
            if (open < n) {
                current.append('(');

                backtrack(result, current, open + 1, close, n);

                // Backtrack
                current.deleteCharAt(current.length() - 1);
            }

            // Add closing bracket if it won't make the string invalid
            if (close < open) {
                current.append(')');

                backtrack(result, current, open, close + 1, n);

                // Backtrack
                current.deleteCharAt(current.length() - 1);
            }
        }
    }
}
