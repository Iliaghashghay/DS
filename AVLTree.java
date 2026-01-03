import java.util.LinkedList;
import java.util.Queue;
import java.util.*;

class AVLNode {
    int key;
    int height;
    AVLNode left;
    AVLNode right;

    AVLNode(int key) {
        this.key = key;
        this.height = 1; // ارتفاع اولیه برای نود جدید
        this.left = null;
        this.right = null;
    }
}

public class AVLTree {
    private AVLNode root;

    // سازنده
    public AVLTree() {
        root = null;
    }

    // گرفتن ارتفاع یک نود
    private int height(AVLNode node) {
        return (node == null) ? 0 : node.height;
    }

    // گرفتن فاکتور تعادل
    private int getBalance(AVLNode node) {
        return (node == null) ? 0 : height(node.left) - height(node.right);
    }

    // به‌روزرسانی ارتفاع
    private void updateHeight(AVLNode node) {
        if (node != null) {
            node.height = 1 + Math.max(height(node.left), height(node.right));
        }
    }

    // چرخش به راست
    private AVLNode rightRotate(AVLNode y) {
        AVLNode x = y.left;
        AVLNode T2 = x.right;

        // انجام چرخش
        x.right = y;
        y.left = T2;

        // به‌روزرسانی ارتفاع‌ها
        updateHeight(y);
        updateHeight(x);

        return x; // ریشه جدید
    }

    // چرخش به چپ
    private AVLNode leftRotate(AVLNode x) {
        AVLNode y = x.right;
        AVLNode T2 = y.left;

        // انجام چرخش
        y.left = x;
        x.right = T2;

        // به‌روزرسانی ارتفاع‌ها
        updateHeight(x);
        updateHeight(y);

        return y; // ریشه جدید
    }

    // درج یک کلید
    public void insert(int key) {
        root = insert(root, key);
    }

    private AVLNode insert(AVLNode node, int key) {
        // 1. درج معمولی BST
        if (node == null) {
            return new AVLNode(key);
        }

        if (key < node.key) {
            node.left = insert(node.left, key);
        } else if (key > node.key) {
            node.right = insert(node.right, key);
        } else {
            return node; // کلید تکراری مجاز نیست
        }

        // 2. به‌روزرسانی ارتفاع این نود والد
        updateHeight(node);

        // 3. گرفتن فاکتور تعادل
        int balance = getBalance(node);

        // 4. اگر نامتعادل شد، ۴ حالت داریم

        // حالت چپ-چپ
        if (balance > 1 && key < node.left.key) {
            return rightRotate(node);
        }

        // حالت راست-راست
        if (balance < -1 && key > node.right.key) {
            return leftRotate(node);
        }

        // حالت چپ-راست
        if (balance > 1 && key > node.left.key) {
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }

        // حالت راست-چپ
        if (balance < -1 && key < node.right.key) {
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }

        return node; // بازگرداندن نود بدون تغییر
    }

    // حذف یک کلید
    public void delete(int key) {
        root = delete(root, key);
    }

    private AVLNode delete(AVLNode root, int key) {
        // 1. حذف استاندارد BST
        if (root == null) {
            return root;
        }

        if (key < root.key) {
            root.left = delete(root.left, key);
        } else if (key > root.key) {
            root.right = delete(root.right, key);
        } else {
            // نود با یک فرزند یا بدون فرزند
            if (root.left == null || root.right == null) {
                AVLNode temp = (root.left != null) ? root.left : root.right;

                // حالت بدون فرزند
                if (temp == null) {
                    temp = root;
                    root = null;
                } else { // حالت یک فرزند
                    root = temp; // کپی کردن محتوا
                }
            } else {
                // نود با دو فرزند
                AVLNode temp = minValueNode(root.right);
                root.key = temp.key;
                root.right = delete(root.right, temp.key);
            }
        }

        // اگر درخت فقط یک نود داشت
        if (root == null) {
            return root;
        }

        // 2. به‌روزرسانی ارتفاع
        updateHeight(root);

        // 3. گرفتن فاکتور تعادل
        int balance = getBalance(root);

        // 4. متعادل‌سازی اگر نیاز بود

        // حالت چپ-چپ
        if (balance > 1 && getBalance(root.left) >= 0) {
            return rightRotate(root);
        }

        // حالت چپ-راست
        if (balance > 1 && getBalance(root.left) < 0) {
            root.left = leftRotate(root.left);
            return rightRotate(root);
        }

        // حالت راست-راست
        if (balance < -1 && getBalance(root.right) <= 0) {
            return leftRotate(root);
        }

        // حالت راست-چپ
        if (balance < -1 && getBalance(root.right) > 0) {
            root.right = rightRotate(root.right);
            return leftRotate(root);
        }

        return root;
    }

    // یافتن نود با کمترین مقدار
    private AVLNode minValueNode(AVLNode node) {
        AVLNode current = node;
        while (current.left != null) {
            current = current.left;
        }
        return current;
    }

    // جستجوی یک کلید
    public boolean search(int key) {
        return search(root, key);
    }

    private boolean search(AVLNode node, int key) {
        if (node == null) {
            return false;
        }

        if (key == node.key) {
            return true;
        } else if (key < node.key) {
            return search(node.left, key);
        } else {
            return search(node.right, key);
        }
    }

