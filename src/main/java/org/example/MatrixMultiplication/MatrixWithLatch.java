package org.example.MatrixMultiplication;

import java.util.concurrent.CountDownLatch;

public class MatrixWithLatch {
    private final int[][] A, B, C;
    private final CountDownLatch latch;

    public MatrixWithLatch(int[][] A, int[][] B) {
        this.A = A;
        this.B = B;
        this.C = new int[A.length][B[0].length];
        this.latch = new CountDownLatch(A.length); // one task per row
    }

    public void multiply() throws InterruptedException {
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
                latch.countDown(); // finished one row
            }).start();
        }

        // Main waits for all workers
        latch.await();

        // Now print result
        System.out.println("Result Matrix:");
        for (int[] row : C) {
            for (int val : row) System.out.print(val + " ");
            System.out.println();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        int[][] A = {{1, 2}, {3, 4}};
        int[][] B = {{5, 6}, {7, 8}};
        new MatrixWithLatch(A, B).multiply();
    }
}
