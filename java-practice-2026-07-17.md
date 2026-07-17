# 每日 Java 練習題 — 2026-07-17

> 今日主題輪換重點：**日期時間 API（java.time）× 檔案 I/O 與文字解析 × 經典排序實作 × Optional／不可變設計 × 同步工具（ReentrantLock／CountDownLatch／AtomicInteger）× Builder／模板方法模式 × BFS 圖論**。
> 有別於 7/8（鏈結串列、樹、DP 日）、7/9（字串處理、二分搜尋、滑動視窗日）、7/15（集合框架、泛型、wait/notify 日）與 7/16（遞迴、二維陣列、record/enum、CompletableFuture 日），
> 今天聚焦「時間處理、I/O、不可變物件與 Lock 系列並行工具」。共 20 題。

## 目錄

### 初級（7 題）

| 題號 | 題目 | 主要知識點 |
|------|------|-----------|
| 1 | 閏年判斷與當月天數 | 條件判斷、方法拆分 |
| 2 | 插入排序（含過程輸出） | 排序演算法、陣列 |
| 3 | CSV 成績單解析 | `split`、字串轉數字、平均 |
| 4 | 攝氏華氏對照表 | 迴圈、`printf` 格式化 |
| 5 | 數字轉中文金額（0～9999） | 查表陣列、整除取餘 |
| 6 | 選擇排序找第 k 小 | 排序、部分選擇 |
| 7 | 凱撒加密與解密 | char 運算、模運算 |

### 中級（8 題）

| 題號 | 題目 | 主要知識點 |
|------|------|-----------|
| 8 | java.time 三連發：年齡・生日倒數・工作日 | `LocalDate`、`Period`、`ChronoUnit` |
| 9 | 不可變 Money 類別 | 不可變設計、`BigDecimal` |
| 10 | Optional 查詢鏈 | `Optional` 的 `map`/`flatMap`/`orElse` |
| 11 | 文字檔單字統計 | `BufferedReader`、try-with-resources |
| 12 | 泛型二元搜尋樹 | 泛型、遞迴插入、中序走訪 |
| 13 | TreeMap 成績排行榜 | `TreeMap`、`headMap`/`floorEntry` |
| 14 | 函式介面事件系統 | 自訂 functional interface、lambda |
| 15 | 撲克牌洗牌發牌 | enum、`Collections.shuffle`、`subList` |

### 進階（5 題）

| 題號 | 題目 | 主要知識點 |
|------|------|-----------|
| 16 | CountDownLatch 平行字數統計 | `CountDownLatch`、`AtomicInteger` |
| 17 | ReentrantLock 有界緩衝區 | `Lock`、`Condition`、await/signal |
| 18 | Stream 綜合統計（reduce・joining・teeing） | Stream API 進階收集器 |
| 19 | Builder + 模板方法：報表產生器 | Builder 模式、Template Method 模式 |
| 20 | 迷宮最短路徑（BFS） | 圖論、佇列、路徑回溯 |

---

# 初級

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

### 參考解答

```java
import java.util.Scanner;

public class P01LeapYear {

    static boolean isLeapYear(int year) {
        return (year % 4 == 0 && year % 100 != 0) || year % 400 == 0;
    }

    static int daysInMonth(int year, int month) {
        switch (month) {
            case 1: case 3: case 5: case 7: case 8: case 10: case 12:
                return 31;
            case 4: case 6: case 9: case 11:
                return 30;
            case 2:
                return isLeapYear(year) ? 29 : 28;
            default:
                throw new IllegalArgumentException("月份必須為 1~12：" + month);
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        while (sc.hasNextInt()) {
            int year = sc.nextInt();
            int month = sc.nextInt();
            System.out.printf("%d %s閏年，%d 月有 %d 天%n",
                    year, isLeapYear(year) ? "是" : "不是",
                    month, daysInMonth(year, month));
        }
    }
}
```

**說明**

- 閏年規則的關鍵是「世紀年」例外：1900 能被 4 整除，但因為能被 100 整除又不能被 400 整除，所以不是閏年。
- `daysInMonth` 用 `switch` 落穿（fall-through）把同天數的月份合併，比 12 個 `if` 乾淨。
- 非法月份丟 `IllegalArgumentException` 是防禦性程式設計的基本功：及早失敗，錯誤訊息帶上參數值。

---

## 第 2 題：插入排序（含過程輸出） ★☆☆☆

實作插入排序，將整數陣列由小到大排序，並在**每一輪插入完成後**印出當前陣列狀態，讓你能觀察排序過程。

**輸入範例**

```
5 2 9 1 7
```

**輸出範例**

```
第 1 輪: [2, 5, 9, 1, 7]
第 2 輪: [2, 5, 9, 1, 7]
第 3 輪: [1, 2, 5, 9, 7]
第 4 輪: [1, 2, 5, 7, 9]
排序完成: [1, 2, 5, 7, 9]
```

### 參考解答

```java
import java.util.Arrays;

public class P02InsertionSort {

    static void insertionSort(int[] arr) {
        for (int i = 1; i < arr.length; i++) {
            int key = arr[i];   // 待插入的元素
            int j = i - 1;
            // 從已排序區間右端往左找插入位置，邊找邊右移
            while (j >= 0 && arr[j] > key) {
                arr[j + 1] = arr[j];
                j--;
            }
            arr[j + 1] = key;
            System.out.printf("第 %d 輪: %s%n", i, Arrays.toString(arr));
        }
    }

    public static void main(String[] args) {
        int[] data = {5, 2, 9, 1, 7};
        insertionSort(data);
        System.out.println("排序完成: " + Arrays.toString(data));
    }
}
```

**說明**

- 插入排序的核心比喻是「理撲克牌」：左手已排序，每次從右邊抓一張插到正確位置。
- 內層 `while` 做的是「右移騰位」而不是兩兩交換，比交換版少一半賦值。
- 時間複雜度最壞 O(n²)、最好（幾乎已排序）O(n)，因此常被用在小陣列或近乎有序的資料——JDK 的 `Arrays.sort` 對小區間就會切換成插入排序。

---

## 第 3 題：CSV 成績單解析 ★☆☆☆

給定多行 CSV 格式的成績字串（姓名,國文,英文,數學），解析後印出每人的總分與平均（平均取到小數一位），最後印出全班平均。

**輸入範例**

```
小明,80,92,75
小華,66,88,90
小美,95,70,85
```

**輸出範例**

```
小明 總分=247 平均=82.3
小華 總分=244 平均=81.3
小美 總分=250 平均=83.3
全班平均=82.3
```

### 參考解答

```java
public class P03CsvParse {

    public static void main(String[] args) {
        String[] lines = {
                "小明,80,92,75",
                "小華,66,88,90",
                "小美,95,70,85"
        };

        int grandTotal = 0;
        int subjectCount = 0;

        for (String line : lines) {
            String[] parts = line.split(",");
            String name = parts[0];
            int total = 0;
            for (int i = 1; i < parts.length; i++) {
                total += Integer.parseInt(parts[i].trim());
            }
            int subjects = parts.length - 1;
            grandTotal += total;
            subjectCount += subjects;
            System.out.printf("%s 總分=%d 平均=%.1f%n",
                    name, total, (double) total / subjects);
        }
        System.out.printf("全班平均=%.1f%n", (double) grandTotal / subjectCount);
    }
}
```

