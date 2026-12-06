import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Collectors;

void main() throws IOException {
    Path path = Path.of("src/DayTwo/input.txt");
    String program = Files.readString(path).stripTrailing();

    String test1 = "obbvb";
    String test2 = "roygbv";
    String test3 = "vbgyor";
    String test4 = "vvvvvv";

    String testR1 = "rybryb";
    String testR2 = "vrvbvg";
    String testR3 = "groovyyoyo";
    String testR4 = "roygbvroygbvroygbv";


    System.out.println("Distance: "+Program(test1));
    System.out.println("Distance: "+Program(test2));
    System.out.println("Distance: "+Program(test3));
    System.out.println("Distance: "+Program(test4));
    System.out.println("Distance final: "+Program(program));
    System.out.println("-------");
    System.out.println("Distance rearrange: "+ProgramRearrange(testR1));
    System.out.println("Distance rearrange: "+ProgramRearrange(testR2));
    System.out.println("Distance rearrange: "+ProgramRearrange(testR3));
    System.out.println("Distance rearrange: "+ProgramRearrange(testR4));
    System.out.println("Distance final: "+ProgramRearrange(program));
}

int ProgramRearrange(String program){
    String pattern = "rvbgyo"; // best order?
    String programRearranged = program.chars().mapToObj(c -> (char)c)
            .sorted(Comparator.comparingInt(a -> rank(pattern, a))).map(String::valueOf).collect(Collectors.joining());


    // Main part
    return Program(programRearranged);
}

private static int rank(String pattern, char ch) {
    int idx = pattern.indexOf(ch);
    return (idx == -1) ? Integer.MAX_VALUE : idx;
}

int Program(String program){
    String pattern = "roygbv";
    int distance = -1;
    int current = 0;
    char pC = program.charAt(0);
    while(current < program.length()){
        for(char c: pattern.toCharArray()){
            if(distance == -1) {
                distance = 1;
                continue;
            }

            if (pC == c){
                current++;
                if (current < program.length()) {
                    pC = program.charAt(current);
                } else {
                    break;
                }
            }
            distance++;
        }
    }

    return distance;
}