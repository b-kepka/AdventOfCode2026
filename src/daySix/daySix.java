import java.util.Map.Entry;

void main() throws IOException {
    String testInput = "7-8\n" +
            "6-9,8\n" +
            "1-4,6\n" +
            "5-7,6,2\n" +
            "9-2,4\n" +
            "3-1\n" +
            "8-3";

    Path path = Path.of("src/daySix/input.txt");

    HashMap<Integer, Node> nodeMap;

//    nodeMap = splitLights(testInput);
//
//    System.out.println(nodeMap);

    // Part 1 answer:


    nodeMap = splitLights(Files.readString(path));
    System.out.println(nodeMap);
}

class Node {
    int count;
    List<Integer> connections;

    public Node(){
        count = 0;
        connections = new ArrayList<>();
    }

    public void AddConnection(Integer light){
        connections.add(light);
        count++;
    }

    @Override
    public String toString() {
        return "\nNode{ count: "+count+" | connections: "+connections.toString()+"}\n";
    }
}


HashMap<Integer, Node> splitLights(String input){
    HashMap<Integer, Node> nodeMap = new HashMap<>();

    int[] distinctNumbers = Arrays.stream(input.split("-|,|\\r|\\n")).flatMapToInt((s)->{ return IntStream.of(Integer.parseInt(s)); }).distinct().toArray();
    for (int i : distinctNumbers){
        nodeMap.putIfAbsent(i, new Node());
    }

    String[] str = input.split("\\r|\\n");
    String[] lights;
    int firstLight;

    for (String s: str){
        String[] parts = s.split("-", 2);
        firstLight = Integer.parseInt(parts[0].trim());

        lights = parts.length > 1 ? parts[1].split(",") : new String[0];

        for (String light : lights){
            nodeMap.get(firstLight).AddConnection(Integer.parseInt(light));
            nodeMap.get(Integer.parseInt(light)).AddConnection(firstLight);
        }
    }
    return nodeMap;
}