**說明**

- `split(",")` 把一行切成欄位；`trim()` 防止欄位帶空白造成 `NumberFormatException`。
- 計算平均前把 `total` 轉成 `double`，避免整數除法直接截斷小數。
- 這種「一行一筆、逗號分欄」的解析是處理報表匯入最常見的模式，實務上還要考慮欄位缺漏與引號包裹（那就是第 11 題檔案版的延伸）。

---

## 第 4 題：攝氏華氏對照表 ★☆☆☆

印出攝氏 -20 到 40 度（間隔 10 度）的華氏對照表，公式 `F = C × 9 / 5 + 32`。要求欄位靠右對齊、華氏取到小數一位。

**輸出範例**

```
 攝氏 |  華氏
------+------
  -20 |  -4.0
  -10 |  14.0
    0 |  32.0
   10 |  50.0
   20 |  68.0
   30 |  86.0
   40 | 104.0
```

### 參考解答

```java
public class P04TempTable {

    static double toFahrenheit(int celsius) {
        return celsius * 9.0 / 5.0 + 32;
    }

    public static void main(String[] args) {
        System.out.println(" 攝氏 |  華氏");
        System.out.println("------+------");
        for (int c = -20; c <= 40; c += 10) {
            System.out.printf("%5d | %5.1f%n", c, toFahrenheit(c));
        }
    }
}
```

**說明**

- 公式裡寫 `9.0 / 5.0` 而非 `9 / 5`：後者是整數除法等於 1，會算出錯誤結果——這是初學最常踩的坑。
- `%5d` 與 `%5.1f` 指定最小寬度 5，靠右對齊；表格輸出時固定寬度是對齊的關鍵。
- 把換算邏輯抽成 `toFahrenheit` 方法，即使只有一行也值得：命名即文件。

---

## 第 5 題：數字轉中文金額（0～9999） ★★☆☆

將 0～9999 的整數轉成中文大寫金額，規則：

- 數字用「零壹貳參肆伍陸柒捌玖」，單位用「仟佰拾」。
- 中間的 0 要唸「零」但不重複（1005 → 壹仟零伍）。
- 末尾的 0 不唸（1200 → 壹仟貳佰）。

**輸入/輸出範例**

```
0    → 零
7    → 柒
40   → 肆拾
1005 → 壹仟零伍
1200 → 壹仟貳佰
9999 → 玖仟玖佰玖拾玖
```

### 參考解答

```java
public class P05ChineseAmount {

    private static final char[] DIGITS = "零壹貳參肆伍陸柒捌玖".toCharArray();
    private static final String[] UNITS = {"仟", "佰", "拾", ""};

    static String toChinese(int n) {
        if (n < 0 || n > 9999) throw new IllegalArgumentException("僅支援 0~9999");
        if (n == 0) return "零";

        int[] d = { n / 1000, n / 100 % 10, n / 10 % 10, n % 10 };
        StringBuilder sb = new StringBuilder();
        boolean pendingZero = false; // 是否有待補的「零」
        boolean started = false;     // 是否已輸出過非零位

        for (int i = 0; i < 4; i++) {
            if (d[i] == 0) {
                if (started) pendingZero = true; // 只有前面有數字才需要考慮補零
            } else {
                if (pendingZero) {
                    sb.append('零');
                    pendingZero = false;
                }
                sb.append(DIGITS[d[i]]).append(UNITS[i]);
                started = true;
            }
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        int[] tests = {0, 7, 40, 1005, 1200, 9999};
        for (int t : tests) {
            System.out.printf("%d → %s%n", t, toChinese(t));
        }
    }
}
```

**說明**

- 先把四位數拆成千百十個位陣列，逐位處理，位權單位用查表對應。
- 「零」的規則用兩個旗標處理：`pendingZero` 表示遇到 0 先記著，等到後面真的出現非零位才補一個「零」——這樣自然做到「中間零只唸一次、末尾零不唸」。
- 這題是典型的「規則轉狀態機」練習：與其硬寫特例，不如想清楚狀態（已開始？欠零？）。

---

## 第 6 題：選擇排序找第 k 小 ★★☆☆

利用選擇排序「每輪選出最小值」的特性，實作 `int kthSmallest(int[] arr, int k)`：只做 k 輪選擇就能找出第 k 小的元素（1-based），不必排完整個陣列。不可修改原陣列（先複製）。

**輸入範例**

```
arr = [7, 2, 9, 4, 1, 8], k = 3
```

**輸出範例**

```
第 3 小的元素是 4
```

### 參考解答

```java
import java.util.Arrays;

public class P06KthSmallest {

    static int kthSmallest(int[] arr, int k) {
        if (k < 1 || k > arr.length)
            throw new IllegalArgumentException("k 超出範圍: " + k);

        int[] a = Arrays.copyOf(arr, arr.length); // 保護原陣列
        for (int i = 0; i < k; i++) {
            int minIdx = i;
            for (int j = i + 1; j < a.length; j++) {
                if (a[j] < a[minIdx]) minIdx = j;
            }
            int tmp = a[i]; a[i] = a[minIdx]; a[minIdx] = tmp;
        }
        return a[k - 1];
    }

    public static void main(String[] args) {
        int[] arr = {7, 2, 9, 4, 1, 8};
        System.out.println("第 3 小的元素是 " + kthSmallest(arr, 3));
        System.out.println("原陣列不變: " + Arrays.toString(arr));
    }
}
```

**說明**

- 選擇排序每輪把「未排序區的最小值」換到最前面，所以做 k 輪後，索引 `k-1` 的位置就是第 k 小——提前停止即可，複雜度 O(k·n)。
- `Arrays.copyOf` 複製一份再操作，是「方法不該有意外副作用」原則的實踐。
- 想更快可以研究快速選擇（QuickSelect，平均 O(n)）或用 `PriorityQueue`，這在 7/16 的 Top-K 題出現過，兩者可對照。

---

## 第 7 題：凱撒加密與解密 ★★☆☆

實作凱撒密碼：`encrypt(String s, int shift)` 將英文字母位移 shift 位（大小寫分開處理、其餘字元不變），`decrypt` 則還原。shift 可能為負或大於 26。

**輸入範例**

```
明文: Hello, World! 位移: 3
```

**輸出範例**

```
加密: Khoor, Zruog!
解密: Hello, World!
```

### 參考解答

