import java.util.*;

public class RedBlackTreeApp {

    enum Color { RED, BLACK }

    static class RedBlackTree {
        static class Node {
            int key;
            Color color;
            Node left, right, parent;

            Node(int key, Color color) {
                this.key = key;
                this.color = color;
            }
        }

        private final Node NIL = new Node(0, Color.BLACK);
        private Node root = NIL;

        public RedBlackTree() {
            NIL.left = NIL.right = NIL.parent = NIL;
        }

        public Node getRoot() {
            return root;
        }

        public boolean contains(int key) {
            return searchNode(key) != NIL;
        }

        private Node searchNode(int key) {
            Node cur = root;
            while (cur != NIL) {
                if (key == cur.key) return cur;
                cur = (key < cur.key) ? cur.left : cur.right;
            }
            return NIL;
        }

        public void insert(int key) {
            Node z = new Node(key, Color.RED);
            z.left = z.right = z.parent = NIL;

            Node y = NIL;
            Node x = root;

            while (x != NIL) {
                y = x;
                if (z.key < x.key) x = x.left;
                else if (z.key > x.key) x = x.right;
                else return; // дубль: ігноруємо
            }

            z.parent = y;
            if (y == NIL) root = z;
            else if (z.key < y.key) y.left = z;
            else y.right = z;

            insertFixup(z);
        }

        private void insertFixup(Node z) {
            while (z.parent.color == Color.RED) {
                if (z.parent == z.parent.parent.left) {
                    Node y = z.parent.parent.right; // дядько
                    if (y.color == Color.RED) {
                        // Case 1
                        z.parent.color = Color.BLACK;
                        y.color = Color.BLACK;
                        z.parent.parent.color = Color.RED;
                        z = z.parent.parent;
                    } else {
                        if (z == z.parent.right) {
                            // Case 2
                            z = z.parent;
                            leftRotate(z);
                        }
                        // Case 3
                        z.parent.color = Color.BLACK;
                        z.parent.parent.color = Color.RED;
                        rightRotate(z.parent.parent);
                    }
                } else {
                    // дзеркальний випадок
                    Node y = z.parent.parent.left;
                    if (y.color == Color.RED) {
                        z.parent.color = Color.BLACK;
                        y.color = Color.BLACK;
                        z.parent.parent.color = Color.RED;
                        z = z.parent.parent;
                    } else {
                        if (z == z.parent.left) {
                            z = z.parent;
                            rightRotate(z);
                        }
                        z.parent.color = Color.BLACK;
                        z.parent.parent.color = Color.RED;
                        leftRotate(z.parent.parent);
                    }
                }
            }
            root.color = Color.BLACK;
        }

        private void leftRotate(Node x) {
            Node y = x.right;
            x.right = y.left;
            if (y.left != NIL) y.left.parent = x;

            y.parent = x.parent;
            if (x.parent == NIL) root = y;
            else if (x == x.parent.left) x.parent.left = y;
            else x.parent.right = y;

            y.left = x;
            x.parent = y;
        }

        private void rightRotate(Node x) {
            Node y = x.left;
            x.left = y.right;
            if (y.right != NIL) y.right.parent = x;

            y.parent = x.parent;
            if (x.parent == NIL) root = y;
            else if (x == x.parent.right) x.parent.right = y;
            else x.parent.left = y;

            y.right = x;
            x.parent = y;
        }

        public boolean delete(int key) {
            Node z = searchNode(key);
            if (z == NIL) return false;

            Node y = z;
            Color yOriginalColor = y.color;
            Node x;

            if (z.left == NIL) {
                x = z.right;
                transplant(z, z.right);
            } else if (z.right == NIL) {
                x = z.left;
                transplant(z, z.left);
            } else {
                y = minimum(z.right);
                yOriginalColor = y.color;
                x = y.right;
                if (y.parent == z) {
                    x.parent = y;
                } else {
                    transplant(y, y.right);
                    y.right = z.right;
                    y.right.parent = y;
                }
                transplant(z, y);
                y.left = z.left;
                y.left.parent = y;
                y.color = z.color;
            }

            if (yOriginalColor == Color.BLACK) {
                deleteFixup(x);
            }
            return true;
        }

