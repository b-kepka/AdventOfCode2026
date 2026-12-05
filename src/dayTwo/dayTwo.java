void main() throws IOException {
    Path path = Path.of("src/dayTwo/input.txt");
    StringBuilder sb = new StringBuilder();
    String program = Files.readString(path, StandardCharsets.UTF_8);

    String prog1 = "roygbv";
    String prog2 = "vbgyor";
    String prog3 = "vvvvvv";
    String prog4 = "obbvb";
    System.out.println("Distance after the program: "+Program(program));
}

int Program(String program) {
    boolean firstmove = true;
    String pattern = "roygbv";
    int distance = 0;
    int current = 0;
    while (current < program.length()){
        char pC = program.charAt(current);
        for (char c: pattern.toCharArray()) {
            if (firstmove){
                firstmove = false;
                continue;
            }
            System.out.println("Current: "+current+" | distance: "+distance+" | curr. program char = "+program.charAt(current)+" | dist char = "+c);

            if (c == pC) {
                current++;

                if (current >= program.length()){
                    distance++;
                    break;
                }
                pC = program.charAt(current);
                if (pC == '\n')
                {
                    distance++;
                    return distance;
                }
            }
            distance++;
        }
    }


    return distance;
}

// r o y g b v r o y g b v
// 1 2 3 4 5 6 1 2 3 4 5 6
//     ^                 ^