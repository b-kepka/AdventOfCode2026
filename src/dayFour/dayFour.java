void main()
{
    Path path = Path.of("src/dayFour/input.txt");
    List<String> input = new ArrayList<>();
    try(BufferedReader br = Files.newBufferedReader(path)){
        String line;
        while ((line = br.readLine()) != null){
            input.add(line);
        }
    } catch (IOException e) {
        throw new RuntimeException(e);
    }

    System.out.println("Test1 = "+reprintCounter("o??v???y"));
    System.out.println("Test2 = "+reprintCounter("??bg?v??"));
    System.out.println("Test3 = "+reprintCounter("??b?????"));
    System.out.println("Test4 = "+reprintCounter("???"));

    // Solution for part 1:
    int total = 0;
    for (String barcode : input){
        total += reprintCounter(barcode);
    }
    System.out.println("Answer for day 4 part 1 = "+total);

    // Solution for part 2:
    StringBuilder partTwo = new StringBuilder();
    for (String barcode_part : input) {
        partTwo.append(barcode_part.strip());
    }

    System.out.println("Answer for day 4 part 2 = "+reprintCounter(partTwo.toString()));
}
/*
Each line of text in the list represents a single barcode.
Barcodes consist of an ordered list of any of six colors:
red (r), orange (o), yellow (y), green (g), blue (b), and violet (v).
 */

int reprintCounter(String barcode){
    int barcode_len = barcode.length();

    HashMap<Character, List<Integer>> frequencyMap = new HashMap<>();

    for (int i = 0; i < barcode_len; i++){
        char c = barcode.charAt(i);
        if (c != '?'){
            frequencyMap.putIfAbsent(c, new ArrayList<>());
            frequencyMap.get(c).addLast(i);
        }
    }
    int distinctCount = frequencyMap.size();
    int result = Math.max(1, distinctCount);

    while(!testResult(result, frequencyMap)){
        result++;
    }

    return result;
}

boolean testResult(int candidateLength, HashMap<Character, List<Integer>> frequencyMap){
    Character[] resultArr = new Character[candidateLength];

    for (Map.Entry<Character, List<Integer>> entry : frequencyMap.entrySet()){
        for (int pos : entry.getValue()){
            int posResult = pos % candidateLength;
            if (resultArr[posResult] == null) {
                resultArr[posResult] = entry.getKey();
            } else if (!resultArr[posResult].equals(entry.getKey())) return false;
        }
    }

    return true;
}