public class HealthRecord {
    public double weight, height, bmi;
    public int age;
    public String category, advice;
    public HealthRecord(double weight, double height, int age) {
        this.weight = weight;
        this.height = height;
        this.age = age;
        this.bmi = BMICalculator.calculateBMI(weight, height);
        this.category = BMICalculator.getCategory(bmi);
        this.advice = BMICalculator.getAdvice(category);
    }
}