        private void deleteFixup(Node x) {
            while (x != root && x.color == Color.BLACK) {
                if (x == x.parent.left) {
                    Node w = x.parent.right;
                    if (w.color == Color.RED) {
                        w.color = Color.BLACK;
                        x.parent.color = Color.RED;
                        leftRotate(x.parent);
                        w = x.parent.right;
                    }
                    if (w.left.color == Color.BLACK && w.right.color == Color.BLACK) {
                        w.color = Color.RED;
                        x = x.parent;
                    } else {
                        if (w.right.color == Color.BLACK) {
                            w.left.color = Color.BLACK;
                            w.color = Color.RED;
                            rightRotate(w);
                            w = x.parent.right;
                        }
                        w.color = x.parent.color;
                        x.parent.color = Color.BLACK;
                        w.right.color = Color.BLACK;
                        leftRotate(x.parent);
                        x = root;
                    }
                } else {
                    Node w = x.parent.left;
                    if (w.color == Color.RED) {
                        w.color = Color.BLACK;
                        x.parent.color = Color.RED;
                        rightRotate(x.parent);
                        w = x.parent.left;
                    }
                    if (w.left.color == Color.BLACK && w.right.color == Color.BLACK) {
                        w.color = Color.RED;
                        x = x.parent;
                    } else {
                        if (w.left.color == Color.BLACK) {
                            w.right.color = Color.BLACK;
                            w.color = Color.RED;
                            leftRotate(w);
                            w = x.parent.left;
                        }
                        w.color = x.parent.color;
                        x.parent.color = Color.BLACK;
                        w.left.color = Color.BLACK;
                        rightRotate(x.parent);
                        x = root;
                    }
                }
            }
            x.color = Color.BLACK;
        }

        private void transplant(Node u, Node v) {
            if (u.parent == NIL) root = v;
            else if (u == u.parent.left) u.parent.left = v;
            else u.parent.right = v;
            v.parent = u.parent;
        }

        private Node minimum(Node x) {
            while (x.left != NIL) x = x.left;
            return x;
        }

        public List<Integer> inorder() {
            List<Integer> res = new ArrayList<>();
            inorder(root, res);
            return res;
        }

        private void inorder(Node n, List<Integer> res) {
            if (n == NIL) return;
            inorder(n.left, res);
            res.add(n.key);
            inorder(n.right, res);
        }

        // Відображення дерева "боком", як у прикладі
        public void printTree() {
            if (root == NIL) {
                System.out.println("(дерево порожнє)");
                return;
            }
            printSubtree(root, "", true);
        }

        private void printSubtree(Node node, String prefix, boolean isTail) {
            if (node == NIL) return;

            if (node.right != NIL) {
                printSubtree(node.right, prefix + (isTail ? "│   " : "    "), false);
            }

            System.out.println(prefix + (isTail ? "└── " : "┌── ")
                    + node.key + "(" + (node.color == Color.RED ? "R" : "B") + ")");

            if (node.left != NIL) {
                printSubtree(node.left, prefix + (isTail ? "    " : "│   "), true);
            }
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        RedBlackTree tree = new RedBlackTree();
        Random rnd = new Random();

        while (true) {
            System.out.println("\n=== Червоно-чорне дерево ===");
            System.out.println("1. Заповнити дерево випадковими числами (у довільному порядку)");
            System.out.println("2. Заповнити дерево числами з впорядкованого масиву");
            System.out.println("3. Додати число з клавіатури");
            System.out.println("4. Показати in-order обхід");
            System.out.println("5. Відобразити дерево");
            System.out.println("6. Видалити число (опційно)");
            System.out.println("0. Вихід");
            System.out.print("Ваш вибір: ");

            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1" -> {
                    int n = readInt(sc, "Скільки випадкових чисел створити та додати? ");
                    int bound = readInt(sc, "Верхня межа (наприклад 100): ");
                    int[] arr = new int[n];
                    for (int i = 0; i < n; i++) arr[i] = rnd.nextInt(Math.max(bound, 1));
                    System.out.println("Порядок вставки: " + Arrays.toString(arr));
                    for (int x : arr) tree.insert(x);
                    System.out.println("Готово.");
                }
                case "2" -> {
                    int n = readInt(sc, "Скільки випадкових чисел створити? ");
                    int bound = readInt(sc, "Верхня межа (наприклад 100): ");
                    int[] arr = new int[n];
                    for (int i = 0; i < n; i++) arr[i] = rnd.nextInt(Math.max(bound, 1));
                    Arrays.sort(arr);
                    System.out.println("Впорядкований масив (порядок вставки): " + Arrays.toString(arr));
                    for (int x : arr) tree.insert(x);
                    System.out.println("Готово.");
                }
                case "3" -> {
                    int x = readInt(sc, "Введіть число: ");
                    tree.insert(x);
                    System.out.println("Додано (або проігноровано, якщо дубль).");
                }
                case "4" -> {
                    List<Integer> in = tree.inorder();
                    System.out.println("In-order: " + in);
                }
                case "5" -> {
                    System.out.println("Дерево (R - червоне, B - чорне):");
                    tree.printTree();
                }
                case "6" -> {
                    int x = readInt(sc, "Введіть число для видалення: ");
                    boolean ok = tree.delete(x);
                    System.out.println(ok ? "Видалено." : "Такого елемента немає.");
                }
                case "0" -> {
                    System.out.println("До побачення!");
                    return;
                }
                default -> System.out.println("Невірний пункт меню.");
            }
        }
    }

    private static int readInt(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("Введіть ціле число.");
            }
        }
    }
}
