package dna;

// ─────────────────────────────────────────────────────────────
//  JUnit 5 imports
// ─────────────────────────────────────────────────────────────
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Suite de tests JUnit 5 complète pour {@link DNAAnalyzer}.
 *
 * Types de tests illustrés :
 *  ① @Test               — test unitaire classique
 *  ② @ParameterizedTest  — test paramétré (CSV, méthode, enum, valeurs)
 *  ③ @Nested             — organisation hiérarchique par fonctionnalité
 *  ④ @RepeatedTest       — répétition pour détecter les instabilités
 *  ⑤ @TestMethodOrder    — ordre d'exécution contrôlé
 *  ⑥ assertThrows        — vérification des exceptions
 *  ⑦ assertAll           — assertions groupées (soft assertions)
 *  ⑧ @BeforeEach/@AfterEach / @BeforeAll/@AfterAll — cycle de vie
 *  ⑨ @Tag               — catégorisation des tests
 *  ⑩ @Disabled           — test désactivé temporairement
 *  ⑪ @Timeout            — test avec contrainte de temps
 *  ⑫ assumeTrue          — hypothèse (test ignoré si condition fausse)
 */

@DisplayName("🧬 DNAAnalyzer — Suite de tests complète")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)   // ⑤ ordre contrôlé
class DNAAnalyzerTest {
    // ═════════════════════════════════════════════════════════
    //  FOURNISSEURS DE DONNÉES (@MethodSource)
    // ═════════════════════════════════════════════════════════


        static Stream<String> longSequenceProvider() {
        return Stream.of(
            "A".repeat(100),
            "ATCG".repeat(50),            // 200 caractères
            "GCGCGCGC".repeat(25),        // 200 caractères
            "AATTCCGG".repeat(125),       // 1 000 caractères
            "GATTACA".repeat(143)         // 1 001 caractères
        );
    }

    /**
     * Fournit un flux de séquences longues composées uniquement de A/T/C/G.
     * Utilisé par ValidateTests#longSequences_areValid.
     */

    // ─────────────────────────────────────────────────────────
    //  CYCLE DE VIE  — @BeforeAll / @AfterAll (1 fois)
    // ─────────────────────────────────────────────────────────

    @BeforeAll
    static void initSuite() {
        System.out.println("=== Démarrage de la suite DNAAnalyzerTest ===");
    }

    @AfterAll
    static void teardownSuite() {
        System.out.println("=== Fin de la suite DNAAnalyzerTest ===");
    }

    // ─────────────────────────────────────────────────────────
    //  ⑧  CYCLE DE VIE  — @BeforeEach / @AfterEach (par test)
    // ─────────────────────────────────────────────────────────

    private DNAAnalyzer analyzer;

    @BeforeEach
    void setUp() {
        analyzer = new DNAAnalyzer();   // instance fraîche avant chaque test
    }

    @AfterEach
    void tearDown() {
        analyzer = null;                // libération explicite
    }

    // ═════════════════════════════════════════════════════════
    //  ③ @Nested — VALIDATE
    // ═════════════════════════════════════════════════════════
    @Nested
    @DisplayName("① validate() — Validation de séquences")
    @Tag("validation")                  // ⑨ tag pour filtrage Maven
    class ValidateTests {

        // ── ① @Test — Cas nominaux ────────────────────────────

        @Test
        @Order(1)
        @DisplayName("Séquence valide simple 'ATCG' → true")
        void validSequence_returnTrue() {
            assertTrue(analyzer.validate("ATCG"));
        }

        @Test
        @Order(2)
        @DisplayName("Séquence minuscule 'atcg' → true (insensible à la casse)")
        void lowercase_isValid() {
            assertTrue(analyzer.validate("atcg"));
        }

        @Test
        @Order(3)
        @DisplayName("Séquence mixte 'AtCg' → true")
        void mixedCase_isValid() {
            assertTrue(analyzer.validate("AtCg"));
        }

        @Test
        @Order(4)
        @DisplayName("Séquence vide '' → false")
        void emptySequence_returnFalse() {
            assertFalse(analyzer.validate(""));
        }