    // پیمایش inorder (چاپ به ترتیب صعودی)
    public void inorder() {
        inorder(root);
        System.out.println();
    }

    private void inorder(AVLNode node) {
        if (node != null) {
            inorder(node.left);
            System.out.print(node.key + " ");
            inorder(node.right);
        }
    }

    // پیمایش preorder
    public void preorder() {
        preorder(root);
        System.out.println();
    }

    private void preorder(AVLNode node) {
        if (node != null) {
            System.out.print(node.key + " ");
            preorder(node.left);
            preorder(node.right);
        }
    }

    // پیمایش postorder
    public void postorder() {
        postorder(root);
        System.out.println();
    }

    private void postorder(AVLNode node) {
        if (node != null) {
            postorder(node.left);
            postorder(node.right);
            System.out.print(node.key + " ");
        }
    }

    // پیمایش سطحی (BFS)
    public void levelOrder() {
        if (root == null) {
            System.out.println("درخت خالی است");
            return;
        }

        Queue<AVLNode> queue = new LinkedList<>();
        queue.add(root);

        while (!queue.isEmpty()) {
            int levelSize = queue.size();

            for (int i = 0; i < levelSize; i++) {
                AVLNode current = queue.poll();
                System.out.print(current.key + "(h=" + current.height + ") ");

                if (current.left != null) {
                    queue.add(current.left);
                }
                if (current.right != null) {
                    queue.add(current.right);
                }
            }
            System.out.println();
        }
    }

    // گرفتن ارتفاع درخت
    public int getTreeHeight() {
        return height(root);
    }

    // بررسی اینکه درخت متعادل است یا نه
    public boolean isBalanced() {
        return isBalanced(root);
    }

    private boolean isBalanced(AVLNode node) {
        if (node == null) {
            return true;
        }

        int balance = getBalance(node);
        return Math.abs(balance) <= 1 &&
                isBalanced(node.left) &&
                isBalanced(node.right);
    }

    // شمارش تعداد نودها
    public int countNodes() {
        return countNodes(root);
    }

    private int countNodes(AVLNode node) {
        if (node == null) {
            return 0;
        }
        return 1 + countNodes(node.left) + countNodes(node.right);
    }

    // یافتن کمترین مقدار
    public int findMin() {
        if (root == null) {
            throw new NoSuchElementException("درخت خالی است");
        }
        return findMin(root).key;
    }

    private AVLNode findMin(AVLNode node) {
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }

    // یافتن بیشترین مقدار
    public int findMax() {
        if (root == null) {
            throw new NoSuchElementException("درخت خالی است");
        }
        return findMax(root).key;
    }

    private AVLNode findMax(AVLNode node) {
        while (node.right != null) {
            node = node.right;
        }
        return node;
    }

    // پاک کردن درخت
    public void clear() {
        root = null;
    }

    // بررسی خالی بودن درخت
    public boolean isEmpty() {
        return root == null;
    }

    // تابع کمکی برای چاپ درخت به صورت گرافیکی
    public void printTree() {
        printTree(root, "", true);
    }

    private void printTree(AVLNode node, String indent, boolean last) {
        if (node != null) {
            System.out.print(indent);
            if (last) {
                System.out.print("R----");
                indent += "     ";
            } else {
                System.out.print("L----");
                indent += "|    ";
            }
            System.out.println(node.key + "(h=" + node.height + ")");
            printTree(node.left, indent, false);
            printTree(node.right, indent, true);
        }
    }

    // تابع main برای تست
    public static void main(String[] args) {
        AVLTree tree = new AVLTree();

        System.out.println("=== درج مقادیر در درخت AVL ===");
        int[] values = {10, 20, 30, 40, 50, 25};
        for (int value : values) {
            System.out.println("درج مقدار: " + value);
            tree.insert(value);
        }

        System.out.println("\n=== پیمایش inorder ===");
        tree.inorder();

        System.out.println("\n=== پیمایش سطحی ===");
        tree.levelOrder();

        System.out.println("\n=== چاپ درخت به صورت گرافیکی ===");
        tree.printTree();

        System.out.println("\n=== اطلاعات درخت ===");
        System.out.println("ارتفاع درخت: " + tree.getTreeHeight());
        System.out.println("تعداد نودها: " + tree.countNodes());
        System.out.println("کمترین مقدار: " + tree.findMin());
        System.out.println("بیشترین مقدار: " + tree.findMax());
        System.out.println("آیا درخت متعادل است؟ " + tree.isBalanced());

        System.out.println("\n=== عملیات جستجو ===");
        System.out.println("جستجوی 25: " + tree.search(25));
        System.out.println("جستجوی 100: " + tree.search(100));

        System.out.println("\n=== حذف مقدار 40 ===");
        tree.delete(40);
        System.out.println("پیمایش inorder پس از حذف:");
        tree.inorder();

        System.out.println("\n=== پیمایش preorder ===");
        tree.preorder();

        System.out.println("\n=== پیمایش postorder ===");
        tree.postorder();

        System.out.println("\n=== بررسی خالی بودن ===");
        System.out.println("آیا درخت خالی است؟ " + tree.isEmpty());

        System.out.println("\n=== پاک کردن درخت ===");
        tree.clear();
        System.out.println("آیا درخت خالی است؟ " + tree.isEmpty());
    }
}
