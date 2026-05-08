package com.example.demo.utils;


import org.apache.commons.math3.linear.ArrayRealVector;
import org.apache.commons.math3.linear.RealVector;

public class SimilarityUtil {
    public static double cosineSimilarity(double[] vec1, double[] vec2) {
        if (vec1 == null || vec2 == null || vec1.length != vec2.length) return 0.0;
        RealVector v1 = new ArrayRealVector(vec1);
        RealVector v2 = new ArrayRealVector(vec2);
       double result=  v1.dotProduct(v2) / (v1.getNorm() * v2.getNorm());
        return result;
    }
}
