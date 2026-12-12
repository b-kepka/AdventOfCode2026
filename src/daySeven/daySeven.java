void main(){
    Path path = Path.of("src/daySeven/input.txt");

    String testInput = "A is at 10606,13707\n" +
            "B is +17,-161 from A\n" +
            "C is -91,+60 from D\n" +
            "E is at 10379,13888\n" +
            "G is +0,-0 from H\n" +
            "SHOVEL is between F and C\n" +
            "F is at 9960,13817\n" +
            "D is between E and B";

    HashMap<String, Node> nMap = new HashMap<>();

    try(BufferedReader br = Files.newBufferedReader(path))
    {
        String line;
        String[] splitted;
        while ((line = br.readLine()) != null)
        {
            splitted = line.split(" ");
            if (line.contains(" at ")) {
                String name = splitted[0];
                String[] coordinates = splitted[3].split(",");
                int x = Integer.parseInt(coordinates[0]);
                int y = Integer.parseInt(coordinates[1]);

                if (nMap.containsKey(name)){
                    nMap.get(name).rules.add(new FixedRule(x, y));
                } else {
                    nMap.putIfAbsent(name, new Node(new FixedRule(x, y)));
                }
                System.out.println(name + " FIXED " + x + ", " + y);
            } else if (line.contains(" from ")) {
                String name = splitted[0];
                String[] coordinates = splitted[2].split(",");
                int x = Integer.parseInt(coordinates[0]);
                int y = Integer.parseInt(coordinates[1]);

                String from = splitted[4];

                if (nMap.containsKey(name)){
                    nMap.get(name).rules.add(new OffsetRule(from, x, y));
                } else {
                    nMap.putIfAbsent(name, new Node(new OffsetRule(from, x, y)));
                }
                System.out.println(name + " OFFSET " + x + ", " + y);
            } else if (line.contains(" between ")) {
                String name = splitted[0];

                String prev = splitted[3];
                String next = splitted[5];

                if (nMap.containsKey(name)){
                    nMap.get(name).rules.add(new MidpointRule(prev, next));
                } else {
                    nMap.putIfAbsent(name, new Node(new MidpointRule(prev, next)));
                }
                System.out.println(name + " MIDPOINT " + prev + ", " + next);
            }
        }
    } catch (IOException e) {
        e.printStackTrace();
    }

//    // Test:
//    parseInstructions(testInput, nMap);
//    System.out.println(nMap.get("SHOVEL").findCoords(nMap));

    // Part 1 solved:
    System.out.println(nMap.get("SHOVEL").findCoords(nMap));

//    // Part 2 solved: NOT YET!
}

static void parseInstructions(String test, HashMap<String, Node> nMap) {
    if (test == null || test.isBlank()) {
        return;
    }

    String[] lines = test.split("\\R");
    for (String line : lines) {
        if (line.isBlank()) {
            continue;
        }

        String[] splitted = line.trim().split(" ");
        if (line.contains(" at ")) {
            String name = splitted[0];
            String[] coordinates = splitted[3].split(",");
            int x = Integer.parseInt(coordinates[0]);
            int y = Integer.parseInt(coordinates[1]);

            if (nMap.containsKey(name)){
                nMap.get(name).rules.add(new FixedRule(x, y));
            } else {
                nMap.putIfAbsent(name, new Node(new FixedRule(x, y)));
            }
            System.out.println(name + " FIXED " + x + ", " + y);
        } else if (line.contains(" from ")) {
            String name = splitted[0];
            String[] coordinates = splitted[2].split(",");
            int x = Integer.parseInt(coordinates[0]);
            int y = Integer.parseInt(coordinates[1]);

            String from = splitted[4];

            if (nMap.containsKey(name)){
                nMap.get(name).rules.add(new OffsetRule(from, x, y));
            } else {
                nMap.putIfAbsent(name, new Node(new OffsetRule(from, x, y)));
            }
            System.out.println(name + " OFFSET " + x + ", " + y);
        } else if (line.contains(" between ")) {
            String name = splitted[0];

            String prev = splitted[3];
            String next = splitted[5];

            if (nMap.containsKey(name)){
                nMap.get(name).rules.add(new MidpointRule(prev, next));
            } else {
                nMap.putIfAbsent(name, new Node(new MidpointRule(prev, next)));
            }
            System.out.println(name + " MIDPOINT " + prev + ", " + next);
        }
    }
}

record Coords(int x, int y){
    @Override
    public String toString() {
        return "["+x+", "+y+"]";
    }
}
sealed interface Rule permits FixedRule, OffsetRule, MidpointRule{}
record FixedRule(int x, int y) implements Rule{}
record OffsetRule(String fromName, int dx, int dy) implements Rule{}
record MidpointRule(String previousName, String nextName) implements Rule{}
static class Node{
    List<Rule> rules = new ArrayList<>();
    Coords coords;

    public Node(Rule rule){
        rules.add(rule);
    }
    Coords findCoords(HashMap<String, Node> nMap){
        if (coords != null) {
            return coords;
        }

        for (Rule rule : rules){
            switch (rule) {
                case FixedRule(int x, int y) -> {
                    coords = new Coords(x, y);
                    return coords;
                }
                case OffsetRule(String fromName, int dx, int dy) -> {
                    Node nodeFrom = nMap.get(fromName);
                    if (nodeFrom == null){
                        continue;
                    }
                    Coords foundCoords = nodeFrom.findCoords(nMap);
                    if (foundCoords == null){
                        continue;
                    }
                    coords = new Coords(foundCoords.x() + dx, foundCoords.y() + dy);
                    return coords;
                }
                case MidpointRule(String previousName, String nextName) -> {
                    Node prevNode = nMap.get(previousName);
                    Node nextNode = nMap.get(nextName);
                    if (prevNode == null || nextNode == null) {
                        continue;
                    }

                    Coords first = prevNode.findCoords(nMap);
                    Coords second = nextNode.findCoords(nMap);
                    if (first == null || second == null) {
                        continue;
                    }

                    int x = (first.x() + second.x()) / 2;
                    int y = (first.y() + second.y()) / 2;
                    coords = new Coords(x, y);
                    return coords;
                }
            }
        }
        return coords;
    }
}