```java
public class P07Caesar {

    static String encrypt(String s, int shift) {
        int k = ((shift % 26) + 26) % 26; // 正規化到 0~25，處理負數
        StringBuilder sb = new StringBuilder(s.length());
        for (char c : s.toCharArray()) {
            if (c >= 'a' && c <= 'z') {
                sb.append((char) ('a' + (c - 'a' + k) % 26));
            } else if (c >= 'A' && c <= 'Z') {
                sb.append((char) ('A' + (c - 'A' + k) % 26));
            } else {
                sb.append(c); // 非字母原樣保留
            }
        }
        return sb.toString();
    }

    static String decrypt(String s, int shift) {
        return encrypt(s, -shift); // 解密就是反向位移
    }

    public static void main(String[] args) {
        String plain = "Hello, World!";
        String cipher = encrypt(plain, 3);
        System.out.println("加密: " + cipher);
        System.out.println("解密: " + decrypt(cipher, 3));
    }
}
```

**說明**

- `((shift % 26) + 26) % 26` 是把任意整數（含負數）正規化到 0～25 的慣用寫法，因為 Java 的 `%` 對負數會回傳負值。
- 位移運算的關鍵是「先減基準字元、位移取模、再加回基準」，這樣字母永遠繞圈不會跑出範圍。
- `decrypt` 直接委派給 `encrypt(-shift)`，一行完成——找出對稱性能少寫一半程式。

---

# 中級

## 第 8 題：java.time 三連發：年齡・生日倒數・工作日 ★★★☆

使用 `java.time` 實作三個方法：

1. `int age(LocalDate birth, LocalDate today)`：計算實歲年齡。
2. `long daysToNextBirthday(LocalDate birth, LocalDate today)`：距離下一次生日還有幾天（今天生日回傳 0）。
3. `long workdaysBetween(LocalDate start, LocalDate end)`：兩日期間（含頭尾）的工作日數（排除週六日）。

**輸入範例**

```
birth = 1995-08-20, today = 2026-07-17
start = 2026-07-13(一), end = 2026-07-19(日)
```

**輸出範例**

```
年齡: 30 歲
距離下次生日: 34 天
工作日數: 5
```

### 參考解答

```java
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Period;
import java.time.temporal.ChronoUnit;

public class P08DateTime {

    static int age(LocalDate birth, LocalDate today) {
        return Period.between(birth, today).getYears();
    }

    static long daysToNextBirthday(LocalDate birth, LocalDate today) {
        LocalDate next = birth.withYear(today.getYear());
        if (next.isBefore(today)) {
            next = next.plusYears(1); // 今年生日已過，看明年
        }
        return ChronoUnit.DAYS.between(today, next);
    }

    static long workdaysBetween(LocalDate start, LocalDate end) {
        long count = 0;
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            DayOfWeek w = d.getDayOfWeek();
            if (w != DayOfWeek.SATURDAY && w != DayOfWeek.SUNDAY) {
                count++;
            }
        }
        return count;
    }

    public static void main(String[] args) {
        LocalDate birth = LocalDate.of(1995, 8, 20);
        LocalDate today = LocalDate.of(2026, 7, 17);

        System.out.println("年齡: " + age(birth, today) + " 歲");
        System.out.println("距離下次生日: " + daysToNextBirthday(birth, today) + " 天");
        System.out.println("工作日數: " +
                workdaysBetween(LocalDate.of(2026, 7, 13), LocalDate.of(2026, 7, 19)));
    }
}
```

**說明**

- `Period.between` 回傳「年月日」三段差距，取 `getYears()` 就是實歲；千萬別自己用 365 天去除，會被閏年咬。
- `ChronoUnit.DAYS.between` 直接算兩日期的天數差；`withYear` + `plusYears` 處理「今年生日過了沒」的分支。
- `java.time` 的物件全是**不可變**的：`plusDays` 回傳新物件而不是修改原值，所以迴圈裡要 `d = d.plusDays(1)` 重新賦值。這正是第 9 題不可變設計的官方範本。
- 附註：2/29 出生者在平年呼叫 `withYear` 會自動調整為 2/28，`java.time` 已幫你處理這個經典邊界。

---

## 第 9 題：不可變 Money 類別 ★★★☆

設計一個**不可變**的 `Money` 類別：

- 欄位：`BigDecimal amount`、`String currency`，皆 `final`。
- `add`、`subtract` 回傳**新物件**；不同幣別相加要丟例外。
- 金額一律保留 2 位小數；正確實作 `equals`/`hashCode`/`toString`。

**需求規格**

```
Money a = Money.of("100.50", "TWD");
Money b = Money.of("49.50",  "TWD");
a.add(b)      → TWD 150.00（a、b 本身不變）
a.subtract(b) → TWD 51.00
a.add(Money.of("1", "USD")) → 丟出 IllegalArgumentException
```

### 參考解答

```java
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class P09Money {           // final：禁止子類別破壞不可變性

    private final BigDecimal amount;    // final 欄位，建構後不再改變
    private final String currency;

    private P09Money(BigDecimal amount, String currency) {
        this.amount = amount.setScale(2, RoundingMode.HALF_UP);
        this.currency = Objects.requireNonNull(currency, "currency 不可為 null");
    }

    public static P09Money of(String amount, String currency) {
        return new P09Money(new BigDecimal(amount), currency);
    }

    public P09Money add(P09Money other) {
        requireSameCurrency(other);
        return new P09Money(this.amount.add(other.amount), currency);
    }

    public P09Money subtract(P09Money other) {
        requireSameCurrency(other);
        return new P09Money(this.amount.subtract(other.amount), currency);
    }

    private void requireSameCurrency(P09Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException(
                    "幣別不同無法運算: " + this.currency + " vs " + other.currency);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof P09Money)) return false;
        P09Money m = (P09Money) o;
        return amount.compareTo(m.amount) == 0 && currency.equals(m.currency);
    }

    @Override
    public int hashCode() {
        return Objects.hash(amount.stripTrailingZeros(), currency);
    }

    @Override
    public String toString() {
        return currency + " " + amount;
    }

    public static void main(String[] args) {
        P09Money a = P09Money.of("100.50", "TWD");
        P09Money b = P09Money.of("49.50", "TWD");

        System.out.println("a + b = " + a.add(b));      // TWD 150.00
        System.out.println("a - b = " + a.subtract(b)); // TWD 51.00
        System.out.println("a 不變: " + a);              // TWD 100.50

        try {
            a.add(P09Money.of("1", "USD"));
        } catch (IllegalArgumentException e) {
            System.out.println("預期例外: " + e.getMessage());
        }
    }
}
```

**說明**

- 不可變三要件：類別 `final`、欄位 `private final`、不提供任何 setter；「修改」一律回傳新物件。好處是天生執行緒安全、可放心當 `HashMap` 的 key。
- 金額用 `BigDecimal` 而非 `double`：`0.1 + 0.2 != 0.3` 的浮點誤差在金融場景是災難。
- `equals` 裡比較金額用 `compareTo` 而非 `equals`，因為 `BigDecimal.equals` 連小數位數不同（1.0 vs 1.00）都判為不等。
- 建構子設為 `private`、以靜態工廠 `of` 對外，之後要加快取或驗證都不用改呼叫端。

---

## 第 10 題：Optional 查詢鏈 ★★★☆