        @Test
        @Order(5)
        @DisplayName("Séquence avec caractère invalide 'ATXG' → false")
        void invalidChar_returnFalse() {
            assertFalse(analyzer.validate("ATXG"));
        }

        @Test
        @Order(6)
        @DisplayName("Séquence avec espace 'AT CG' → false")
        void spaceInSequence_returnFalse() {
            assertFalse(analyzer.validate("AT CG"));
        }

        @Test
        @Order(7)
        @DisplayName("Séquence avec chiffre 'AT1G' → false")
        void digitInSequence_returnFalse() {
            assertFalse(analyzer.validate("AT1G"));
        }

        @Test
        @Order(8)
        @DisplayName("Séquence d'un seul nucléotide 'A' → true")
        void singleChar_isValid() {
            assertTrue(analyzer.validate("A"));
        }

        // ── ⑥ assertThrows — Exception sur null ───────────────

        @Test
        @Order(9)
        @DisplayName("null → IllegalArgumentException")
        void nullInput_throwsException() {
            IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> analyzer.validate(null),
                "Un null doit lever IllegalArgumentException"
            );
            assertTrue(ex.getMessage().contains("null"),
                "Le message d'erreur doit mentionner 'null'");
        }

        // ── ② @ParameterizedTest @CsvSource ──────────────────

        @ParameterizedTest(name = "validate(\"{0}\") doit retourner {1}")
        @CsvSource({
            "AAAA,   true",
            "TTTT,   true",
            "CCCC,   true",
            "GGGG,   true",
            "AATTCCGG, true",
            "atcgatcg, true",
            "ATCGN,   false",   // N = nucléotide ambigu
            "ATCG-,   false",   // tiret invalide
            "UAUCG,   false",   // U = ARN, invalide en ADN
            "'',      false"    // vide
        })
        @DisplayName("@CsvSource — tableau de cas mixtes")
        void parametrized_csvSource(String seq, boolean expected) {
            if (seq == null || seq.isBlank()) {
                assertFalse(analyzer.validate(""));
            } else {
                assertEquals(expected, analyzer.validate(seq));
            }
        }

        // ── ② @ParameterizedTest @ValueSource ────────────────

        @ParameterizedTest(name = "\"{0}\" est une séquence valide")
        @ValueSource(strings = {"A", "T", "C", "G", "AT", "CG", "ATCG", "GATTACA"})
        @DisplayName("@ValueSource — séquences toutes valides")
        void validSequences_valueSource(String seq) {
            assertTrue(analyzer.validate(seq));
        }

        @ParameterizedTest(name = "\"{0}\" est une séquence invalide")
        @ValueSource(strings = {"X", "ATZ", "123", "ATCGU", "!", "AT CG"})
        @DisplayName("@ValueSource — séquences toutes invalides")
        void invalidSequences_valueSource(String seq) {
            assertFalse(analyzer.validate(seq));
        }

        // ── ② @ParameterizedTest @MethodSource ───────────────

        @ParameterizedTest(name = "Séquence longue générée : longueur={0}")
        @MethodSource("dna.DNAAnalyzerTest#longSequenceProvider")
        @DisplayName("@MethodSource — séquences longues générées")
        void longSequences_areValid(String seq) {
            assertTrue(analyzer.validate(seq),
                "Une séquence de A/T/C/G doit toujours être valide, longueur=" + seq.length());
        }

        // ── ② @ParameterizedTest @NullAndEmptySource ─────────

        @ParameterizedTest
        @NullAndEmptySource
        @DisplayName("@NullAndEmptySource — null et vide")
        void nullAndEmpty_falseOrException(String seq) {
            if (seq == null) {
                assertThrows(IllegalArgumentException.class, () -> analyzer.validate(seq));
            } else {
                assertFalse(analyzer.validate(seq));
            }
        }

        // ── ⑦ assertAll — plusieurs assertions groupées ───────

