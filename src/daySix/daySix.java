import java.util.Map.Entry;

void main() throws IOException {
    String testInput = """
            7-8
            6-9,8
            1-4,6
            5-7,6,2
            9-2,4
            3-1
            8-3""";

    Path path = Path.of("src/daySix/input.txt");

    HashMap<Integer, Node> nodeMap;

    nodeMap = splitLights(testInput);
//    System.out.println(nodeMap);
    System.out.println("Middle = "+findMiddle(nodeMap));
    // Part 1 answer:
    nodeMap = splitLights(Files.readString(path));
//    System.out.println(nodeMap);
    System.out.println("Middle = "+findMiddle(nodeMap));

    // Part 2:
    findLightCoords(2026, nodeMap);
    System.out.println("Light " + 2026 + " coords: " + nodeMap.get(2026).row + "," + nodeMap.get(2026).col);
}

static class Node {
    int count;
    List<Integer> connections;
    int row;
    int col;
    public Node(){
        count = 0;
        row = -1;
        col = -1;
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

    int[] distinctNumbers = Arrays.stream(input.split("[-,\\r\\n]")).map(String::trim).filter(s -> !s.isEmpty()).mapToInt(Integer::parseInt).distinct().toArray();
    for (int i : distinctNumbers){
        nodeMap.putIfAbsent(i, new Node());
    }

    String[] str = input.split("[\\r\\n]");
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

int findMiddle(HashMap<Integer, Node> nMap){
    int result = 0;

    List<Integer> cornerNodes = getCornerNodes(nMap);

    HashMap<Integer, Integer> distancesA = bfs(cornerNodes.getFirst(), nMap);
    HashMap<Integer, Integer> distancesB = bfs(cornerNodes.get(1), nMap);
    HashMap<Integer, Integer> distancesC = bfs(cornerNodes.get(2), nMap);

    Entry<Integer, Integer> longestDistanceA = distancesA.entrySet().stream().sorted(Entry.comparingByValue(Comparator.reverseOrder())).limit(1).toList().getFirst();

    System.out.println("from bfs: "+longestDistanceA.getKey()+" v="+longestDistanceA.getValue());

    int midDistance = longestDistanceA.getValue()/2;

    for (Entry<Integer, Node> entry: nMap.entrySet()){
        int key = entry.getKey();
        if (distancesA.get(key).equals(midDistance) && distancesB.get(key).equals(midDistance) && distancesC.get(key).equals(midDistance)) {
            result = key;
            break;
        }
    }

    return result;
}

void findLightCoords(int light, HashMap<Integer, Node> nMap) {

    List<Integer> cornerNodes = getCornerNodes(nMap);

    HashMap<Integer, Integer> distancesA = bfs(cornerNodes.getFirst(), nMap);

    Entry<Integer, Integer> longestDistanceA = distancesA.entrySet().stream().sorted(Entry.comparingByValue(Comparator.reverseOrder())).limit(1).toList().getFirst();
    int midDistance = longestDistanceA.getValue()/2;

    int adjacentCorner = -1;

    for (Entry<Integer, Node> entry: nMap.entrySet()){
        int key = entry.getKey();
        Integer dist = distancesA.get(key);
        if (dist != null && dist == midDistance && entry.getValue().count == 2) {
            adjacentCorner = key;
            break;
        }
    }
    if (adjacentCorner == -1) {
        throw new RuntimeException("could not find adjacent corner!");
    }
    HashMap<Integer, Integer> distancesB = bfs(adjacentCorner, nMap);

    int distance1A = distancesA.get(1), distance1B = distancesB.get(1);
    int distance2A = distancesA.get(2), distance2B = distancesB.get(2);
    int distance3A = distancesA.get(3), distance3B = distancesB.get(3);

    nMap.get(1).row = (distance1A + distance1B) / 2;
    nMap.get(1).col =  (midDistance + distance1A - distance1B) / 2;
    nMap.get(2).row = (distance2A + distance2B) / 2;
    nMap.get(2).col =  (midDistance + distance2A - distance2B) / 2;
    nMap.get(3).row = (distance3A + distance3B) / 2;
    nMap.get(3).col =  (midDistance + distance3A - distance3B) / 2;

    int r1 = nMap.get(1).row, r2 = nMap.get(2).row, r3 = nMap.get(3).row;
    int c1 = nMap.get(1).col, c2 = nMap.get(2).col, c3 = nMap.get(3).col;

    int dr21 = r2 - r1, dc21 = c2 - c1;
    int dr31 = r3 - r1, dc31 = c3 - c1;

    // magic numbers are the coordinates given in the puzzle part 2
    int dx21 = 29 - 47, dy21 = 59 - 30;
    int dx31 = 56 - 47, dy31 = 35 - 30;

    // 1. Raw (row, col) for the target light (e.g., 2026)
    int distTargetA = distancesA.get(light);
    int distTargetB = distancesB.get(light);
    int rTarget = (distTargetA + distTargetB) / 2;
    int cTarget = (midDistance + distTargetA - distTargetB) / 2;

    // 2. Find which of the 8 symmetries maps (dr, dc) -> (dx, dy) for both 1->2 and 1->3
    int winningRule = -1;
    for (int rule = 0; rule < 8; rule++) {
        int[] d21 = transform(dr21, dc21, rule);
        int[] d31 = transform(dr31, dc31, rule);
        if (d21[0] == dx21 && d21[1] == dy21 && d31[0] == dx31 && d31[1] == dy31) {
            winningRule = rule;
            break;
        }
    }
    if (winningRule == -1) {
        throw new RuntimeException("No matching rotation/flip found!");
    }

    // 3. Compute the constant translation (tx, ty) using light 1 -> (47, 30)
    int[] t1 = transform(r1, c1, winningRule);
    int tx = 47 - t1[0];
    int ty = 30 - t1[1];

    // 4. Apply the same rule and shift to the target light (2026)
    int[] tTarget = transform(rTarget, cTarget, winningRule);
    int finalX = tTarget[0] + tx;
    int finalY = tTarget[1] + ty;

    nMap.get(light).row = finalX;
    nMap.get(light).col = finalY;
}

int[] transform(int r, int c, int rule) {
    return switch (rule) {
        case 0 -> new int[]{ r,  c};
        case 1 -> new int[]{ r, -c};
        case 2 -> new int[]{-r,  c};
        case 3 -> new int[]{-r, -c};
        case 4 -> new int[]{ c,  r};
        case 5 -> new int[]{ c, -r};
        case 6 -> new int[]{-c,  r};
        case 7 -> new int[]{-c, -r};
        default -> throw new IllegalArgumentException("Invalid rule: " + rule);
    };
}

List<Integer> getCornerNodes(HashMap<Integer, Node> nMap){
    List<Integer> cornerNodes = new ArrayList<>();

    for (Entry<Integer, Node> entry : nMap.entrySet()) {
        if (entry.getValue().count == 2) {
            cornerNodes.add(entry.getKey());
        }
        if (cornerNodes.size() == 4) break;
    }

    return cornerNodes;
}


HashMap<Integer, Integer> bfs(int root, HashMap<Integer, Node> nMap){
    Queue<Integer> queue = new ArrayDeque<>();
    HashMap<Integer, Integer> visited = new HashMap<>(); // Entry<Node,Distance>
    queue.add(root);
    visited.putIfAbsent(root, 0); // Start so distance == 0

    int distance;
    int current;
    while (!queue.isEmpty()){
        current = queue.poll();
        distance = visited.get(current) + 1;
        for (int next : nMap.get(current).connections) {
            if (visited.containsKey(next)) continue;

            queue.add(next);
            visited.putIfAbsent(next, distance);
        }
    }

    return visited;
}