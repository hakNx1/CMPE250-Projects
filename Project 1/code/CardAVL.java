// CardAVL (AVL keyed by attack)
// Each node stores:
//   - attackKey (int)
//   - CardSet cardList (all cards with that attackKey)
//   - maxHealthSubtree (int): maximum health among all cards in the subtree rooted here
//   - left, right, height
public class CardAVL {
    public static class Node {
        int attackKey;
        CardSet cardList; // cards with attack == attackKey
        int maxHealthSubtree;
        Node left, right;
        int height;

        Node(int attackKey, Card c) {
            this.attackKey = attackKey;
            this.cardList = new CardSet();
            this.cardList.insert(c);
            this.height = 1;
            // cardList.getMaxHealth() will be c.health
            this.maxHealthSubtree = this.cardList.getMaxHealth();
        }
    }

    public Node root;

    public void insert(Card c) {
        root = insertNode(root, c);
    }

    public void delete(Card c) {
        root = deleteCard(root, c);
    }

    private Node insertNode(Node node, Card c) {
        if (node == null) {
            return new Node(c.attack, c);
        }

        if (c.attack < node.attackKey) {
            node.left = insertNode(node.left, c);
        } else if (c.attack > node.attackKey) {
            node.right = insertNode(node.right, c);
        } else {
            // same attack key: insert into the node's CardSet
            node.cardList.insert(c);
            // update maxHealthSubtree because cardList changed
            node.maxHealthSubtree = computeMaxHealth(node);
            return node; // no structural change to AVL, so no balancing needed
        }

        updateHeightAndMax(node);
        return balance(node);
    }

    // deletes a single card from the tree
    private Node deleteCard(Node node, Card c) {
        if (node == null) return null;

        if (c.attack < node.attackKey) {
            node.left = deleteCard(node.left, c);
        } else if (c.attack > node.attackKey) {
            node.right = deleteCard(node.right, c);
        } else {
            // found node with matching attackKey
            node.cardList.delete(c);

            if (!node.cardList.isEmpty()) {
                // node still has some cards; just update and return
                updateHeightAndMax(node);
                return node;
            }

            // cardSet empty, so remove this node
            if (node.left == null || node.right == null) {
                node = (node.left != null) ? node.left : node.right;
            } else {
                // two children, replace with successor node
                Node successor = minValueNode(node.right);

                // copy entire successor to current node
                node.attackKey = successor.attackKey;
                node.cardList = successor.cardList;

                // remove successor node entirely
                node.right = deleteNode(node.right, successor.attackKey);
            }
        }

        if (node != null) {
            updateHeightAndMax(node);
            node = balance(node);
        }

        return node;
    }

    // deletes an entire node by attackKey (used when successor node needs to be removed)
    private Node deleteNode(Node node, int attackKey) {
        if (node == null) return null;

        if (attackKey < node.attackKey) {
            node.left = deleteNode(node.left, attackKey);
        } else if (attackKey > node.attackKey) {
            node.right = deleteNode(node.right, attackKey);
        } else {
            // found node, remove completely
            if (node.left == null || node.right == null) {
                node = (node.left != null) ? node.left : node.right;
            } else {
                Node successor = minValueNode(node.right);
                node.attackKey = successor.attackKey;
                node.cardList = successor.cardList;
                node.right = deleteNode(node.right, successor.attackKey);
            }
        }

        if (node != null) {
            updateHeightAndMax(node);
            node = balance(node);
        }

        return node;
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
        updateHeightAndMax(y);
        updateHeightAndMax(x);
        return x;
    }

    private Node rotateLeft(Node x) {
        Node y = x.right;
        Node T2 = y.left;
        y.left = x;
        x.right = T2;
        updateHeightAndMax(x);
        updateHeightAndMax(y);
        return y;
    }

    private int getHeight(Node n) {
        return n == null ? 0 : n.height;
    }

    private void updateHeightAndMax(Node n) {
        if (n == null) return;
        n.height = 1 + Math.max(getHeight(n.left), getHeight(n.right));
        n.maxHealthSubtree = computeMaxHealth(n);
    }

