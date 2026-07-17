/*
## 第 1 題：閏年判斷與當月天數 ★☆☆☆

不使用 `java.time`，自行實作兩個方法：

1. `boolean isLeapYear(int year)`：判斷閏年（能被 4 整除但不能被 100 整除，或能被 400 整除）。
2. `int daysInMonth(int year, int month)`：回傳該年該月的天數。

**輸入範例**

```
2024 2
1900 2
2026 7
```

**輸出範例**

```
2024 是閏年，2 月有 29 天
1900 不是閏年，2 月有 28 天
2026 不是閏年，7 月有 31 天
```
*/

import java.util.Scanner;

public class pra01 {

    public static boolean isLeapYear(int year) {
        return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0);
    }

    public static int daysInMonth(int year, int month) {
        switch (month) {
            case 1:
            case 3:
            case 5:
            case 7:
            case 8:
            case 10:
            case 12:
                return 31;
            case 4:
            case 6:
            case 9:
            case 11:
                return 30;
            case 2:
                return isLeapYear(year) ? 29 : 28;
            default:
                return 0; // 無效月份
        }
    }

    public static void main(String[] args) {
        System.out.println("請輸入年份");
        System.out.println("請輸入月份");
        Scanner sc = new Scanner(System.in);
        while (sc.hasNextInt()) {
            int year = sc.nextInt();
            int month = sc.nextInt();
            boolean leap = isLeapYear(year);
            int days = daysInMonth(year, month);
            System.out.printf("%d %s閏年，%d 月有 %d 天%n",
                    year, leap ? "是" : "不是", month, days);
        }
        sc.close();
    }
}
