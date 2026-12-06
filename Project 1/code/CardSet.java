public class CardSet {
    // Equivalent of a C++ set which holds cards according to their (health, time) pair
    // implemented with AVL tree
    public class Node {
        Card card;
        Node left, right;
        int height;

        Node(Card c) {
            this.card = c;
            this.height = 1;
        }
    }

    public Node root;

    public void insert(Card c) {
        root = insertNode(root, c);
    }

    public void delete(Card c) {
        root = deleteNode(root, c);
    }

    // First card with health >= h
    public Card findFirstGE(int h) {
        Node cur = root;
        Node best = null;
        while (cur != null) {
            if (cur.card.health >= h) {
                best = cur;
                cur = cur.left; // try to find smaller timeInserted
            } else {
                cur = cur.right;
            }
        }
        return best == null ? null : best.card;
    }

    // Largest health <= h, then minimal timeInserted with that health
    public Card findLastLE(int h) {
        Node cur = root;
        Node candidate = null;
        while (cur != null) {
            if (cur.card.health <= h) {
                candidate = cur; // possible largest health <= h
                cur = cur.right;
            } else {
                cur = cur.left;
            }
        }
        if (candidate == null) return null;

        // Now find minimal timeInserted among all cards with candidate.card.health
        int targetHealth = candidate.card.health;
        Node minNode = candidate;
        cur = root;
        while (cur != null) {
            if (cur.card.health == targetHealth) {
                if (cur.card.timeInserted < minNode.card.timeInserted) {
                    minNode = cur;
                }
                cur = cur.left; // still try left
            } else if (cur.card.health < targetHealth) {
                cur = cur.right;
            } else {
                cur = cur.left;
            }
        }
        return minNode.card;
    }

    private Node insertNode(Node node, Card c) {
        if (node == null) return new Node(c);
        int cmp = compareCards(c, node.card);
        if (cmp < 0) {
            node.left = insertNode(node.left, c);
        } else if (cmp > 0) {
            node.right = insertNode(node.right, c);
        }
        // no else needed since times are distinct always
        updateHeight(node);
        return balance(node);
    }

    private Node deleteNode(Node node, Card c) {
        if (node == null) return null;

        int cmp = compareCards(c, node.card);
        if (cmp < 0) {
            node.left = deleteNode(node.left, c);
        } else if (cmp > 0) {
            node.right = deleteNode(node.right, c);
        } else {
            // found node to delete
            if (node.left == null || node.right == null) {
                Node tmp = (node.left != null) ? node.left : node.right;
                node = tmp;
            } else {
                Node successor = minValueNode(node.right);
                node.card = successor.card;
                node.right = deleteNode(node.right, successor.card);
            }
        }

        if (node == null) return null;

        updateHeight(node);
        return balance(node);
    }

    private Node minValueNode(Node node) {
        Node cur = node;
        while (cur.left != null) cur = cur.left;
        return cur;
    }

    private Node rotateRight(Node y) {
        Node x = y.left;
        Node T2 = x.right;
        x.right = y;
        y.left = T2;
        updateHeight(y);
        updateHeight(x);
        return x;
    }

    private Node rotateLeft(Node x) {
        Node y = x.right;
        Node T2 = y.left;
        y.left = x;
        x.right = T2;
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    private int getHeight(Node n) {
        return n == null ? 0 : n.height;
    }

    private void updateHeight(Node n) {
        n.height = 1 + Math.max(getHeight(n.left), getHeight(n.right));
    }

    private int getBalance(Node n) {
        return n == null ? 0 : getHeight(n.left) - getHeight(n.right);
    }

    private Node balance(Node node) {
        int balance = getBalance(node);

        // left heavy
        if (balance > 1) {
            if (getBalance(node.left) < 0) {
                node.left = rotateLeft(node.left);
            }
            return rotateRight(node);
        }

        // right heavy
        if (balance < -1) {
            if (getBalance(node.right) > 0) {
                node.right = rotateRight(node.right);
            }
            return rotateLeft(node);
        }

        return node;
    }

    // comparison of cards, first by health, then by time
    private int compareCards(Card a, Card b) {
        if (a.health != b.health) return Integer.compare(a.health, b.health);
        return Long.compare(a.timeInserted, b.timeInserted);
    }

    public int getMaxHealth() {
        if (root == null) return Integer.MIN_VALUE;
        Node cur = root;
        while (cur.right != null) cur = cur.right;
        return cur.card.health;
    }

    public boolean isEmpty() {
        return root == null;
    }

    // for debugging
    public void traverse(Node node){
        if(node == null) return;
        traverse(node.left);
        System.out.println(node.card.id + " " + node.card.health + " " + node.card.timeInserted + " " + node.card.baseHealth + " " + node.card.baseAttack);
        traverse(node.right);
    }
}
