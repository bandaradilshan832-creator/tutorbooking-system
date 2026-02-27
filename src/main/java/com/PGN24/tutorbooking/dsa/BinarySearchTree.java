package com.PGN24.tutorbooking.dsa;

import com.PGN24.tutorbooking.model.Tutor;
import java.util.ArrayList;
import java.util.List;
import java.util.Comparator;

public class BinarySearchTree {
    private BSTNode root;
    private final Comparator<Tutor> comparator;


    public BinarySearchTree(Comparator<Tutor> comparator) {
        this.root = null;
        if (comparator == null) {
            throw new IllegalArgumentException("Comparator cannot be null for BinarySearchTree");
        }
        this.comparator = comparator;
    }


    public void insert(Tutor tutor) {
        if (tutor == null) {
            return;
        }
        this.root = insertRecursive(this.root, tutor);
    }

    private BSTNode insertRecursive(BSTNode current, Tutor tutor) {
        if (current == null) {
            return new BSTNode(tutor);
        }

        int compareResult = comparator.compare(tutor, current.data);

        if (compareResult < 0) {
            current.left = insertRecursive(current.left, tutor);
        } else if (compareResult > 0) {
            current.right = insertRecursive(current.right, tutor);
        }
        return current;
    }

    public Tutor search(Tutor tutorToFind) {
        if (tutorToFind == null) {
            return null;
        }
        return searchRecursive(this.root, tutorToFind);
    }



    private Tutor searchRecursive(BSTNode current, Tutor tutorToFind) {
        if (current == null) {
            return null;
        }

        int compareResult = comparator.compare(tutorToFind, current.data);

        if (compareResult == 0) {
            return current.data;
        } else if (compareResult < 0) {
            return searchRecursive(current.left, tutorToFind);
        } else {
            return searchRecursive(current.right, tutorToFind);
        }
    }

    public List<Tutor> getInOrderTraversal() {
        List<Tutor> result = new ArrayList<>();
        inOrderRecursive(this.root, result);
        return result;
    }

    private void inOrderRecursive(BSTNode node, List<Tutor> resultList) {
        if (node != null) {
            inOrderRecursive(node.left, resultList);
            resultList.add(node.data);
            inOrderRecursive(node.right, resultList);
        }
    }

    public void delete(Tutor tutorToDelete) {
        if (tutorToDelete == null) {
            return;
        }
        this.root = deleteRecursive(this.root, tutorToDelete);
    }

    private BSTNode deleteRecursive(BSTNode current, Tutor tutorToDelete) {
        if (current == null) {
            return null;
        }

        int compareResult = comparator.compare(tutorToDelete, current.data);

        if (compareResult < 0) {
            current.left = deleteRecursive(current.left, tutorToDelete);
        } else if (compareResult > 0) {
            current.right = deleteRecursive(current.right, tutorToDelete);
        } else {

            if (current.left == null) {
                return current.right;
            } else if (current.right == null) {
                return current.left;
            }

            current.data = findMinValue(current.right);

            current.right = deleteRecursive(current.right, current.data);
        }
        return current;
    }

    private Tutor findMinValue(BSTNode node) {
        Tutor minValue = node.data;
        while (node.left != null) {
            minValue = node.left.data;
            node = node.left;
        }
        return minValue;
    }

    public void clear() {
        this.root = null;

    }

    public boolean isEmpty() {
        return this.root == null;
    }
}
