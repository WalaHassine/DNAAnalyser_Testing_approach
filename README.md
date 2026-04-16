# DNAAnalyzer

DNAAnalyzer est une bibliothèque Java qui traite des séquences d'ADN (A, T, C, G).

## Fonctionnalités

1. **`validate(String seq)`**: Valide si la séquence contient seulement A/T/C/G.
2. **`complement(String seq)`**: Retourne le brin complémentaire inversé.
3. **`gcContent(String seq)`**: Pourcentage de G+C.
4. **`isPalindrome(String seq)`**: Vérifie si palindrome génétique (longueur paire).
5. **`transcribe(String seq)`**: Transcrit ADN en ARN (T → U).

## Structure du projet

```
DNA_Analyser/
├── pom.xml
├── src/
│   ├── main/
│   │   └── java/
│   │       └── dna/
│   │           └── DNAAnalyzer.java
│   └── test/
│       └── java/
│           └── dna/
│               └── DNAAnalyzerTest.java
└── README.md
```

## Compilation et Tests

```bash
mvn clean compile
mvn test
```

## Utilisation

```java
DNAAnalyzer analyzer = new DNAAnalyzer();
boolean valid = analyzer.validate("ATCG"); // true
String comp = analyzer.complement("ATCG"); // "CGAT"
double gc = analyzer.gcContent("ATGC"); // 50.0
boolean pal = analyzer.isPalindrome("GAATTC"); // true
String rna = analyzer.transcribe("ATCG"); // "AUCG"
```

## Dépendances

- JUnit Jupiter 5.10.3 (tests)