有 `User → Address → City` 的巢狀結構，任何一層都可能是 `null`。用 `Optional` 實作 `String cityNameOf(User user)`：回傳城市名稱的大寫，任一層缺失就回傳 `"UNKNOWN"`。禁止使用任何 `if (x != null)`。

**需求規格**

```
完整資料           → "TAIPEI"
address 為 null   → "UNKNOWN"
city 為 null      → "UNKNOWN"
user 本身為 null  → "UNKNOWN"
```

### 參考解答

```java
import java.util.Optional;

public class P10OptionalChain {

    static class City {
        final String name;
        City(String name) { this.name = name; }
    }

    static class Address {
        final City city; // 可能為 null
        Address(City city) { this.city = city; }
    }

    static class User {
        final Address address; // 可能為 null
        User(Address address) { this.address = address; }
    }

    static String cityNameOf(User user) {
        return Optional.ofNullable(user)
                .map(u -> u.address)      // User → Address（null 自動變 empty）
                .map(a -> a.city)         // Address → City
                .map(c -> c.name)         // City → String
                .map(String::toUpperCase)
                .orElse("UNKNOWN");
    }

    public static void main(String[] args) {
        User full = new User(new Address(new City("Taipei")));
        User noCity = new User(new Address(null));
        User noAddr = new User(null);

        System.out.println(cityNameOf(full));   // TAIPEI
        System.out.println(cityNameOf(noCity)); // UNKNOWN
        System.out.println(cityNameOf(noAddr)); // UNKNOWN
        System.out.println(cityNameOf(null));   // UNKNOWN
    }
}
```

**說明**

- `Optional.ofNullable` 是入口：null 進來變成 `Optional.empty()`，之後整條鏈自動短路。
- `map` 的妙處在於：mapper 回傳 null 時會自動包成 empty，所以每一層「可能為 null」都被吸收掉，完全不需要巢狀 null 檢查（俗稱波動拳 if）。
- 若某層本身就回傳 `Optional`（例如 `Optional<Address> getAddress()`），要改用 `flatMap` 避免變成 `Optional<Optional<...>>`。
- 實務準則：`Optional` 適合當**方法回傳值**表達「可能沒有」，不建議當欄位或參數型別。

---

## 第 11 題：文字檔單字統計 ★★★☆

寫一個程式：先把幾行英文文字寫入 `words.txt`，再用 `BufferedReader` 讀回，統計每個單字（不分大小寫、忽略標點）出現的次數，依次數由高到低印出前 5 名。全程使用 try-with-resources。

**檔案內容範例**

```
The quick brown fox jumps over the lazy dog.
The dog barks, and the fox runs away.
```

**輸出範例**

```
the : 4
dog : 2
fox : 2
and : 1
away : 1
```

### 參考解答

```java
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

public class P11WordCount {

    public static void main(String[] args) throws IOException {
        Path file = Path.of("words.txt");

        // 1. 寫檔（try-with-resources 自動關閉）
        try (BufferedWriter w = Files.newBufferedWriter(file)) {
            w.write("The quick brown fox jumps over the lazy dog.");
            w.newLine();
            w.write("The dog barks, and the fox runs away.");
            w.newLine();
        }

        // 2. 讀檔並統計
        Map<String, Integer> freq = new HashMap<>();
        try (BufferedReader r = Files.newBufferedReader(file)) {
            String line;
            while ((line = r.readLine()) != null) {
                for (String raw : line.toLowerCase().split("[^a-z]+")) {
                    if (!raw.isEmpty()) {
                        freq.merge(raw, 1, Integer::sum);
                    }
                }
            }
        }

        // 3. 依次數排序取前 5
        freq.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder())
                    .thenComparing(Map.Entry.comparingByKey()))
            .limit(5)
            .forEach(e -> System.out.println(e.getKey() + " : " + e.getValue()));
    }
}
```

**說明**

- try-with-resources 的資源在區塊結束時**自動呼叫 `close()`**，即使中途丟例外也保證關閉——這是 Java 7 之後處理 I/O 的標準姿勢，別再手寫 finally。
- `split("[^a-z]+")` 用「非小寫字母」當分隔，一次解決空白、逗號、句號等標點。
- `merge(key, 1, Integer::sum)` 一行完成「有就加一、沒有就放 1」，比 `containsKey` + `put` 簡潔且少一次查找。
- 排序時次數相同再按字母序，讓輸出穩定可測試。

---

## 第 12 題：泛型二元搜尋樹 ★★★☆

實作泛型二元搜尋樹 `Bst<T extends Comparable<T>>`：

- `void insert(T value)`：插入（重複值忽略）。
- `boolean contains(T value)`：查詢。
- `List<T> inorder()`：中序走訪，回傳遞增序列。

**需求規格**

```
insert 7, 3, 9, 1, 5, 9(重複)
contains(5) → true
contains(4) → false
inorder()   → [1, 3, 5, 7, 9]
也要能存 String 等任何 Comparable 型別
```

### 參考解答

```java
import java.util.ArrayList;
import java.util.List;

public class P12Bst<T extends Comparable<T>> {

    private static class Node<T> {
        T value;
        Node<T> left, right;
        Node(T value) { this.value = value; }
    }

    private Node<T> root;

    public void insert(T value) {
        root = insert(root, value);
    }

    private Node<T> insert(Node<T> node, T value) {
        if (node == null) return new Node<>(value);
        int cmp = value.compareTo(node.value);
        if (cmp < 0)      node.left  = insert(node.left, value);
        else if (cmp > 0) node.right = insert(node.right, value);
        // cmp == 0：重複值，不動作
        return node;
    }

    public boolean contains(T value) {
        Node<T> cur = root;
        while (cur != null) {
            int cmp = value.compareTo(cur.value);
            if (cmp == 0) return true;
            cur = (cmp < 0) ? cur.left : cur.right;
        }
        return false;
    }

    public List<T> inorder() {
        List<T> out = new ArrayList<>();
        inorder(root, out);
        return out;
    }

    private void inorder(Node<T> node, List<T> out) {
        if (node == null) return;
        inorder(node.left, out);   // 左
        out.add(node.value);       // 根
        inorder(node.right, out);  // 右
    }

    public static void main(String[] args) {
        P12Bst<Integer> bst = new P12Bst<>();
        for (int v : new int[]{7, 3, 9, 1, 5, 9}) bst.insert(v);

        System.out.println("contains(5) = " + bst.contains(5)); // true
        System.out.println("contains(4) = " + bst.contains(4)); // false
        System.out.println("inorder = " + bst.inorder());       // [1, 3, 5, 7, 9]

        P12Bst<String> names = new P12Bst<>();
        for (String s : new String[]{"mango", "apple", "kiwi"}) names.insert(s);
        System.out.println("字串也可以: " + names.inorder());    // [apple, kiwi, mango]
    }
}
```

**說明**

- `T extends Comparable<T>` 是**有界型別參數**：編譯期就保證存進來的型別會比較，這是泛型約束的經典用法。
- 遞迴插入的慣用寫法是「回傳（可能新建的）子樹根」再接回去：`node.left = insert(node.left, v)`，比在外面追蹤父節點乾淨許多。
- BST 的不變量（左 < 根 < 右）讓中序走訪天然產出遞增序列——`TreeMap`/`TreeSet` 底層的紅黑樹就是自平衡版的 BST，可與第 13 題呼應。

