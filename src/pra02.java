import java.util.Arrays;
import java.util.Scanner;

public class pra02 {

    public static void insertionSort(int[] arr) {
        int n = arr.length;
        for (int i = 1; i < n; i++) {
            int key = arr[i];
            int j = i - 1;

            while (j >= 0 && arr[j] > key) {
                arr[j + 1 ] = arr[j];
                j--;
            }

            arr[j+1] = key;

            System.out.println("第 " + i + " 輪: " + Arrays.toString(arr));
        }
    }
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        String input = scanner.nextLine().trim();
        String[] parts = input.split("\\s+");
        int[] arr = new int[parts.length];
        
        for (int i = 0; i < parts.length; i++) {
            arr[i] = Integer.parseInt(parts[i]);
        }

        insertionSort(arr);

        System.out.println("排序完成: " + Arrays.toString(arr));

    }
}
