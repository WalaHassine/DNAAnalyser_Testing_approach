/**
 * DNA sequence analyzer for bioinformatics tasks.
 * Provides validation, complement, GC content analysis, palindrome detection, 
 * and RNA transcription functionality for DNA sequences.
 * All methods expect valid DNA sequences containing only A, T, C, G (case-insensitive).
 */
package dna;

import java.util.Map;

public class DNAAnalyzer {
    

    private static final Map<Character, Character> COMPLEMENT_MAP = Map.of(
        'A', 'T',
        'T', 'A',
        'C', 'G',
        'G', 'C'
    );


    public boolean validate(String seq) {
        if (seq == null) {
            throw new IllegalArgumentException("Sequence cannot be null");
        }
        if (seq.isEmpty()) {
            return false;
        }
        for (char c : seq.toUpperCase().toCharArray()) {
            if (c != 'A' && c != 'T' && c != 'C' && c != 'G') {
                return false;
            }
        }
        return true;
    }


    
    public String complement(String seq) {
        if (!validate(seq)) {
            throw new IllegalArgumentException("Invalid DNA sequence");
        }
        StringBuilder sb = new StringBuilder();
        // Reverse iterate to get reverse complement
        for (int i = seq.length() - 1; i >= 0; i--) {
            char upper = Character.toUpperCase(seq.charAt(i));
            sb.append(COMPLEMENT_MAP.get(upper));
        }
        return sb.toString();
    }


    public double gcContent(String seq) {
        if (!validate(seq) || seq.isEmpty()) {
            throw new IllegalArgumentException("Invalid or empty DNA sequence");
        }
        int gcCount = 0;
        for (char c : seq.toUpperCase().toCharArray()) {
            if (c == 'G' || c == 'C') {
                gcCount++;
            }
        }
        return (gcCount * 100.0) / seq.length();
    }

  
    public boolean isPalindrome(String seq) {
        if (seq == null || seq.length() % 2 != 0) {
            return false;
        }
        if (!validate(seq)) {
            return false;
        }
        // Palindrome if seq equals its own reverse complement
        return seq.equalsIgnoreCase(complement(seq));
    }

   
     
    public String transcribe(String seq) {
        if (!validate(seq)) {
            throw new IllegalArgumentException("Invalid DNA sequence");
        }
        return seq.toUpperCase().replace('T', 'U');
    }
}
