import javax.xml.crypto.dsig.keyinfo.KeyValue;

void main() throws IOException {
    Path path = Path.of("src/One/input.txt");
    HashMap<String, Integer> frequencyMap = new HashMap<>();
    Integer result = 1;

    try(BufferedReader br = Files.newBufferedReader(path))
    {
        String line;
        while ((line = br.readLine()) != null)
        {
            frequencyMap.merge(line, 1, Integer::sum);
        }
    } catch (IOException e) {
        e.printStackTrace();
    }

    List<Map.Entry<String, Integer>> sorted = frequencyMap.entrySet().stream().sorted(Map.Entry.<String,Integer>comparingByValue()).limit(3).toList();

    for (Map.Entry<String, Integer> entry: sorted)
    {
        System.out.println(entry);
        result *= Integer.parseInt(entry.getKey());
    }

    System.out.println(result);
}