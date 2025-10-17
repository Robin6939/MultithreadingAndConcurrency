package org.example.MatrixMultiplication;

import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;

public class MatrixWithBarrier {
    private final int[][] A, B, C;
    private final CyclicBarrier barrier;

    public MatrixWithBarrier(int[][] A, int[][] B) {
        this.A = A;
        this.B = B;
        this.C = new int[A.length][B[0].length];

        // Barrier with worker count, plus action to run once all arrive
        this.barrier = new CyclicBarrier(A.length, () -> {
            System.out.println("Result Matrix:");
            for (int[] row : C) {
                for (int val : row) System.out.print(val + " ");
                System.out.println();
            }
        });
    }

    public void multiply() {
        int m = A.length, n = A[0].length, p = B[0].length;

        for (int row = 0; row < m; row++) {
            final int r = row;
            new Thread(() -> {
                for (int j = 0; j < p; j++) {
                    int sum = 0;
                    for (int k = 0; k < n; k++) {
                        sum += A[r][k] * B[k][j];
                    }
                    C[r][j] = sum;
                }
                try {
                    barrier.await(); // wait at barrier
                } catch (InterruptedException | BrokenBarrierException e) {
                    e.printStackTrace();
                }
            }).start();
        }
    }

    public static void main(String[] args) {
        int[][] A = {{1, 2}, {3, 4}};
        int[][] B = {{5, 6}, {7, 8}};
        new MatrixWithBarrier(A, B).multiply();
    }
}
