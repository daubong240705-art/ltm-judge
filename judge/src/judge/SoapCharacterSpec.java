package judge;

import java.util.*;

enum SoapCharacterSpec implements ProblemSpec {
    LENGTH, TEXT_EXTREMES, ARRAY_EXTREMES, CASES, LETTERS, GROUP_VOWELS, ROTATE_SIZE, ROTATE_ASCII;

    @Override public TestData generate(Random random) {
        Object input = switch (this) {
            case LENGTH, ARRAY_EXTREMES, TEXT_EXTREMES -> {
                var words = new ArrayList<>(List.of(word(random, 8), word(random, 2), word(random, 8), word(random, 2)));
                for (int count = random.nextInt(2, 7); count > 0; count--) words.add(word(random, random.nextInt(3, 8)));
                Collections.shuffle(words, random);
                yield this == TEXT_EXTREMES ? "  " + String.join("   ", words) + " " : words;
            }
            case CASES -> "  " + word(random, 3).toUpperCase(Locale.ROOT) + "__" + word(random, 4) + "  _" + word(random, 5) + " ";
            case LETTERS -> word(random, 3).toUpperCase(Locale.ROOT) + "&< 20-" + word(random, 5) + "!?";
            case GROUP_VOWELS -> {
                var words = new ArrayList<>(List.of("apple", "banana", "pear", "grape", "kiwi", "rhythm", "IDEA"));
                for (int count = random.nextInt(2, 7); count > 0; count--) words.add(word(random, random.nextInt(3, 9)));
                Collections.shuffle(words, random);
                yield words;
            }
            case ROTATE_SIZE, ROTATE_ASCII -> {
                int size = random.nextInt(4, 12);
                int first;
                do { first = random.nextInt('A', 'Z' + 1); } while (first % size == 0);
                var letters = new ArrayList<Integer>();
                letters.add(first);
                random.ints(size - 1, 'a', 'z' + 1).forEach(letters::add);
                yield letters;
            }
        };
        return new TestData(Map.of("input", input));
    }

    @Override public ExpectedData expected(TestData input) {
        Object value = input.bindings().get("input");
        Object result = switch (this) {
            case LENGTH -> strings(value).stream().sorted(Comparator.comparingInt(String::length)).toList();
            case TEXT_EXTREMES -> extremes(List.of(((String) value).strip().split("\\s+")), "; ");
            case ARRAY_EXTREMES -> extremes(strings(value), ";");
            case CASES -> cases((String) value);
            case LETTERS -> new StringBuilder(((String) value).replaceAll("[^\\p{L}]", "")).reverse().toString();
            case GROUP_VOWELS -> groups(strings(value));
            case ROTATE_SIZE, ROTATE_ASCII -> {
                var letters = ((List<?>) value).stream().map(Integer.class::cast).toList();
                int distance = this == ROTATE_SIZE ? letters.size() : letters.getFirst();
                int cut = letters.size() - distance % letters.size();
                var rotated = new ArrayList<>(letters.subList(cut, letters.size()));
                rotated.addAll(letters.subList(0, cut));
                yield rotated;
            }
        };
        return new ExpectedData(Map.of("result", result));
    }

    @Override public Set<String> checkers() {
        return this == GROUP_VOWELS ? Set.of("unorderedGroups") : Set.of();
    }

    @Override public boolean check(String name, Object actual, Object expected) {
        if (this != GROUP_VOWELS || !name.equals("unorderedGroups")) throw new IllegalArgumentException(name);
        return actual instanceof List<?> groups && expected instanceof List<?> target
                && groups.size() == target.size() && new HashSet<>(groups).equals(new HashSet<>(target));
    }

    private static String word(Random random, int length) {
        var text = new StringBuilder();
        random.ints(length, 'a', 'z' + 1).forEach(text::appendCodePoint);
        return text.toString();
    }

    private static List<String> strings(Object input) {
        return ((List<?>) input).stream().map(String.class::cast).toList();
    }

    private static String extremes(List<String> words, String delimiter) {
        var length = Comparator.comparingInt(String::length);
        return Collections.max(words, length) + delimiter + Collections.min(words, length);
    }

    private static List<String> cases(String text) {
        var words = text.strip().toLowerCase(Locale.ROOT).split("[ _]+");
        var capitalized = Arrays.stream(words).map(word -> Character.toUpperCase(word.charAt(0)) + word.substring(1)).toList();
        return List.of(String.join("", capitalized), words[0] + String.join("", capitalized.subList(1, words.length)), String.join("_", words));
    }

    private static List<String> groups(List<String> words) {
        var groups = new TreeMap<Integer, List<String>>();
        for (String word : words) {
            int count = word.length() - word.replaceAll("[aeiouAEIOU]", "").length();
            groups.computeIfAbsent(count, ignored -> new ArrayList<>()).add(word);
        }
        return groups.values().stream().map(group -> {
            group.sort(Comparator.naturalOrder());
            return String.join(", ", group);
        }).toList();
    }
}
