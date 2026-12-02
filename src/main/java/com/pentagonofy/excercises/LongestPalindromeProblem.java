package com.pentagonofy.excercises;

import java.util.*;

public class LongestPalindromeProblem {

    ///
    /// Given a string s, return the longest palindromic substring in s.
    ///
    /// Example 1:
    ///
    /// Input: s = "babad"
    /// Output: "bab"Explanation: "aba" is also a valid answer.
    ///
    /// Example 2:
    ///
    /// Input: s = "cbbd"
    /// Output: "bb"
    static void main() {

        String input = "qwertyuiopasddfghjklzxcvbnm";

        long start;
        long end;

        start = System.currentTimeMillis();
        LongestPalindromeBySearchFromMiddle problem1 = new LongestPalindromeBySearchFromMiddle(input, start);
        System.out.println("Answer: " + problem1.solve());
        end = System.currentTimeMillis();
        System.out.println("Palindrome problem by custom own approach: " + (end - start) + "ms");


        start = System.currentTimeMillis();
        LongestPalindromeAIAssistedExpandAroundCenter problem2 = new LongestPalindromeAIAssistedExpandAroundCenter();
        System.out.println("Answer: "  + problem2.longestPalindrome(input));
        end = System.currentTimeMillis();
        System.out.println("Palindrome problem AI assisted expand around center: " + (end - start) + "ms");

        start = System.currentTimeMillis();
        LongestPalindromeBySearchFromMiddleOptimized problem3 = new LongestPalindromeBySearchFromMiddleOptimized(input);
        System.out.println("Answer: "  + problem3.solve());
        end = System.currentTimeMillis();
        System.out.println("Palindrome problem by custom own approach optimized after performance review: " + (end - start) + "ms");

    }

    /**
     * Idea is to start looking for palindromes from the middle. When search fails, shift to left (or right) and continue.
     * To start the search we need first to confirm that there is at least 2 same letters in the string.
     */
    public static class LongestPalindromeBySearchFromMiddle {
        final String input;
        int inputLength;
        long benchmarkStartTime;

        public LongestPalindromeBySearchFromMiddle(String input) {
            this.input = input.toLowerCase();
            this.inputLength = input.length();
            this.benchmarkStartTime = System.currentTimeMillis();
        }

        public LongestPalindromeBySearchFromMiddle(String input, long benchmarkTime) {
            this.input = input.toLowerCase();
            this.inputLength = input.length();
            this.benchmarkStartTime = benchmarkTime;
        }

        /**
         * Returns a map of character to list of indices where the character appears in the input string.
         *
         * @return A map of character to list of indices, where each index is a position in the input string
         */
        public Map<Character, List<Integer>> getIndexesForSameLetters () {
            Map<Character, List<Integer>> result = new HashMap<>();
            Set<Integer> indexesToIgnore = new HashSet<>();
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append(this.input);
            for(int i =  0; i < inputLength; i++) {
                if(indexesToIgnore.contains(i)) {
                    continue;
                }
                List<Integer> indexes = new ArrayList<>();
                char c = stringBuilder.charAt(i);
                int index = -1;
                do{
                    index = stringBuilder.indexOf(String.valueOf(c), index + 1);
                    if (index != -1) {
                        indexes.add(index);
                        indexesToIgnore.add(index);
                    }
                } while (index != -1);

                result.put(c, indexes);
            }
            return result;
        }

