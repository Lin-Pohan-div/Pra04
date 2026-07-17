public class pra04 {
    
    static double toFahrenheit(int celsius){
        return celsius * 9.0/5.0 + 32;
    }

    public static void main(String[] args) {
        System.out.println(" 攝氏 |  華氏");
        System.out.println("------+------");
        for (int c = -20;  c <= 40 ; c += 10) {
            System.out.printf("%5d | %5.1f%n", c, toFahrenheit(c));
        }
    }
}