---

## 第 13 題：TreeMap 成績排行榜 ★★★☆

用 `TreeMap<Integer, List<String>>`（分數 → 學生名單）維護排行榜，支援：

1. `void add(String name, int score)`：加入成績。
2. `List<String> topN(int n)`：分數由高到低取前 n 位學生。
3. `int countAtLeast(int score)`：分數 ≥ score 的人數。
4. `String nearestBelow(int score)`：小於等於 score 的最高分是幾分、有誰。

**輸入範例**

```
add: 小明 88, 小華 92, 小美 88, 阿強 75, 小芳 95
topN(3), countAtLeast(88), nearestBelow(90)
```

**輸出範例**

```
前 3 名: [小芳, 小華, 小明]
88 分以上人數: 4
≤90 的最高分: 88 → [小明, 小美]
```

### 參考解答

```java
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class P13Leaderboard {

    // 分數 → 該分數的學生（依加入順序）
    private final TreeMap<Integer, List<String>> board = new TreeMap<>();

    public void add(String name, int score) {
        board.computeIfAbsent(score, k -> new ArrayList<>()).add(name);
    }

    public List<String> topN(int n) {
        List<String> out = new ArrayList<>();
        // descendingMap：由高分到低分的檢視
        for (List<String> names : board.descendingMap().values()) {
            for (String name : names) {
                if (out.size() == n) return out;
                out.add(name);
            }
        }
        return out;
    }

    public int countAtLeast(int score) {
        // tailMap(score, true)：鍵 >= score 的子檢視
        return board.tailMap(score, true).values()
                    .stream().mapToInt(List::size).sum();
    }

    public String nearestBelow(int score) {
        Map.Entry<Integer, List<String>> e = board.floorEntry(score);
        return e == null ? "無" : e.getKey() + " → " + e.getValue();
    }

    public static void main(String[] args) {
        P13Leaderboard lb = new P13Leaderboard();
        lb.add("小明", 88); lb.add("小華", 92); lb.add("小美", 88);
        lb.add("阿強", 75); lb.add("小芳", 95);

        System.out.println("前 3 名: " + lb.topN(3));
        System.out.println("88 分以上人數: " + lb.countAtLeast(88));
        System.out.println("≤90 的最高分: " + lb.nearestBelow(90));
    }
}
```

**說明**

- `TreeMap` 的殺手鐧是**有序 + 範圍查詢**：`descendingMap`、`tailMap`、`floorEntry` 都是 O(log n) 起跳的導航操作，`HashMap` 完全做不到。
- `tailMap`/`headMap` 回傳的是**檢視（view）**而非複製，改動會反映回原 map，用時要留意。
- `computeIfAbsent` 處理「一個分數多位學生」的 multimap 模式，比手動判斷 null 優雅。
- 同分學生这里依加入順序排列；若要再按姓名排序，把 `ArrayList` 換成 `TreeSet` 即可。

---

## 第 14 題：函式介面事件系統 ★★★☆

自訂一個函式介面 `@FunctionalInterface interface OrderListener { void onEvent(String orderId, String event); }`，實作 `OrderCenter`：

- `void subscribe(OrderListener l)`：註冊監聽器。
- `void publish(String orderId, String event)`：發布事件，通知所有監聽器；單一監聽器丟例外不能影響其他監聽器。
- 分別用**匿名類別**與 **lambda** 各註冊一個監聽器，體會兩種寫法。

**輸出範例**

```
[匿名類別] 訂單 A001 事件: CREATED
[lambda] A001 → CREATED
[log] A001|CREATED
（其中一個監聽器丟例外，其他照常收到通知）
```

### 參考解答

```java
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class P14EventSystem {

    @FunctionalInterface
    interface OrderListener {
        void onEvent(String orderId, String event);
    }

    static class OrderCenter {
        private final List<OrderListener> listeners = new CopyOnWriteArrayList<>();

        void subscribe(OrderListener l) {
            listeners.add(l);
        }

        void publish(String orderId, String event) {
            for (OrderListener l : listeners) {
                try {
                    l.onEvent(orderId, event);
                } catch (RuntimeException e) {
                    System.out.println("監聽器失敗（已隔離）: " + e.getMessage());
                }
            }
        }
    }

    public static void main(String[] args) {
        OrderCenter center = new OrderCenter();

        // 寫法一：匿名類別（Java 8 以前的唯一選擇）
        center.subscribe(new OrderListener() {
            @Override
            public void onEvent(String orderId, String event) {
                System.out.println("[匿名類別] 訂單 " + orderId + " 事件: " + event);
            }
        });

        // 寫法二：lambda（因為是 @FunctionalInterface）
        center.subscribe((orderId, event) ->
                System.out.println("[lambda] " + orderId + " → " + event));

        // 一個會爆炸的監聽器：驗證隔離性
        center.subscribe((orderId, event) -> {
            throw new IllegalStateException("我壞掉了");
        });

        // 再一個正常的
        center.subscribe((orderId, event) ->
                System.out.println("[log] " + orderId + "|" + event));

        center.publish("A001", "CREATED");
    }
}
```

**說明**

- `@FunctionalInterface` 標註「恰好一個抽象方法」的介面，編譯器會幫你把關；只有這種介面能用 lambda 實作。
- lambda 不是匿名類別的語法糖那麼簡單：匿名類別會產生獨立的 class 檔、有自己的 `this`；lambda 用 `invokedynamic` 實作、`this` 指向外層。日常選擇準則：能用 lambda 就用 lambda，需要狀態欄位或多方法時才用匿名類別。
- `publish` 用 try-catch 包住每個回呼，確保單點失敗不擴散——事件系統的基本素養。
- `CopyOnWriteArrayList` 讓「通知進行中有人訂閱/退訂」也不會 `ConcurrentModificationException`（呼應 7/15 第 13 題）。

---

## 第 15 題：撲克牌洗牌發牌 ★★★☆

（解答使用 record，需 Java 16+；舊版可改成一般類別。）

用兩個 enum（`Suit` 花色、`Rank` 點數）建立一副 52 張的撲克牌，實作：

1. 建牌：雙層迴圈組出 52 張。
2. `shuffle()`：洗牌（可傳入 `Random` 種子以便重現）。
3. `deal(int players, int cardsEach)`：發牌給多位玩家，牌不夠時丟例外。

**輸出範例（種子固定時輸出固定）**

```
玩家 1: [♠A, ♥7, ♦K, ♣3, ♥J]
玩家 2: [♦9, ♠5, ♣Q, ♥2, ♦6]
玩家 3: [♣10, ♠8, ♥4, ♦A, ♠K]
剩餘 37 張
```

### 參考解答

