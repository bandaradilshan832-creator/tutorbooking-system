package com.PGN24.tutorbooking.dsa;

import com.PGN24.tutorbooking.model.Tutor;

class BSTNode {
    Tutor data;
    BSTNode left;
    BSTNode right;

    public BSTNode(Tutor tutor) {
        this.data = tutor;
        this.left = null;
        this.right = null;
    }

    public Tutor getData() {
        return data;
    }

    public BSTNode getLeft() {
        return left;
    }

    public BSTNode getRight() {
        return right;
    }

    public void setData(Tutor data) {
        this.data = data;
    }

    public void setLeft(BSTNode left) {
        this.left = left;
    }

    public void setRight(BSTNode right) {
        this.right = right;
    }
}