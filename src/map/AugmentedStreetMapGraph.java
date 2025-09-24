package src.map;

import src.structure.KDTree;
import src.structure.Point;
import src.graph.streetmap.StreetMapGraph;
import src.graph.streetmap.Node;

import java.util.*;

/**
 * An augmented graph that is more powerful that a standard StreetMapGraph.
 * Specifically, it supports the following additional operations:
 */
public class AugmentedStreetMapGraph extends StreetMapGraph {
    private class TrieNode {
        private boolean isKey; // whether a string ending at this TrieNode is a key
        private String fullKey; // the full key at this TrieNode (before being cleaned)
        private Map<Character, TrieNode> nextTable; // each char points to a new TrieNode
        private List<Node> nodes; // list of location-Nodes at this TrieNode

        public TrieNode() {
            isKey = false;
            nextTable = new HashMap<>();
        }

        public boolean contain(char ch) {
            return nextTable.containsKey(ch);
        }

        public void add(char ch) {
            if (!contain(ch)) {
                nextTable.put(ch, new TrieNode());
            }
        }

        /* The next TrieNode that the given char points to */
        public TrieNode next(char ch) {
            return nextTable.get(ch);
        }

        /* If the string at this TrieNode is a key, use this function to
        *  set isKey, fullKey and update the list of location-Nodes*/
        public void setTrue(String string, Node node) {
            isKey = true;
            fullKey = string;
            if (nodes == null) {
                nodes = new ArrayList<>();
            }
            nodes.add(node);
        }

        public boolean isKey() {
            return isKey;
        }

        public String getFullKey() {
            return fullKey;
        }

        public Set<Character> allNextLetters() {
            return nextTable.keySet();
        }

        public List<Node> getNodes() {
            return nodes;
        }
    }

    /** Trie of cleaned strings
     *  Also store pre-clean strings */
    private class Trie {
        private TrieNode trie;

        public Trie() {
            trie = new TrieNode();
        }

        /* Add a string to Trie, also record its location-Node
        *  The argument string is not cleaned yet. */
        public void add(String string, Node node) {
            String stringCleaned = cleanString(string);
            TrieNode current = trie;
            for (char ch : stringCleaned.toCharArray()) {
                current.add(ch);
                current = current.next(ch);
            }
            current.setTrue(string, node); // store pre-clean strings.
        }

        /* Get all keys whose cleaned form matches prefix's cleaned form */
        /* The argument string is not cleaned yet. */
        public List<String> autocomplete(String prefix) {
            List<String> result = new ArrayList<>();
            autocompleteHelper(cleanString(prefix), trie, result);
            return result;
        }

        public void autocompleteHelper(String prefix, TrieNode node, List<String> list) {
            if (prefix.isEmpty()) {
                /* Only after all chars in prefix are seen, keys are added to the list. */
                if (node.isKey()) {
                    list.add(node.getFullKey());
                }
                for (char ch : node.allNextLetters()) {
                    autocompleteHelper("", node.next(ch), list);
                }
            } else {
                char ch = prefix.charAt(0);
                if (node.contain(ch)) {
                    autocompleteHelper(prefix.substring(1), node.next(ch), list);
                }
            }
        }

        /* Get location-Nodes from a string */
        /* The argument string is not cleaned yet. */
        public List<Node> getNodes(String string) {
            String stringCleaned = cleanString(string);
            TrieNode current = trie;
            for (char ch : stringCleaned.toCharArray()) {
                if (!current.contain(ch)) {
                    return new ArrayList<>();
                }
                current = current.next(ch);
            }
            if (!current.isKey()) {
                return new ArrayList<>();
            }
            return current.getNodes();
        }
    }

    private KDTree tree; // KdTree to store points
    private Map<Point, Node> map; // Map from a point to a node
    private Trie trie; // Trie for search function

    public AugmentedStreetMapGraph(String dbPath) {
        super(dbPath);
        List<Node> nodes = this.getNodes();

        List<Point> points = new ArrayList<>();
        map = new HashMap<>();
        for (Node n : nodes) {
            // Only consider nodes that have edges
            if (!this.neighbors(n.id()).isEmpty()) {
                Point p = new Point(n.lon(), n.lat()); // Convert node to point
                map.put(p, n);
                points.add(p);
            }
        }

        tree = new KDTree(points); // Construct a KdTree

        trie = new Trie();
        for (Node n : nodes) {
            // Only consider nodes that have names
            if (n.name() != null && !n.name().isEmpty()) {
                trie.add(n.name(), n); // Construct a Trie
            }
        }
    }


    /**
     * Returns the vertex closest to the given longitude and latitude.
     * @param lon The target longitude.
     * @param lat The target latitude.
     * @return The id of the node in the graph closest to the target.
     */
    public long closest(double lon, double lat) {
        return map.get(tree.nearest(lon, lat)).id();
    }


    /**
     * In linear time, collect all the names of OSM locations that prefix-match the query string.
     * @param prefix Prefix string to be searched for. Could be any case, with our without
     *               punctuation.
     * @return A <code>List</code> of the full names of locations whose cleaned name matches the
     * cleaned <code>prefix</code>.
     */
    public List<String> getLocationsByPrefix(String prefix) {
        return trie.autocomplete(prefix);
    }

    /**
     * Collect all locations that match a cleaned <code>locationName</code>, and return
     * information about each node that matches.
     * @param locationName A full name of a location searched for.
     * @return A list of locations whose cleaned name matches the
     * cleaned <code>locationName</code>, and each location is a map of parameters for the Json
     * response as specified: <br>
     * "lat" -> Number, The latitude of the node. <br>
     * "lon" -> Number, The longitude of the node. <br>
     * "name" -> String, The actual name of the node. <br>
     * "id" -> Number, The id of the node. <br>
     */
    public List<Map<String, Object>> getLocations(String locationName) {
        List<Map<String, Object>> result = new ArrayList<>();

        List<Node> nodes = trie.getNodes(locationName);
        for (Node n : nodes) {
            Map<String, Object> map = new HashMap<>();
            map.put("lat", n.lat());
            map.put("lon", n.lon());
            map.put("name", n.name());
            map.put("id", n.id());
            result.add(map);
        }

        return result;
    }


    /**
     * Helper to process strings into their "cleaned" form, ignoring punctuation and capitalization.
     * @param s Input string.
     * @return Cleaned string.
     */
    private static String cleanString(String s) {
        return s.replaceAll("[^a-zA-Z ]", "").toLowerCase();
    }

}
