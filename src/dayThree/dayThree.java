void main(){
    Path path = Path.of("src/dayThree/input.txt");
    Map<Integer, List<Integer>> forest = new HashMap<>();

    // Test
    String test1 = "#...#\n" +
            ".....\n" +
            ".....\n" +
            ".....\n" +
            "#...#";
    String test2 = "#...#\n" +
            ".....\n" +
            "..#.#\n" +
            ".....\n" +
            "#.#.#";
    String test3 = "#.#.#\n" +
            ".....\n" +
            "#.#.#\n" +
            ".....\n" +
            "#.#.#";
    String test4 = "#####\n" +
            "#####\n" +
            "#####\n" +
            "#####\n" +
            "#####";

    forest = populate(test1);
    System.out.println("Test1 = "+squareCount(forest));


    forest = populate(test2);
    System.out.println("Test2 = "+squareCount(forest));

    forest = populate(test3);
    System.out.println("Test3 = "+squareCount(forest));

    forest = populate(test4);
    System.out.println("Test4 = "+squareCount(forest));

    // Prod
    forest = populate(path);
    System.out.println("Official= "+squareCount(forest));

    System.out.println("Official with rotation (part 2)= "+squareCountRotated(forest));
}

int squareCount(Map<Integer, List<Integer>> grid) {
    int result = 0;

    for (Map.Entry<Integer, List<Integer>> entry : grid.entrySet()) {
        int r1 = entry.getKey();
        List<Integer> topCols = entry.getValue();

        for (int i = 0; i < topCols.size(); i++) {
            for (int j = i + 1; j < topCols.size(); j++) {
                int c1 = topCols.get(i);
                int c2 = topCols.get(j);
                int side = c2 - c1;
                int r2 = r1 + side;

                List<Integer> bottomCols = grid.get(r2);
                if (bottomCols != null && hasCol(bottomCols, c1) && hasCol(bottomCols, c2)) {
                    result++;
                }
            }
        }
    }

    return result;
}
int squareCountRotated(Map<Integer, List<Integer>> grid) {
    List<int[]> points = new ArrayList<>();
    for (Map.Entry<Integer, List<Integer>> entry : grid.entrySet()) {
        int r = entry.getKey();
        for (int c : entry.getValue()) {
            points.add(new int[]{r, c});
        }
    }

    int matches = 0;
    int n = points.size();

    for (int i = 0; i < n; i++) {
        int r1 = points.get(i)[0];
        int c1 = points.get(i)[1];

        for (int j = 0; j < n; j++) {
            if (i == j) {
                continue;
            }

            int r2 = points.get(j)[0];
            int c2 = points.get(j)[1];

            int dr = r2 - r1;
            int dc = c2 - c1;

            int r3 = r2 - dc;
            int c3 = c2 + dr;
            int r4 = r1 - dc;
            int c4 = c1 + dr;

            if (hasPoint(grid, r3, c3) && hasPoint(grid, r4, c4)) {
                matches++;
            }
        }
    }

    return matches / 4;
}

private boolean hasPoint(Map<Integer, List<Integer>> grid, int r, int c) {
    List<Integer> cols = grid.get(r);
    return cols != null && Collections.binarySearch(cols, c) >= 0;
}

private boolean hasCol(List<Integer> sortedCols, int target) {
    return Collections.binarySearch(sortedCols, target) >= 0;
}

Map<Integer, List<Integer>> populate(Path path) {
    Map<Integer, List<Integer>> result = new HashMap<>();
    int row = 0;
    int col = 0;

    try (BufferedReader br = Files.newBufferedReader(path)) {
        char[] buffer = new char[1024];
        int charsRead;
        while ((charsRead = br.read(buffer)) != -1) {
            for (int i = 0; i < charsRead; i++) {
                char ch = buffer[i];
                if (ch == '\n') {
                    row++;
                    col = 0;
                } else if (ch != '\r') {
                    if (ch == '#') {
                        result.computeIfAbsent(row, k -> new ArrayList<>()).add(col);
                    }
                    col++;
                }
            }
        }
    } catch (IOException e) {
        System.out.println(e.getMessage());
    }

    return result;
}

Map<Integer, List<Integer>> populate(String text) {
    Map<Integer, List<Integer>> result = new HashMap<>();
    int row = 0;
    int col = 0;

    for (int i = 0; i < text.length(); i++) {
        char ch = text.charAt(i);
        if (ch == '\n') {
            row++;
            col = 0;
        } else if (ch != '\r') {
            if (ch == '#') {
                result.computeIfAbsent(row, k -> new ArrayList<>()).add(col);
            }
            col++;
        }
    }

    return result;
}