public class pra05 {

    private static char[] Digits = "零壹貳參肆伍陸柒捌玖".toCharArray();
    private static String[] Units = { "仟", "佰", "拾", "" };

    public static String toChinese(int n) {
        if (n == 0) {
            return "零";
        }

        int[] d = { n / 1000, n / 100 % 10, n / 10 % 10, n % 10 };
        StringBuilder sb = new StringBuilder();
        boolean pendingZero = false;
        boolean started = false;

        for (int i = 0; i < 4; i++) {
            if (d[i] == 0) {
                if (started)
                    pendingZero = true;
            } else {
                if (pendingZero) {
                    sb.append('零');
                    pendingZero = false;
                }
                sb.append(Digits[d[i]]).append(Units[i]);
                started = true;
            }
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        int[] tests = { 0, 7, 40, 1005, 1200, 9999 };
        for (int t : tests) {
            System.out.printf("%d → %s%n", t, toChinese(t));
        }
    }
}
