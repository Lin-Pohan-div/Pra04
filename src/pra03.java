public class pra03 {
    public static void main(String[] args) {
        String csvData = "小明,80,92,75\n小華,66,88,90\n小美,95,70,85";

        String[] lines = csvData.split("\n");

        double totalClassScore = 0;
        int studentCount = 0;

        for (String line : lines) {
            String[] parts = line.split(",");
            String name = parts[0];
            int chinese = Integer.parseInt(parts[1]);
            int english = Integer.parseInt(parts[2]);
            int math = Integer.parseInt(parts[3]);

            int total = chinese + english + math;
            double average = total / 3.0;

            System.out.printf("%s 總分=%d 平均=%.1f%n", name, total, average);

            totalClassScore += average;
            studentCount++;
        }
        double classAverage = totalClassScore / studentCount;
        System.out.printf("全班平均=%.1f%n", classAverage);
    }
}
