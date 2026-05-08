package com.example.demo.service;

public class ParetoHelperService {
    public static boolean dominates(double[] a, double[] b) {
        boolean betterInOne = false;

        for (int i = 0; i < a.length; i++) {
            if (a[i] < b[i]) return false;
            if (a[i] > b[i]) betterInOne = true;
        }
        return betterInOne;
    }
}
