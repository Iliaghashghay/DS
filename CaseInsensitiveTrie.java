public class CaseInsensitiveTrie {
    private TrieNode root;

    private class TrieNode {
        private TrieNode[] children;
        private boolean isEndOfWord;

        public TrieNode() {
            children = new TrieNode[52];
            isEndOfWord = false;
        }
    }

    public CaseInsensitiveTrie() {
        root = new TrieNode();
    }

    private int getIndex(char ch) {
        if (ch >= 'a' && ch <= 'z') {
            return ch - 'a';
        } else if (ch >= 'A' && ch <= 'Z') {
            return 26 + (ch - 'A');
        }
        return -1; // Not a letter
    }

    private char getCharFromIndex(int index) {
        if (index < 26) {
            return (char) ('a' + index);
        } else {
            return (char) ('A' + (index - 26));
        }
    }

    public void insert(String word) {
        TrieNode node = root;
        for (char ch : word.toCharArray()) {
            int index = getIndex(ch);
            if (index == -1) continue;

            if (node.children[index] == null) {
                node.children[index] = new TrieNode();
            }
            node = node.children[index];
        }
        node.isEndOfWord = true;
    }

    public boolean search(String word) {
        TrieNode node = root;
        for (char ch : word.toCharArray()) {
            int index = getIndex(ch);
            if (index == -1 || node.children[index] == null) {
                return false;
            }
            node = node.children[index];
        }
        return node.isEndOfWord;
    }

    public boolean searchIgnoreCase(String word) {
        return searchCaseInsensitive(root, word.toLowerCase(), 0);
    }

    private boolean searchCaseInsensitive(TrieNode node, String word, int index) {
        if (index == word.length()) {
            return node.isEndOfWord;
        }

        char ch = word.charAt(index);
        int lowerIndex = getIndex(Character.toLowerCase(ch));
        int upperIndex = getIndex(Character.toUpperCase(ch));

        if (lowerIndex != -1 && node.children[lowerIndex] != null) {
            if (searchCaseInsensitive(node.children[lowerIndex], word, index + 1)) {
                return true;
            }
        }

        if (upperIndex != -1 && node.children[upperIndex] != null) {
            return searchCaseInsensitive(node.children[upperIndex], word, index + 1);
        }

        return false;
    }
}