        @Test
        @DisplayName("assertAll — vérification groupée de 4 nucléotides simples")
        void singleNucleotides_allValid_assertAll() {
            assertAll("Chaque nucléotide de base doit être valide",
                () -> assertTrue(analyzer.validate("A"), "A doit être valide"),
                () -> assertTrue(analyzer.validate("T"), "T doit être valide"),
                () -> assertTrue(analyzer.validate("C"), "C doit être valide"),
                () -> assertTrue(analyzer.validate("G"), "G doit être valide")
            );
        }
    }

    // ═════════════════════════════════════════════════════════
    //  ③ @Nested — COMPLEMENT
    // ═════════════════════════════════════════════════════════
    @Nested
    @DisplayName("② complement() — Brin complémentaire inversé")
    @Tag("complement")
    class ComplementTests {

        // ── ① @Test — Cas nominaux ────────────────────────────

        @Test
        @DisplayName("'ATCG' → complémentaire inversé 'CGAT'")
        void complement_basicSequence() {
            assertEquals("CGAT", analyzer.complement("ATCG"));
        }

        @Test
        @DisplayName("'A' → 'T'")
        void complement_singleA() {
            assertEquals("T", analyzer.complement("A"));
        }

        @Test
        @DisplayName("'T' → 'A'")
        void complement_singleT() {
            assertEquals("A", analyzer.complement("T"));
        }

        @Test
        @DisplayName("'C' → 'G'")
        void complement_singleC() {
            assertEquals("G", analyzer.complement("C"));
        }

        @Test
        @DisplayName("'G' → 'C'")
        void complement_singleG() {
            assertEquals("C", analyzer.complement("G"));
        }

        @Test
        @DisplayName("Séquence minuscule 'atcg' → 'CGAT'")
        void complement_lowercase() {
            assertEquals("CGAT", analyzer.complement("atcg"));
        }

        @Test
        @DisplayName("Double complémentaire = séquence originale (involution)")
        void complement_doubleComplementIsIdentity() {
            String original = "AATTCCGG";
            String doubleComplement = analyzer.complement(analyzer.complement(original));
            // Note : la méthode retourne en majuscules, on compare en majuscules
            assertEquals(original.toUpperCase(), doubleComplement);
        }

        @Test
        @DisplayName("Longueur conservée après complémentaire")
        void complement_preservesLength() {
            String seq = "ATCGATCG";
            assertEquals(seq.length(), analyzer.complement(seq).length());
        }

        // ── ⑥ assertThrows — Exceptions ──────────────────────

        @Test
        @DisplayName("Séquence invalide → IllegalArgumentException")
        void complement_invalidSeq_throwsException() {
            assertThrows(IllegalArgumentException.class,
                () -> analyzer.complement("ATXG"));
        }

        @Test
        @DisplayName("null → IllegalArgumentException (propagée depuis validate)")
        void complement_null_throwsException() {
            assertThrows(IllegalArgumentException.class,
                () -> analyzer.complement(null));
        }

        @Test
        @DisplayName("Séquence vide → IllegalArgumentException")
        void complement_empty_throwsException() {
            assertThrows(IllegalArgumentException.class,
                () -> analyzer.complement(""));
        }

        // ── ② @ParameterizedTest @CsvSource ──────────────────

        @ParameterizedTest(name = "complement(\"{0}\") == \"{1}\"")
        @CsvSource({
            "AAAA, TTTT",
            "TTTT, AAAA",
            "CCCC, GGGG",
            "GGGG, CCCC",
            "ATCG, CGAT",
            "GATTACA, TGTAATC",
            "AATTCCGG, CCGGAATT"
        })
        @DisplayName("@CsvSource — paires séquence / complémentaire")
        void complement_csvCases(String input, String expected) {
            assertEquals(expected, analyzer.complement(input));
        }

        // ── ⑦ assertAll — toutes les règles de complémentarité

        @Test
        @DisplayName("assertAll — règles A↔T et C↔G vérifiées ensemble")
        void complement_complementarityRules_assertAll() {
            assertAll("Règles de complémentarité Watson-Crick",
                () -> assertEquals("T", analyzer.complement("A")),
                () -> assertEquals("A", analyzer.complement("T")),
                () -> assertEquals("G", analyzer.complement("C")),
                () -> assertEquals("C", analyzer.complement("G"))
            );
        }
    }

    // ═════════════════════════════════════════════════════════
    //  ③ @Nested — GC CONTENT
    // ═════════════════════════════════════════════════════════
    @Nested
    @DisplayName("③ gcContent() — Taux GC")
    @Tag("gc-content")
    class GCContentTests {

        // ── ① @Test — Cas nominaux ────────────────────────────

        @Test
        @DisplayName("'GGCC' → 100.0%")
        void gcContent_allGC_returns100() {
            assertEquals(100.0, analyzer.gcContent("GGCC"), 0.001);
        }

        @Test
        @DisplayName("'ATAT' → 0.0%")
        void gcContent_noGC_returns0() {
            assertEquals(0.0, analyzer.gcContent("ATAT"), 0.001);
        }

        @Test
        @DisplayName("'ATGC' → 50.0%")
        void gcContent_halfGC_returns50() {
            assertEquals(50.0, analyzer.gcContent("ATGC"), 0.001);
        }

        @Test
        @DisplayName("'G' → 100.0% (un seul nucléotide)")
        void gcContent_singleG_returns100() {
            assertEquals(100.0, analyzer.gcContent("G"), 0.001);
        }

        @Test
        @DisplayName("'A' → 0.0% (un seul nucléotide)")
        void gcContent_singleA_returns0() {
            assertEquals(0.0, analyzer.gcContent("A"), 0.001);
        }

        @Test
        @DisplayName("Résultat dans l'intervalle [0.0, 100.0]")
        void gcContent_resultInValidRange() {
            double result = analyzer.gcContent("ATGCATGC");
            assertTrue(result >= 0.0 && result <= 100.0,
                "Le taux GC doit être entre 0 et 100, obtenu : " + result);
        }

        // ── ⑥ assertThrows — Exceptions ──────────────────────

        @Test
        @DisplayName("null → IllegalArgumentException")
        void gcContent_null_throwsException() {
            assertThrows(IllegalArgumentException.class,
                () -> analyzer.gcContent(null));
        }

        @Test
        @DisplayName("Séquence vide → IllegalArgumentException")
        void gcContent_empty_throwsException() {
            assertThrows(IllegalArgumentException.class,
                () -> analyzer.gcContent(""));
        }

        @Test
        @DisplayName("Séquence invalide 'ATXG' → IllegalArgumentException")
        void gcContent_invalid_throwsException() {
            assertThrows(IllegalArgumentException.class,
                () -> analyzer.gcContent("ATXG"));
        }

        // ── ② @ParameterizedTest @CsvSource ──────────────────

        @ParameterizedTest(name = "gcContent(\"{0}\") ≈ {1}%")
        @CsvSource({
            "GGGGGGGG, 100.0",
            "AAAAAAAA,   0.0",
            "GCGCGCGC, 100.0",
            "ATATATAT,   0.0",
            "ATGC,       50.0",
            "AATGCC,     50.0",   // 3 GC sur 6
            "GGGAAT,     50.0",   // 3 GC sur 6
            "GCATGCAT,   50.0",
            "GGGGATTT,   50.0",   // 4 GC sur 8
            "GGGTTTT,    42.857"  // 3/7 ≈ 42.857%
        })
        @DisplayName("@CsvSource — taux GC calculés")
        void gcContent_csvCases(String seq, double expected) {
            assertEquals(expected, analyzer.gcContent(seq), 0.001);
        }

        // ── ⑦ assertAll — précision sur différentes séquences

        @Test
        @DisplayName("assertAll — précision sur séquences biologiques connues")
        void gcContent_biologicalPrecision_assertAll() {
            assertAll("Taux GC de séquences biologiques de référence",
                // GC de l'ARNr 16S d'E. coli ≈ 54% — ici séquences fictives calibrées
                () -> assertEquals(50.0, analyzer.gcContent("ATGCATGC"), 0.001),
                () -> assertEquals(25.0, analyzer.gcContent("AAAGAAAC"), 0.001),  // 2/8
                () -> assertEquals(75.0, analyzer.gcContent("GCGCATGC"), 0.001)   // 6/8
            );
        }
    }

    // ═════════════════════════════════════════════════════════
    //  ③ @Nested — IS PALINDROME
    // ═════════════════════════════════════════════════════════
    @Nested
    @DisplayName("④ isPalindrome() — Palindromes génétiques")
    @Tag("palindrome")
    class PalindromeTests {

        // ── ① @Test — Cas nominaux ────────────────────────────

        @Test
        @DisplayName("'GAATTC' (EcoRI) → true — site de restriction classique")
        void palindrome_EcoRI_isTrue() {
            assertTrue(analyzer.isPalindrome("GAATTC"));
        }

        @Test
        @DisplayName("'AAGCTT' (HindIII) → true — site de restriction classique")
        void palindrome_HindIII_isTrue() {
            assertTrue(analyzer.isPalindrome("AAGCTT"));
        }

        @Test
        @DisplayName("'GGATCC' (BamHI) → true — site de restriction classique")
        void palindrome_BamHI_isTrue() {
            assertTrue(analyzer.isPalindrome("GGATCC"));
        }

        @Test
        @DisplayName("'ATCG' → false — pas un palindrome")
        void palindrome_nonPalindrome_isFalse() {
            assertFalse(analyzer.isPalindrome("ATCG"));
        }

        @Test
        @DisplayName("Séquence de longueur impaire → false")
        void palindrome_oddLength_isFalse() {
            assertFalse(analyzer.isPalindrome("ATG"));
        }

        @Test
        @DisplayName("Séquence vide → false")
        void palindrome_empty_isFalse() {
            assertFalse(analyzer.isPalindrome(""));
        }

        @Test
        @DisplayName("null → false (validate lève l'exception, capturée)")
        void palindrome_null_returnsFalse() {
            // isPalindrome appelle validate() qui lève une exception ;
            // la méthode ne la propage pas, elle retourne false
            assertFalse(analyzer.isPalindrome(null));
        }

        @Test
        @DisplayName("Séquence invalide 'GAATTX' → false")
        void palindrome_invalid_isFalse() {
            assertFalse(analyzer.isPalindrome("GAATTX"));
        }

        // ── ② @ParameterizedTest @CsvSource ──────────────────

        @ParameterizedTest(name = "isPalindrome(\"{0}\") == {1}")
        @CsvSource({
            "GAATTC, true",    // EcoRI
            "AAGCTT, true",    // HindIII
            "GGATCC, true",    // BamHI
            "CTGCAG, true",    // PstI
            "ATCGAT, true",    // ClaI
            "ATCG,   false",
            "AATT,   true",
            "AAAA,   false",
            "ATG,    false",   // longueur impaire
            "'',     false"    // vide
        })
        @DisplayName("@CsvSource — palindromes et non-palindromes")
        void palindrome_csvCases(String seq, boolean expected) {
            assertEquals(expected, analyzer.isPalindrome(seq));
        }

        // ── ⑦ assertAll — plusieurs sites de restriction ─────

        @Test
        @DisplayName("assertAll — 3 sites de restriction connus sont palindromiques")
        void palindrome_restrictionSites_assertAll() {
            assertAll("Sites de restriction enzymatique (palindromes biologiques)",
                () -> assertTrue(analyzer.isPalindrome("GAATTC"), "EcoRI"),
                () -> assertTrue(analyzer.isPalindrome("AAGCTT"), "HindIII"),
                () -> assertTrue(analyzer.isPalindrome("GGATCC"), "BamHI")
            );
        }
    }

    // ═════════════════════════════════════════════════════════
    //  ③ @Nested — TRANSCRIBE
    // ═════════════════════════════════════════════════════════
    @Nested
    @DisplayName("⑤ transcribe() — Transcription ADN → ARN")
    @Tag("transcription")
    class TranscribeTests {

        // ── ① @Test — Cas nominaux ────────────────────────────

        @Test
        @DisplayName("'ATCG' → 'AUCG'")
        void transcribe_basic() {
            assertEquals("AUCG", analyzer.transcribe("ATCG"));
        }

        @Test
        @DisplayName("'TTTT' → 'UUUU' (tous les T remplacés)")
        void transcribe_allT() {
            assertEquals("UUUU", analyzer.transcribe("TTTT"));
        }

        @Test
        @DisplayName("'AAAA' → 'AAAA' (aucun T, pas de changement)")
        void transcribe_noT() {
            assertEquals("AAAA", analyzer.transcribe("AAAA"));
        }

        @Test
        @DisplayName("Minuscule 'atcg' → 'AUCG' (sortie toujours en majuscules)")
        void transcribe_lowercase_input() {
            assertEquals("AUCG", analyzer.transcribe("atcg"));
        }

        @Test
        @DisplayName("Longueur ARN = longueur ADN")
        void transcribe_lengthPreserved() {
            String seq = "ATCGATCGATCG";
            assertEquals(seq.length(), analyzer.transcribe(seq).length());
        }

        @Test
        @DisplayName("Le résultat ne contient pas de 'T'")
        void transcribe_noTInResult() {
            String rna = analyzer.transcribe("ATCGATCG");
            assertFalse(rna.contains("T"),
                "L'ARN transcrit ne doit contenir aucun 'T'");
        }

        @Test
        @DisplayName("Le résultat ne contient pas de minuscules")
        void transcribe_resultIsUpperCase() {
            String rna = analyzer.transcribe("atcg");
            assertEquals(rna, rna.toUpperCase(),
                "La transcription doit être en majuscules");
        }

        // ── ⑥ assertThrows — Exceptions ──────────────────────

        @Test
        @DisplayName("null → IllegalArgumentException")
        void transcribe_null_throwsException() {
            assertThrows(IllegalArgumentException.class,
                () -> analyzer.transcribe(null));
        }

        @Test
        @DisplayName("Séquence invalide 'ATUG' → IllegalArgumentException")
        void transcribe_invalidSeq_throwsException() {
            assertThrows(IllegalArgumentException.class,
                () -> analyzer.transcribe("ATUG"));
        }

        @Test
        @DisplayName("Séquence vide → IllegalArgumentException")
        void transcribe_empty_throwsException() {
            assertThrows(IllegalArgumentException.class,
                () -> analyzer.transcribe(""));
        }

        // ── ② @ParameterizedTest @CsvSource ──────────────────

        @ParameterizedTest(name = "transcribe(\"{0}\") == \"{1}\"")
        @CsvSource({
            "ATCG,     AUCG",
            "TTTT,     UUUU",
            "AAAA,     AAAA",
            "CCCC,     CCCC",
            "GGGG,     GGGG",
            "GATTACA,  GAUUACA",
            "AATTCCGG, AAUUCCGG",
            "atcg,     AUCG",    // casse minuscule
            "AtCg,     AUCG"     // casse mixte
        })
        @DisplayName("@CsvSource — paires ADN / ARN")
        void transcribe_csvCases(String dna, String expectedRna) {
            assertEquals(expectedRna, analyzer.transcribe(dna));
        }

        // ── ⑦ assertAll — propriétés de la transcription ─────

        @Test
        @DisplayName("assertAll — G, C, A conservés ; T remplacé par U")
        void transcribe_properties_assertAll() {
            String result = analyzer.transcribe("ATCG");
            assertAll("Propriétés de la transcription pour 'ATCG' → 'AUCG'",
                () -> assertEquals("AUCG", result),
                () -> assertFalse(result.contains("T"), "Pas de T dans l'ARN"),
                () -> assertTrue(result.contains("U"),  "U présent dans l'ARN"),
                () -> assertEquals(4, result.length(), "Longueur conservée")
            );
        }
    }

    // ═════════════════════════════════════════════════════════
    //  ③ @Nested — TESTS D'INTÉGRATION (chaîne de méthodes)
    // ═════════════════════════════════════════════════════════
    @Nested
    @DisplayName("⑥ Tests d'intégration — enchaînement de méthodes")
    @Tag("integration")
    class IntegrationTests {

        @Test
        @DisplayName("validate → complement → gcContent : pipeline complet")
        void pipeline_validateComplementGC() {
            String seq = "ATGCATGC";
            assertTrue(analyzer.validate(seq));
            String comp = analyzer.complement(seq);
            assertEquals(50.0, analyzer.gcContent(comp), 0.001);
        }

        @Test
        @DisplayName("validate → transcribe → longueur conservée")
        void pipeline_validateThenTranscribe() {
            String seq = "GATTACA";
            assertTrue(analyzer.validate(seq));
            String rna = analyzer.transcribe(seq);
            assertEquals(seq.length(), rna.length());
            assertFalse(rna.contains("T"));
        }

        @Test
        @DisplayName("Site EcoRI : palindrome + taux GC + transcription")
        void ecoRI_fullPipeline() {
            String ecoRI = "GAATTC";
            assertAll("Pipeline complet sur le site EcoRI",
                () -> assertTrue(analyzer.validate(ecoRI)),
                () -> assertTrue(analyzer.isPalindrome(ecoRI)),
                () -> assertEquals(33.333, analyzer.gcContent(ecoRI), 0.001),
                () -> assertEquals("GAAUUC", analyzer.transcribe(ecoRI))
            );
        }
    }

    // ═════════════════════════════════════════════════════════
    //  ④ @RepeatedTest — stabilité / idempotence
    // ═════════════════════════════════════════════════════════
    @Nested
    @DisplayName("⑦ @RepeatedTest — Idempotence et stabilité")
    @Tag("repeated")
    class RepeatedTests {

        @RepeatedTest(value = 5, name = "Répétition {currentRepetition}/{totalRepetitions}")
        @DisplayName("validate('ATCG') est stable sur 5 appels")
        void validate_isStable(RepetitionInfo info) {
            assertTrue(analyzer.validate("ATCG"),
                "Doit retourner true à chaque répétition : " + info.getCurrentRepetition());
        }

        @RepeatedTest(value = 3, name = "gcContent stable — répétition {currentRepetition}")
        @DisplayName("gcContent('ATGC') est idempotent sur 3 appels")
        void gcContent_isIdempotent() {
            assertEquals(50.0, analyzer.gcContent("ATGC"), 0.001);
        }

        @RepeatedTest(value = 3, name = "complement stable — répétition {currentRepetition}")
        @DisplayName("complement est déterministe sur 3 appels")
        void complement_isDeterministic() {
            assertEquals("CGAT", analyzer.complement("ATCG"));
        }
    }

    // ═════════════════════════════════════════════════════════
    //  ⑪ @Timeout — tests de performance
    // ═════════════════════════════════════════════════════════
    @Nested
    @DisplayName("⑧ @Timeout — Contraintes de performance")
    @Tag("performance")
    class TimeoutTests {

        @Test
        @Timeout(1)   // doit se terminer en moins de 1 seconde
        @DisplayName("validate sur séquence de 10 000 caractères < 1 s")
        void validate_largeSequence_underOneSecond() {
            String large = "ATCG".repeat(2500); // 10 000 caractères
            assertTrue(analyzer.validate(large));
        }

        @Test
        @Timeout(1)
        @DisplayName("complement sur séquence de 10 000 caractères < 1 s")
        void complement_largeSequence_underOneSecond() {
            String large = "ATCG".repeat(2500);
            assertNotNull(analyzer.complement(large));
        }

        @Test
        @Timeout(1)
        @DisplayName("gcContent sur séquence de 10 000 caractères < 1 s")
        void gcContent_largeSequence_underOneSecond() {
            String large = "ATCG".repeat(2500);
            assertEquals(50.0, analyzer.gcContent(large), 0.001);
        }
    }





}