```java
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class P15Poker {

    enum Suit {
        SPADE("♠"), HEART("♥"), DIAMOND("♦"), CLUB("♣");
        final String symbol;
        Suit(String symbol) { this.symbol = symbol; }
    }

    enum Rank {
        ACE("A"), TWO("2"), THREE("3"), FOUR("4"), FIVE("5"), SIX("6"),
        SEVEN("7"), EIGHT("8"), NINE("9"), TEN("10"), JACK("J"), QUEEN("Q"), KING("K");
        final String label;
        Rank(String label) { this.label = label; }
    }

    record Card(Suit suit, Rank rank) {
        @Override
        public String toString() { return suit.symbol + rank.label; }
    }

    static class Deck {
        private final List<Card> cards = new ArrayList<>(52);

        Deck() {
            for (Suit s : Suit.values()) {
                for (Rank r : Rank.values()) {
                    cards.add(new Card(s, r));
                }
            }
        }

        void shuffle(Random rnd) {
            Collections.shuffle(cards, rnd);
        }

        List<List<Card>> deal(int players, int cardsEach) {
            int need = players * cardsEach;
            if (need > cards.size()) {
                throw new IllegalStateException(
                        "牌不夠：需要 " + need + " 張，只剩 " + cards.size());
            }
            List<List<Card>> hands = new ArrayList<>();
            for (int p = 0; p < players; p++) {
                // 每次都從頭拿 cardsEach 張
                List<Card> hand = new ArrayList<>(cards.subList(0, cardsEach));
                cards.subList(0, cardsEach).clear(); // 從牌堆移除
                hands.add(hand);
            }
            return hands;
        }

        int remaining() { return cards.size(); }
    }

    public static void main(String[] args) {
        Deck deck = new Deck();
        deck.shuffle(new Random(42)); // 固定種子，結果可重現

        List<List<Card>> hands = deck.deal(3, 5);
        for (int i = 0; i < hands.size(); i++) {
            System.out.println("玩家 " + (i + 1) + ": " + hands.get(i));
        }
        System.out.println("剩餘 " + deck.remaining() + " 張");
    }
}
```

**說明**

- `Suit.values()` × `Rank.values()` 雙層迴圈組牌，enum 天生就是「有限集合」的最佳表示；帶欄位的 enum（symbol/label）讓顯示與邏輯分離。
- `Card` 用 record 一行搞定 equals/hashCode，撲克牌正是「值物件」的教科書案例。
- `Collections.shuffle(list, rnd)` 用 Fisher–Yates 演算法洗牌；傳入固定種子的 `Random` 讓測試可重現——寫單元測試時控制隨機性是重要技巧。
- `subList(0, n).clear()` 是「從 List 開頭批次移除」的慣用法，因為 `subList` 是原 list 的檢視，清空檢視等於刪除原區間。

---

# 進階

## 第 16 題：CountDownLatch 平行字數統計 ★★★★

模擬多執行緒平行處理：有 4 份「文件」（字串陣列），開 4 條執行緒各自統計一份文件的單字數，全部完成後主執行緒彙總總字數。要求：

- 用 `CountDownLatch` 等待所有工作執行緒完成（不可用 `join`）。
- 總字數用 `AtomicInteger` 累加，證明無需 `synchronized` 也執行緒安全。
- 每條執行緒印出自己的統計結果。

**輸出範例（順序可能不同）**

```
Worker-2 統計 doc2: 7 字
Worker-0 統計 doc0: 10 字
Worker-3 統計 doc3: 8 字
Worker-1 統計 doc1: 5 字
全部完成，總字數 = 30
```

### 參考解答

```java
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

public class P16LatchWordCount {

    public static void main(String[] args) throws InterruptedException {
        String[] docs = {
                "the quick brown fox jumps over the lazy dog now",   // 10 字
                "java concurrency in practice rocks",                 // 5 字
                "count down latch waits for all workers",             // 7 字
                "atomic integer adds without any lock at all"          // 8 字
        };

        CountDownLatch latch = new CountDownLatch(docs.length);
        AtomicInteger total = new AtomicInteger(0);

        for (int i = 0; i < docs.length; i++) {
            final int idx = i;
            new Thread(() -> {
                try {
                    int words = docs[idx].trim().split("\\s+").length;
                    total.addAndGet(words); // 原子加法：CAS 實作，無鎖
                    System.out.printf("%s 統計 doc%d: %d 字%n",
                            Thread.currentThread().getName(), idx, words);
                } finally {
                    latch.countDown();      // 放在 finally：就算統計出錯也要倒數
                }
            }, "Worker-" + i).start();
        }

        latch.await(); // 阻塞直到計數器歸零
        System.out.println("全部完成，總字數 = " + total.get());
    }
}
```

**說明**

- `CountDownLatch(n)` 是一次性的「倒數閘門」：每條工作執行緒完成時 `countDown()`，主執行緒 `await()` 直到歸零。與 `join` 相比，latch 不需要持有 Thread 參考，配合執行緒池（沒有 join 可用）尤其重要。
- `countDown()` 放在 `finally` 是關鍵細節：若工作中途丟例外而沒倒數，`await()` 會永遠卡住。
- `AtomicInteger.addAndGet` 底層用 CAS（compare-and-swap）硬體指令實現原子性，比 `synchronized` 輕量，適合「單一數值的並發累加」。
- 想雙向等待（工作執行緒也互等）可研究 `CyclicBarrier`；要可重複使用的計數則看 `Phaser`。

---

## 第 17 題：ReentrantLock 有界緩衝區 ★★★★

不用 `BlockingQueue`（7/15 用過），改用 `ReentrantLock` + 兩個 `Condition` 手寫一個容量為 5 的有界緩衝區：

- `put(int v)`：滿了就等待 `notFull`。
- `take()`：空了就等待 `notEmpty`。
- 1 個生產者放入 0～19，2 個消費者各取 10 個，全程不遺漏、不重複。

**輸出範例（節錄，順序可能不同）**

```
生產 0
消費者A 取得 0
生產 1
生產 2
消費者B 取得 1
...
消費者A 共取 10 個，消費者B 共取 10 個
```

### 參考解答

```java
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class P17LockBuffer {

    static class BoundedBuffer {
        private final Deque<Integer> queue = new ArrayDeque<>();
        private final int capacity;
        private final ReentrantLock lock = new ReentrantLock();
        private final Condition notFull  = lock.newCondition();
        private final Condition notEmpty = lock.newCondition();

        BoundedBuffer(int capacity) { this.capacity = capacity; }

        void put(int v) throws InterruptedException {
            lock.lock();
            try {
                while (queue.size() == capacity) { // while 防虛假喚醒
                    notFull.await();
                }
                queue.addLast(v);
                notEmpty.signal(); // 精準喚醒等「非空」的消費者
            } finally {
                lock.unlock();
            }
        }

        int take() throws InterruptedException {
            lock.lock();
            try {
                while (queue.isEmpty()) {
                    notEmpty.await();
                }
                int v = queue.removeFirst();
                notFull.signal();  // 精準喚醒等「非滿」的生產者
                return v;
            } finally {
                lock.unlock();
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        BoundedBuffer buf = new BoundedBuffer(5);
        final int TOTAL = 20;

        Thread producer = new Thread(() -> {
            try {
                for (int i = 0; i < TOTAL; i++) {
                    buf.put(i);
                    System.out.println("生產 " + i);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        Runnable consumerTask = () -> {
            String name = Thread.currentThread().getName();
            try {
                for (int i = 0; i < TOTAL / 2; i++) {
                    int v = buf.take();
                    System.out.println(name + " 取得 " + v);
                }
                System.out.println(name + " 完成，共取 " + (TOTAL / 2) + " 個");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };

        Thread c1 = new Thread(consumerTask, "消費者A");
        Thread c2 = new Thread(consumerTask, "消費者B");

        producer.start(); c1.start(); c2.start();
        producer.join();  c1.join();  c2.join();
        System.out.println("全部結束");
    }
}
```

