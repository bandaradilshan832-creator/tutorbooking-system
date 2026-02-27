package com.PGN24.tutorbooking.dsa;

import com.PGN24.tutorbooking.model.Tutor;
import java.util.ArrayList;
import java.util.List;
import java.util.Comparator; // For polymorphism in comparison logic

public class MergeSort {

    public static void sort(List<Tutor> listToSort, Comparator<Tutor> comparator) {
        if (listToSort == null || listToSort.size() <= 1) {
            return;
        }
        if (comparator == null) {
            throw new IllegalArgumentException("Comparator cannot be null for MergeSort");
        }

        List<Tutor> tempList = new ArrayList<>(listToSort);
        mergeSortRecursive(tempList, 0, tempList.size() - 1, comparator);

        listToSort.clear();
        listToSort.addAll(tempList);
    }

    private static void mergeSortRecursive(List<Tutor> list, int left, int right, Comparator<Tutor> comparator) {
        if (left < right) {
            int middle = left + (right - left) / 2;

            mergeSortRecursive(list, left, middle, comparator);
            mergeSortRecursive(list, middle + 1, right, comparator);

            merge(list, left, middle, right, comparator);
        }
    }

    private static void merge(List<Tutor> list, int left, int middle, int right, Comparator<Tutor> comparator) {

        int n1 = middle - left + 1;
        int n2 = right - middle;

        List<Tutor> leftSublist = new ArrayList<>(n1);
        List<Tutor> rightSublist = new ArrayList<>(n2);

        for (int i = 0; i < n1; ++i) {
            leftSublist.add(list.get(left + i));
        }
        for (int j = 0; j < n2; ++j) {
            rightSublist.add(list.get(middle + 1 + j));
        }

        int i = 0;
        int j = 0;
        int k = left;
        while (i < n1 && j < n2) {

            if (comparator.compare(leftSublist.get(i), rightSublist.get(j)) <= 0) {
                list.set(k, leftSublist.get(i));
                i++;
            } else {
                list.set(k, rightSublist.get(j));
                j++;
            }
            k++;
        }

        while (i < n1) {
            list.set(k, leftSublist.get(i));
            i++;
            k++;
        }

        while (j < n2) {
            list.set(k, rightSublist.get(j));
            j++;
            k++;
        }
    }
}
