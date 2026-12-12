void main() throws IOException {
    Path path = Path.of("src/dayFive/input.txt");
    String input = Files.readString(path);
    String[] buttons = input.split(" ");


    // test values
    String testInput = "[9] [*9] [/2] [1->9] [oct] [bksp]";
    String[] testButtons = testInput.split(" ");
    Microwave testMicrowave = new Microwave(testButtons);
    testMicrowave.PopulateTwo();
    System.out.println(testMicrowave.countSumOfReachables());

    // Part 1:
    Microwave mc = new Microwave(buttons);
    mc.PopulateTwo();
    System.out.println(mc.countSumOfReachables());
}

static class Microwave {
    private record Button(String type, int a, int b) {}
    List<Button> btns;
    Set<Integer> reachable;

    public Microwave(String[] buttonsAllowed){
        btns = new ArrayList<>();
        reachable = new HashSet<>();
        for (String s : buttonsAllowed){
            List<Integer> splitted = Arrays.stream(s.split("\\D+")).filter(str -> !str.isEmpty()).map(Integer::parseInt).toList();

            if (s.contains("->")){
                btns.add(new Button("Replace", splitted.getFirst(), splitted.get(1)));
                continue;
            }
            if (s.contains("/")){
                btns.add(new Button("Divide", splitted.getFirst(), 0));
                continue;
            }
            if (s.contains("*")){
                btns.add(new Button("Multiply", splitted.getFirst(), 0));
                continue;
            }
            if (s.contains("oct")){
                btns.add(new Button("Octal", 0, 0));
                continue;
            }
            if (s.contains("bksp")){
                btns.add(new Button("Bksp", 0, 0));
                continue;
            }
            btns.add(new Button("Append", splitted.getFirst(), 0));
        }

        Populate();
    }

    int Append(int current, int a) {
        // [A]
        String display = String.valueOf(current);
        if (display.equals("0")){
            display = String.valueOf(a);
        } else {
            display += String.valueOf(a);
        }
        return Integer.parseInt(display);
    }
    int Multiply(int current, int a) {
        // [*A]
        return current*a;
    }
    int Divide(int current, int a) {
        // [/A]
        return current/a;
    }
    int Replace(int current, int a, int b) {
        // [A->B]
        String display = String.valueOf(current);
        display = display.replace(String.valueOf(a), String.valueOf(b));
        return Integer.parseInt(display);
    }
    int toOctal(int current){
        // [oct]
        String display = Integer.toOctalString(current);
        return Integer.parseInt(display);
    }
    int backspace(int current){
        // [bksp]
        String display = String.valueOf(current);
        if (display.length() == 1) {
            display = "0";
        } else {
            display = display.substring(0, display.length()-1);
        }
        return Integer.parseInt(display);
    }

    int ApplyButton(int currValue, Button btn) {
//        System.out.println("Btn:"+btn.type+" ="+btn.a+"| "+btn.b);
        return switch (btn.type) {
            case "Append" -> Append(currValue, btn.a);
            case "Multiply" -> Multiply(currValue, btn.a);
            case "Divide" -> Divide(currValue, btn.a);
            case "Replace" -> Replace(currValue, btn.a, btn.b);
            case "Octal" -> toOctal(currValue);
            case "Bksp" -> backspace(currValue);
            default -> 0;
        };
    }
    int ApplyButtonTwo(int currValue, Button btn) {
//        System.out.println("Btn:"+btn.type+" ="+btn.a+"| "+btn.b);
        int res = switch (btn.type) {
            case "Append" -> Append(currValue, btn.a);
            case "Multiply" -> Multiply(currValue, btn.a);
            case "Divide" -> Divide(currValue, btn.a);
            case "Replace" -> Replace(currValue, btn.a, btn.b);
            case "Octal" -> toOctal(currValue);
            case "Bksp" -> backspace(currValue);
            default -> 0;
        };

        return res > 9999 ? currValue : res;
    }

    void Populate() {
        Set<Integer> currentFrontier = new HashSet<>();
        currentFrontier.add(0);
        reachable.add(0);

        for (int i = 0; i < 3; i++) {
            Set<Integer> nextFrontier = new HashSet<>();
            for (Integer num : currentFrontier){
                for (Button btn : btns){
                    int currentResult = ApplyButton(num, btn);
//                    System.out.println(currentResult);
                    reachable.add(currentResult);
                    nextFrontier.add(currentResult);
                }
            }
            currentFrontier = nextFrontier;
        }
    }
    void PopulateTwo() {
        reachable.clear();
        Queue<Integer> queue = new ArrayDeque<>();
        queue.add(0);
        reachable.add(0);
        while (!queue.isEmpty()) {
            int curr = queue.poll();
            for (Button btn : btns){
                int currentResult = ApplyButtonTwo(curr, btn);
//              System.out.println(currentResult);
                if (!reachable.contains(currentResult)){
                    reachable.add(currentResult);
                    queue.offer(currentResult);
                }
            }
        }
    }

    int countSumOfReachables(){
//        for (Button b: btns){
//            System.out.println("Btn:"+b.type+" a="+b.a+" b="+b.b);
//        }


        int result = 0;
        for (Integer num : reachable){
            result += num;
        }
        return result;
    }
}

/*
i need to get a list of numbers that i can get with at most three button pressess
(my input is the buttons that i can press)
then i sum the numbers and i get my answer.
 */