**說明**

- 相較 `synchronized` + `wait/notify`（7/15 練過），`ReentrantLock` 的優勢是**一把鎖可以掛多個 Condition**：生產者只喚醒消費者、消費者只喚醒生產者，避免 `notifyAll` 的「驚群」浪費。
- `await()` 一定要包在 `while` 迴圈裡重新檢查條件：一是防**虛假喚醒**（spurious wakeup），二是防「被喚醒到真正搶回鎖之間」條件又被別人改掉。
- `lock()` 之後緊接 `try`、`unlock()` 放 `finally`，是 Lock 的固定紙型——漏掉 unlock 就是死鎖。
- 這正是 `ArrayBlockingQueue` 的簡化版原始碼結構，讀懂這題再去看 JDK 原始碼會非常親切。

---

## 第 18 題：Stream 綜合統計（reduce・joining・teeing） ★★★★

（解答使用 record 與 `Collectors.teeing`，需 Java 16+。）

給定商品清單（名稱、分類、價格、庫存），用 Stream API 一次完成：

1. 用 `reduce` 計算總庫存價值（價格 × 庫存加總），不可用 `sum()`。
2. 用 `Collectors.joining` 產生「缺貨清單」字串（庫存 0 的商品名，含前後綴）。
3. 用 `Collectors.teeing`（Java 12+）一趟同時求出最貴與最便宜的商品。
4. 用 `mapToInt` + `summaryStatistics` 取得價格的count/min/max/avg 一次到位。

**輸出範例**

```
總庫存價值 = 71400
缺貨清單: <滑鼠, 螢幕>
價差最大組合: 螢幕(8900) vs 滑鼠墊(190)
價格統計: count=6, min=190, max=8900, avg=2565.0
```

### 參考解答

```java
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.stream.Collectors;

public class P18StreamStats {

    record Product(String name, String category, int price, int stock) {}

    public static void main(String[] args) {
        List<Product> products = List.of(
                new Product("鍵盤",   "周邊", 2490, 10),
                new Product("滑鼠",   "周邊", 990,  0),
                new Product("螢幕",   "顯示", 8900, 3),
                new Product("HDMI線", "線材", 320,  50),
                new Product("滑鼠墊", "周邊", 190,  30),
                new Product("喇叭",   "音訊", 2500, 0)
        );

        // 1. reduce：總庫存價值
        int totalValue = products.stream()
                .map(p -> p.price() * p.stock())
                .reduce(0, Integer::sum); // (初始值, 累加器)
        System.out.println("總庫存價值 = " + totalValue);

        // 2. joining：缺貨清單
        String outOfStock = products.stream()
                .filter(p -> p.stock() == 0)
                .map(Product::name)
                .collect(Collectors.joining(", ", "<", ">"));
        System.out.println("缺貨清單: " + outOfStock);

        // 3. teeing：一趟同時找最貴與最便宜
        String priciestVsCheapest = products.stream()
                .collect(Collectors.teeing(
                        Collectors.maxBy((a, b) -> Integer.compare(a.price(), b.price())),
                        Collectors.minBy((a, b) -> Integer.compare(a.price(), b.price())),
                        (max, min) -> max.map(m -> m.name() + "(" + m.price() + ")").orElse("?")
                                + " vs "
                                + min.map(m -> m.name() + "(" + m.price() + ")").orElse("?")));
        System.out.println("價差最大組合: " + priciestVsCheapest);

        // 4. summaryStatistics：一次拿 count/min/max/avg
        IntSummaryStatistics stats = products.stream()
                .mapToInt(Product::price)
                .summaryStatistics();
        System.out.printf("價格統計: count=%d, min=%d, max=%d, avg=%.1f%n",
                stats.getCount(), stats.getMin(), stats.getMax(), stats.getAverage());
    }
}
```

**說明**

- `reduce(identity, accumulator)` 是所有聚合的原型：`sum()`、`max()` 都是它的特化。理解 reduce 的「初始值 + 兩兩合併」模型，就能寫出任何自訂聚合。
- `joining(分隔, 前綴, 後綴)` 三參數版本省去手動拼接首尾的麻煩。
- `teeing` 把同一串流「分流」給兩個下游收集器再合併結果，避免對資料跑兩趟——資料來自資料庫或網路時尤其划算。
- `mapToInt` 轉成 `IntStream` 除了避免裝箱，還解鎖 `summaryStatistics` 這種數值專屬 API。與 7/15（groupingBy）、7/16（flatMap/partitioningBy）合起來，Stream 三大塊就齊了。

---

## 第 19 題：Builder + 模板方法：報表產生器 ★★★★

結合兩個設計模式製作報表產生器：

1. **Builder 模式**：`ReportConfig` 有標題、作者、是否含頁尾、日期格式等多個可選參數，用 Builder 鏈式建構。
2. **模板方法模式**：抽象類別 `ReportGenerator` 定義骨架 `generate()`（固定流程：header → body → footer），子類別 `TextReport` 與 `HtmlReport` 只覆寫各段的渲染方式。

**輸出範例**

```
=== 月報 by Lin (2026-07-17) ===
內容列 1
內容列 2
--- 共 2 列 ---

<h1>月報</h1><small>by Lin (2026-07-17)</small>
<p>內容列 1</p><p>內容列 2</p>
<footer>共 2 列</footer>
```

### 參考解答