    private int computeMaxHealth(Node n) {
        if (n == null) return Integer.MIN_VALUE;

        int m = Integer.MIN_VALUE;

        // Node's own CardSet max health (only if not empty)
        if (n.cardList != null && !n.cardList.isEmpty()) {
            m = n.cardList.getMaxHealth();
        }

        // include left and right subtrees
        if (n.left != null) m = Math.max(m, n.left.maxHealthSubtree);
        if (n.right != null) m = Math.max(m, n.right.maxHealthSubtree);

        return m;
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

//    public int getGlobalMaxHealth() {
//        if (root == null) return Integer.MIN_VALUE;
//        return root.maxHealthSubtree;
//    }

    // helper function to search for first priority
    public Card getSmallestHealth(Node cur, int attack){
        // finds the node with the smallest health > attack in cur's subtree
        if (cur == null) return null;
        if(cur.maxHealthSubtree <= attack){
            return null; // no health value is big enough
        }
        if (cur.left == null) {
            if(cur.cardList.getMaxHealth() > attack){
                return cur.cardList.findFirstGE(attack + 1);
            }
            return getSmallestHealth(cur.right, attack);
        }
        int mxHealth = cur.left.maxHealthSubtree;
        if(mxHealth > attack){
            return getSmallestHealth(cur.left, attack);
        }
        if(cur.cardList.getMaxHealth() > attack){
            return cur.cardList.findFirstGE(attack + 1);
        }
        return getSmallestHealth(cur.right, attack);
    }

    // first priority search
    public Card firstSearch(Node cur, int attack, int health){
        // finds the card with smallest attack >= health and among those with smallest health
        if (cur == null) return null;
        if(cur.attackKey < health){
            // we can't kill
            return firstSearch(cur.right, attack, health);
        }
        // we can kill
        // get the best from right
        // get the best from left
        Card d = firstSearch(cur.left, attack, health);
        if(d != null){
            return d;
        }
        int mxHealth = cur.cardList.getMaxHealth();
        if(mxHealth > attack){
            return cur.cardList.findFirstGE(attack + 1);
        }
        // otherwise recurse to the right (only look for ones that can survive)
        return getSmallestHealth(cur.right, attack);
    }
    // second priority search
    public Card secondSearch(Node cur, int attack){
        if(cur == null) return null;
        if(cur.maxHealthSubtree <= attack){
            return null; // health not enough
        }
        if (cur.right == null) {
            if(cur.cardList.getMaxHealth() > attack){
                return cur.cardList.findFirstGE(attack + 1);
            }
            return secondSearch(cur.left, attack);
        }
        int rightMax = cur.right.maxHealthSubtree;
        if(rightMax > attack){
            // recurse
            return secondSearch(cur.right, attack);
        }
        if(cur.cardList.getMaxHealth() > attack){
            return cur.cardList.findFirstGE(attack + 1);
        }
        return secondSearch(cur.left, attack);
    }
    // third priority search
    public Card thirdSearch(Node cur, int health){
        if(cur == null) return null;
        if(cur.attackKey < health){
            return thirdSearch(cur.right, health);
        }
        Card c = thirdSearch(cur.left, health);
        if(c != null){
            return c;
        }
        return cur.cardList.findFirstGE(0);
    }
    // fourth priority search
    public Card fourthSearch(Node cur){
        if(cur == null) return null;
        while(cur.right != null){
            cur = cur.right;
        }
        return cur.cardList.findFirstGE(0); // return the one with minimal health
    }


    // for debugging: inorder traversal by attack (prints attack and node max health)
    public void debugInorder() {
        debugInorder(root);
    }
    private void debugInorder(Node n) {
        if (n == null) return;
        debugInorder(n.left);
        System.out.println("attack=" + n.attackKey + " maxHealthSubtree=" + n.maxHealthSubtree + " nodeMax=" + n.cardList.getMaxHealth());
        debugInorder(n.right);
    }
}
