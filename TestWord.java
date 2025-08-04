import com.sample.qwords.model.Word;

public class TestWord {
    public static void main(String[] args) {
        // Test BAT vs CAT
        Word word2 = new Word("BAT");
        String result2 = word2.getInfo("CAT");
        System.out.println("BAT vs CAT: " + result2);
        
        // Test HELLO vs LEMON
        Word word3 = new Word("HELLO");
        String result3 = word3.getInfo("LEMON");
        System.out.println("HELLO vs LEMON: " + result3);
    }
}
