import java.util.ArrayList;
import java.util.List;
import java.util.Random;
public class HealthService {
    private List<HealthRecord> records = new ArrayList<>();
    private String[] tips = {
        "Drink more water", 
        "Exercise daily", 
        "Eat vegetables", 
        "Sleep 7-8 hours",
        "Avoid junk food"
    };
    public void addRecord(HealthRecord r) { records.add(r); }
    public List<HealthRecord> getHistory() { return records; }
    public String getDailyTip() { return tips[new Random().nextInt(tips.length)]; }
}

