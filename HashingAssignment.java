import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
 * Programming Assignment 5: Hashing
 * Part A - Hash table (7 slots, slot = key % 7) with chaining and linear probing
 * Part B - Group anagrams with a HashMap
 *
 * Student : Rutuja Lokhande
 * Roll No.: 150096725202
 * Class   : Larry Page
 */
public class HashingAssignment {

    static final int SIZE = 7;       // the table has 7 slots: 0 to 6
    static final int EMPTY = -1;     // keys are 0 or more, so -1 can mean "empty slot"

    // Table 1 (chaining): every slot holds a list of keys.
    static List<List<Integer>> chainTable = new ArrayList<>();

    // Table 2 (linear probing): every slot holds one key or EMPTY.
    static int[] probeTable = new int[SIZE];

    // When true, insertProbe() and groupAnagrams() print their dry-run rows.
    static boolean TRACE = false;

    // Start both tables from scratch (only arrays and lists, no HashMap/HashSet).
    static void resetTables() {
        chainTable = new ArrayList<>();
        for (int i = 0; i < SIZE; i++) {
            chainTable.add(new ArrayList<>());
        }
        Arrays.fill(probeTable, EMPTY);
    }

    // ------------------------------------------------------------------
    // Part A, function 1: chaining insert - add the key at the end of its list
    // ------------------------------------------------------------------
    static void insertChain(int key) {
        int slot = key % SIZE;
        chainTable.get(slot).add(key);
    }

    // ------------------------------------------------------------------
    // Part A, function 2: chaining search - look only in the key's own list
    // ------------------------------------------------------------------
    static boolean searchChain(int key) {
        int slot = key % SIZE;
        return chainTable.get(slot).contains(key);
    }

    // ------------------------------------------------------------------
    // Part A, function 3: linear probing insert - next free slot, wrap 6 -> 0
    // ------------------------------------------------------------------
    static void insertProbe(int key) {
        int start = key % SIZE;
        int slot = start;
        StringBuilder tried = new StringBuilder();
        for (int step = 0; step < SIZE; step++) {
            if (TRACE) {
                tried.append(step > 0 ? ", " : "").append(slot);
            }
            if (probeTable[slot] == EMPTY) {
                probeTable[slot] = key;
                if (TRACE) {
                    System.out.println("  insert " + key + ": " + key + " % 7 = " + start
                            + ", slots tried: " + tried + ", stored in slot " + slot);
                }
                return;
            }
            slot = (slot + 1) % SIZE;          // after slot 6 comes slot 0
        }
        // All 7 slots are taken: the table is full, nothing is stored.
    }

    // ------------------------------------------------------------------
    // Part A, function 4: linear probing search
    // Stops at an empty slot, or after all 7 slots have been checked.
    // ------------------------------------------------------------------
    static boolean searchProbe(int key) {
        int slot = key % SIZE;
        for (int checked = 0; checked < SIZE; checked++) {
            if (probeTable[slot] == key) {
                return true;
            }
            if (probeTable[slot] == EMPTY) {
                return false;
            }
            slot = (slot + 1) % SIZE;
        }
        return false;                           // all 7 slots checked
    }

    // ------------------------------------------------------------------
    // Helper: print each table, one slot per line
    // ------------------------------------------------------------------
    static void printChain() {
        for (int i = 0; i < SIZE; i++) {
            System.out.println("   " + i + ": " + chainTable.get(i));
        }
    }

    static void printProbe() {
        for (int i = 0; i < SIZE; i++) {
            System.out.println("   " + i + ": " + (probeTable[i] == EMPTY ? "empty" : String.valueOf(probeTable[i])));
        }
    }