```java
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class P19ReportGenerator {

    // ---------- Builder 模式 ----------
    static class ReportConfig {
        private final String title;      // 必填
        private final String author;     // 選填
        private final boolean withFooter;
        private final DateTimeFormatter dateFormat;

        private ReportConfig(Builder b) {
            this.title = b.title;
            this.author = b.author;
            this.withFooter = b.withFooter;
            this.dateFormat = b.dateFormat;
        }

        static class Builder {
            private final String title; // 必填參數放建構子
            private String author = "unknown";
            private boolean withFooter = true;
            private DateTimeFormatter dateFormat =
                    DateTimeFormatter.ofPattern("yyyy-MM-dd");

            Builder(String title) { this.title = title; }

            Builder author(String author)       { this.author = author; return this; }
            Builder withFooter(boolean f)       { this.withFooter = f; return this; }
            Builder dateFormat(String pattern)  {
                this.dateFormat = DateTimeFormatter.ofPattern(pattern); return this;
            }

            ReportConfig build() { return new ReportConfig(this); }
        }
    }

    // ---------- 模板方法模式 ----------
    static abstract class ReportGenerator {
        protected final ReportConfig config;

        ReportGenerator(ReportConfig config) { this.config = config; }

        // 模板方法：固定流程，final 禁止子類別打亂骨架
        public final String generate(List<String> rows) {
            StringBuilder sb = new StringBuilder();
            sb.append(renderHeader());
            for (String row : rows) {
                sb.append(renderRow(row));
            }
            if (config.withFooter) {
                sb.append(renderFooter(rows.size()));
            }
            return sb.toString();
        }

        protected String today() {
            return LocalDate.now().format(config.dateFormat);
        }

        // 由子類別填空的「鉤子」
        protected abstract String renderHeader();
        protected abstract String renderRow(String row);
        protected abstract String renderFooter(int rowCount);
    }

    static class TextReport extends ReportGenerator {
        TextReport(ReportConfig c) { super(c); }

        @Override protected String renderHeader() {
            return "=== " + config.title + " by " + config.author
                    + " (" + today() + ") ===\n";
        }
        @Override protected String renderRow(String row) { return row + "\n"; }
        @Override protected String renderFooter(int n) { return "--- 共 " + n + " 列 ---\n"; }
    }

    static class HtmlReport extends ReportGenerator {
        HtmlReport(ReportConfig c) { super(c); }

        @Override protected String renderHeader() {
            return "<h1>" + config.title + "</h1><small>by " + config.author
                    + " (" + today() + ")</small>\n";
        }
        @Override protected String renderRow(String row) { return "<p>" + row + "</p>"; }
        @Override protected String renderFooter(int n) {
            return "\n<footer>共 " + n + " 列</footer>\n";
        }
    }

    public static void main(String[] args) {
        ReportConfig config = new ReportConfig.Builder("月報")
                .author("Lin")
                .withFooter(true)
                .dateFormat("yyyy-MM-dd")
                .build();

        List<String> rows = List.of("內容列 1", "內容列 2");

        System.out.println(new TextReport(config).generate(rows));
        System.out.println(new HtmlReport(config).generate(rows));
    }
}
```

**說明**

- **Builder** 解決「建構子參數爆炸」：必填參數放 Builder 建構子、選填給預設值，鏈式呼叫可讀性高，`build()` 出來的 `ReportConfig` 全欄位 `final` 不可變（呼應第 9 題）。
- **模板方法**的精髓在 `generate()` 標 `final`：流程（header → body → footer）由父類別鎖死，子類別只能覆寫「各步驟怎麼做」，不能改「做哪些步驟」——這叫好萊塢原則：Don't call us, we'll call you。
- 兩個模式合作分工清楚：Builder 管「設定的組裝」，模板方法管「行為的骨架」。實務上如 JdbcTemplate、InputStream 的設計都能看到模板方法的影子。

---

## 第 20 題：迷宮最短路徑（BFS） ★★★★

給定二維字元迷宮：`S` 起點、`E` 終點、`#` 牆、`.` 通路，只能上下左右移動。用 BFS 求最短步數，並**印出路徑**（把路徑標成 `*`）。無解時輸出 -1。

**輸入範例**

```
S..#.
.#.#.
.#...
.##.#
...E.
```

**輸出範例**

```
最短步數: 7
S..#.
*#.#.
*#...
*##.#
***E.
```

### 參考解答

```java
import java.util.ArrayDeque;
import java.util.Queue;

public class P20MazeBfs {

    static final int[] DR = {-1, 1, 0, 0}; // 上下左右
    static final int[] DC = {0, 0, -1, 1};

    public static void main(String[] args) {
        char[][] maze = {
                "S..#.".toCharArray(),
                ".#.#.".toCharArray(),
                ".#...".toCharArray(),
                ".##.#".toCharArray(),
                "...E.".toCharArray()
        };
        solve(maze);
    }

    static void solve(char[][] maze) {
        int rows = maze.length, cols = maze[0].length;
        int sr = -1, sc = -1, er = -1, ec = -1;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (maze[r][c] == 'S') { sr = r; sc = c; }
                if (maze[r][c] == 'E') { er = r; ec = c; }
            }
        }

        // prev[r][c] 記錄走到 (r,c) 的前一格，兼當 visited 使用
        int[][] prev = new int[rows][cols];
        for (int[] row : prev) java.util.Arrays.fill(row, -2); // -2 = 未訪問
        prev[sr][sc] = -1; // -1 = 起點

        Queue<int[]> queue = new ArrayDeque<>();
        queue.add(new int[]{sr, sc});

        boolean found = false;
        while (!queue.isEmpty() && !found) {
            int[] cur = queue.poll();
            for (int d = 0; d < 4; d++) {
                int nr = cur[0] + DR[d], nc = cur[1] + DC[d];
                if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) continue;
                if (maze[nr][nc] == '#' || prev[nr][nc] != -2) continue;

                prev[nr][nc] = cur[0] * cols + cur[1]; // 記前驅（壓成一維編碼）
                if (nr == er && nc == ec) { found = true; break; }
                queue.add(new int[]{nr, nc});
            }
        }

        if (!found) {
            System.out.println(-1);
            return;
        }

        // 從終點沿 prev 回溯，數步數並標記路徑
        int steps = 0;
        int r = er, c = ec;
        while (prev[r][c] != -1) {
            int p = prev[r][c];
            r = p / cols; c = p % cols;
            steps++;
            if (maze[r][c] == '.') maze[r][c] = '*'; // 起點保留 S
        }

        System.out.println("最短步數: " + steps);
        for (char[] row : maze) System.out.println(new String(row));
    }
}
```

**說明**

- BFS 之所以保證最短路徑，是因為它**按距離分層擴散**：距離 k 的所有格子一定在距離 k+1 之前出隊，第一次碰到終點時的層數就是最短步數。DFS 沒有這個性質（7/16 的回溯是另一種用途）。
- `prev` 陣列一物二用：既當 visited 防止重複入隊，又記錄前驅節點供回溯還原路徑。前驅用 `r * cols + c` 壓成一個 int 是常見的座標編碼技巧。
- 佇列選 `ArrayDeque` 而不是 `LinkedList`：無節點配置開銷、快取友善，是 JDK 建議的佇列首選。
- 延伸：格子有權重時 BFS 失效，要換 Dijkstra（`PriorityQueue` 版 BFS）；想更快到達單一目標可看 A*。

---

## 今日小結

今天的 20 題圍繞「時間、I/O、不可變、Lock」四個關鍵字：初級打底排序與字串解析，中級主攻 `java.time`、`Optional`、`TreeMap` 與不可變設計，進階把 `CountDownLatch`、`ReentrantLock`/`Condition`、`Collectors.teeing`、Builder＋模板方法與 BFS 一次補齊。建議先自己寫再看解答，並實際跑跑看第 17 題，觀察兩個 Condition 如何精準喚醒。