        public String solve() {

            System.out.println("Performance: getIndexesForSameLetters, start: " + (System.currentTimeMillis() - this.benchmarkStartTime));
            Map<Character, List<Integer>> indexes = getIndexesForSameLetters();
            // check if at least one character happens more than once.
            boolean isPromising = false;
            for (Map.Entry<Character, List<Integer>> characterListEntry : indexes.entrySet()) {
                if(characterListEntry.getValue().size() > 1) {
                    isPromising = true;
                    break;
                }
            }
            if (!isPromising) {
                return "No palindrome has been found in the given string";
            }
            System.out.println("Performance: getIndexesForSameLetters, end: " + (System.currentTimeMillis() - this.benchmarkStartTime));
            System.out.println(indexes + "\n and length: " + indexes.size()); // this line takes around 3-5 ms to print the content of the map

            System.out.println("Performance: looking for interesting indexes, start: " + (System.currentTimeMillis() - this.benchmarkStartTime));
            List<Integer> indexesToStart = new ArrayList<>();
            Set<String> results = new HashSet<>();

            indexes
                    .entrySet()
                    .stream()
                    .sorted(Comparator.comparingInt(o -> o.getValue().size()))
                    .forEachOrdered(entry -> {
                        indexesToStart.addAll(entry.getValue());
                        System.out.println(entry.getKey() + ": " + entry.getValue());
                    });
            // remove index of first letter, makes no sense to start from it
            indexesToStart.remove(Integer.valueOf(0));
            // remove index of last letter, makes no sense to start looking from it
            indexesToStart.remove(Integer.valueOf(inputLength-1));
            System.out.println(inputLength + " | "+ indexesToStart);
            System.out.println("Performance: looking for interesting indexes, end: " + (System.currentTimeMillis() - this.benchmarkStartTime));

            System.out.println("Performance: expand for odd/even, start: " + (System.currentTimeMillis() - this.benchmarkStartTime));
            indexesToStart.forEach(index -> {
                int step = 1;
                // select candidates from odd combination with center at index
                while(true) {
                    int left = index - step;
                    int right = index + step;
                    if(left < 0 || right+1 > inputLength) {
                        break;
                    }
                    if(this.input.charAt(left) == this.input.charAt(right)) {
                        String candidate = this.input.substring(left, right+1);
                        if (candidate.length() > 1){
                            results.add(candidate);
                        }
                        step++;
                    } else {
                        break;
                    }
                }
                // select candidates from even combination
                step = 1;
                int left = index - step;
                int right = index;
                // select direction to go
                if(this.input.charAt(index) == this.input.charAt(index+step)) {
                    // pointer to right
                    right = index + step;
                    left = index;
                }
                while(true) {
                    if(left < 0 || right+1 > inputLength) {
                        break;
                    }
                    if(this.input.charAt(left) == this.input.charAt(right)) {
                        String candidate = this.input.substring(left, right+1);
                        if (candidate.length() > 1){
                            results.add(candidate);
                        }
                        left = left - step;
                        right = right + step;
                    } else {
                        break;
                    }
                }
            });
            System.out.println("Performance: expand for odd/even, end: " + (System.currentTimeMillis() - this.benchmarkStartTime));
            System.out.println("Candidates: " + results);

            System.out.println("Performance: finding the longest, start: " + (System.currentTimeMillis() - this.benchmarkStartTime));
            Optional<String> result = results.stream().max(Comparator.comparingInt(String::length));
            System.out.println("Performance: finding the longest, end: " + (System.currentTimeMillis() - this.benchmarkStartTime));
            return result.orElse("No palindrome has been found in the given string");
        }
    }

    /**
     * A utility class to find the longest palindromic substring in a given string
     * using expansion around the center. Solution proposed by AI GPT-6 reasoning model.
     */
    public static class LongestPalindromeAIAssistedExpandAroundCenter {

        public String longestPalindrome(String s) {

            if (s == null || s.isEmpty()) {
                return "";
            }

            int start = 0;
            int end = 0;

            for (int i = 0; i < s.length(); i++) {

                // Odd length palindrome
                int len1 = this.expandAroundCenter(s, i, i);

                // Even length palindrome
                int len2 = this.expandAroundCenter(s, i, i + 1);

                int len = Math.max(len1, len2);

                if (len > end - start + 1) {
                    start = i - (len - 1) / 2;
                    end = i + len / 2;
                }
            }

            return s.substring(start, end + 1);
        }

        private int expandAroundCenter(String s, int left, int right) {

            while (left >= 0 && right < s.length()
                    && s.charAt(left) == s.charAt(right)) {

                left--;
                right++;
            }

            return right - left - 1;
        }
    }

    /**
     * A class for finding the longest palindromic substring in a given string.
     * This class uses a simplified algorithm that searches for palindromes
     * of the input string.
     */
    public static class LongestPalindromeBySearchFromMiddleOptimized {
        final String input;
        int inputLength;

        public LongestPalindromeBySearchFromMiddleOptimized(String input) {
            this.input = input.toLowerCase();
            this.inputLength = input.length();
        }

        public String solve() {
            Set<String> results = new HashSet<>();

            for (int index = 1; index < inputLength-1; index++) {
                int step = 1;
                // select candidates from odd combination with center at index
                while(true) {
                    int left = index - step;
                    int right = index + step;
                    if(left < 0 || right+1 > inputLength) {
                        break;
                    }
                    if(this.input.charAt(left) == this.input.charAt(right)) {
                        String candidate = this.input.substring(left, right+1);
                        if (candidate.length() > 1){
                            results.add(candidate);
                        }
                        step++;
                    } else {
                        break;
                    }
                }
                // select candidates from even combination
                step = 1;
                int left = index - step;
                int right = index;
                // select direction to go
                if(this.input.charAt(index) == this.input.charAt(index+step)) {
                    // pointer to right
                    right = index + step;
                    left = index;
                }
                while(true) {
                    if(left < 0 || right+1 > inputLength) {
                        break;
                    }
                    if(this.input.charAt(left) == this.input.charAt(right)) {
                        String candidate = this.input.substring(left, right+1);
                        if (candidate.length() > 1){
                            results.add(candidate);
                        }
                        left = left - step;
                        right = right + step;
                    } else {
                        break;
                    }
                }
            }
            System.out.println("Candidates: " + results);

            Optional<String> result = results.stream().max(Comparator.comparingInt(String::length));
            return result.orElse("No palindrome has been found in the given string");
        }
    }
}