    // One-line versions, used only to compare with the expected result.
    static String chainText() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < SIZE; i++) {
            sb.append(i == 0 ? "" : "; ").append(i).append(": ").append(chainTable.get(i));
        }
        return sb.toString();
    }

    static String probeText() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < SIZE; i++) {
            sb.append(i == 0 ? "" : ", ").append(probeTable[i] == EMPTY ? "empty" : String.valueOf(probeTable[i]));
        }
        return sb.toString();
    }

    // ------------------------------------------------------------------
    // Part B: group anagrams. HashMap key = the word's letters, sorted.
    // ------------------------------------------------------------------
    static List<List<String>> groupAnagrams(String[] words) {
        Map<String, List<String>> map = new HashMap<>();
        for (String word : words) {
            char[] letters = word.toCharArray();
            Arrays.sort(letters);
            String key = new String(letters);               // sorted letters
            boolean isNew = !map.containsKey(key);
            if (isNew) {
                map.put(key, new ArrayList<>());            // new key: create the list
            }
            map.get(key).add(word);
            if (TRACE) {
                System.out.println("  word " + word + ": sorted letters " + key
                        + (isNew ? ", starts a new group " : ", joins the group ") + map.get(key));
            }
        }
        return new ArrayList<>(map.values());
    }

    // ------------------------------------------------------------------
    // Test runners
    // ------------------------------------------------------------------
    static int passed = 0;
    static int total = 0;

    static void begin(String title) {
        total++;
        System.out.println("Test " + total + " [" + title + "]");
    }

    static void end(boolean ok) {
        if (ok) {
            passed++;
        }
        System.out.println("   Result : " + (ok ? "PASS" : "FAIL"));
        System.out.println();
    }

    // Groups may come in any order, so compare them after sorting.
    static List<String> sortedGroups(List<List<String>> groups) {
        List<String> texts = new ArrayList<>();
        for (List<String> g : groups) {
            texts.add(g.toString());
        }
        Collections.sort(texts);
        return texts;
    }

    static void testAnagrams(String[] words, String[][] expected) {
        begin("Anagrams");
        System.out.println("   words  : " + Arrays.toString(words));
        List<List<String>> groups = groupAnagrams(words);
        List<List<String>> expectedGroups = new ArrayList<>();
        for (String[] e : expected) {
            expectedGroups.add(Arrays.asList(e));
        }
        System.out.println("   groups : " + groups.size() + " -> " + sortedGroups(groups));
        System.out.println("   expected: " + expectedGroups.size() + " -> " + sortedGroups(expectedGroups));
        end(sortedGroups(groups).equals(sortedGroups(expectedGroups)));
    }

    public static void main(String[] args) {
        int[] sample = {10, 20, 15, 7, 22, 17};

        // Optional: run with the argument "trace" to print the dry-run rows.
        if (args.length > 0 && args[0].equals("trace")) {
            TRACE = true;
            resetTables();
            System.out.println("=== Dry run: linear probing, insert 10, 20, 15, 7, 22, 17 ===");
            for (int key : sample) {
                insertProbe(key);
            }
            System.out.println("=== Dry run: groupAnagrams ===");
            groupAnagrams(new String[]{"eat", "tea", "tan", "ate", "nat", "bat"});
            return;
        }

        System.out.println("===== Part A: Hash table (7 slots, slot = key % 7) =====");
        System.out.println();

        // ---- chaining ----
        resetTables();
        for (int key : sample) {
            insertChain(key);
        }
        begin("Chaining insert 10,20,15,7,22,17");
        printChain();
        String expChain = "0: [7]; 1: [15, 22]; 2: []; 3: [10, 17]; 4: []; 5: []; 6: [20]";
        end(chainText().equals(expChain));

        begin("Chaining search");
        boolean c22 = searchChain(22);
        boolean c8 = searchChain(8);
        System.out.println("   searchChain(22) : " + c22 + "   (expected true)");
        System.out.println("   searchChain(8)  : " + c8 + "   (expected false)");
        end(c22 && !c8);

        // ---- linear probing ----
        for (int key : sample) {
            insertProbe(key);
        }
        begin("Probing insert 10,20,15,7,22,17");
        printProbe();
        end(probeText().equals("7, 15, 22, 10, 17, empty, 20"));

        begin("Probing search");
        boolean p22 = searchProbe(22);
        boolean p17 = searchProbe(17);
        boolean p8 = searchProbe(8);
        System.out.println("   searchProbe(22) : " + p22 + "   (expected true)");
        System.out.println("   searchProbe(17) : " + p17 + "   (expected true)");
        System.out.println("   searchProbe(8)  : " + p8 + "   (expected false)");
        end(p22 && p17 && !p8);

        begin("Probing insertProbe(13), wrap-around");
        insertProbe(13);                       // 13 % 7 = 6: slots 6,0,1,2,3,4 taken -> slot 5
        printProbe();
        end(probeTable[5] == 13 && probeText().equals("7, 15, 22, 10, 17, 13, 20"));

        begin("Probing searchProbe(8) on the full table");
        boolean full8 = searchProbe(8);
        System.out.println("   searchProbe(8) : " + full8 + "   (expected false, stops after 7 slots)");
        end(!full8);

        System.out.println("===== Part B: Group anagrams =====");
        System.out.println();
        testAnagrams(new String[]{"eat", "tea", "tan", "ate", "nat", "bat"},
                new String[][]{{"eat", "tea", "ate"}, {"tan", "nat"}, {"bat"}});
        testAnagrams(new String[]{"listen", "silent", "enlist", "google"},
                new String[][]{{"listen", "silent", "enlist"}, {"google"}});
        testAnagrams(new String[]{"abc", "def"},
                new String[][]{{"abc"}, {"def"}});
        testAnagrams(new String[]{"ab", "ba", "ab"},
                new String[][]{{"ab", "ba", "ab"}});
        testAnagrams(new String[]{"a"},
                new String[][]{{"a"}});

        System.out.println("===== Summary: " + passed + " / " + total + " tests passed =====");
    }
}