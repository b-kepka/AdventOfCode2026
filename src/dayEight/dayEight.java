void main() throws IOException {
    Path path = Path.of("src/dayEight/input.txt");
    String input = Files.readString(path);
    String testInput = """
            Seed: abcde
            "Password start: 60
            "Password length: 8""";

    // Test input:
    Information testInfo = getInfo(testInput);
    System.out.println("Password is: |"+FindPassword(testInfo)+"|");

    // Part 1 solved:
    Information info = getInfo(input);
    System.out.println("Password is: |"+FindPassword(info)+"|");

    // Part 2: "You need to add 100,000,000,000,000 to the "Password start" value."
    System.out.println("Password is: |"+FindPassword2(info)+"|");
}
record Information(String seed, int pwStart, int pwLength){}
Information getInfo(String input){
    String[] arr = input.split("\n");

    String[] seedArr = arr[0].split(" ");
    String[] startArr = arr[1].split(" ");
    String[] lenArr = arr[2].split(" ");

    String seed = seedArr[seedArr.length-1];
    int pwStart = Integer.parseInt(startArr[startArr.length-1]);
    int pwLength = Integer.parseInt(lenArr[lenArr.length-1]);

    return new Information(seed, pwStart, pwLength);
}
String FindPassword(Information information){
    StringBuilder builder = new StringBuilder(information.seed());
    int counter = 1;
    while (builder.length() < (information.pwStart() + information.pwLength())) {
        builder = AppendAlgorithm(builder, counter);
        counter++;
    }
    StringBuilder password = new StringBuilder();
    for (int i = -1; i < information.pwLength()-1; i++) {
        password.append(builder.charAt(information.pwStart()+i));
    }
    return password.toString();
}
StringBuilder AppendAlgorithm(StringBuilder builder, int n) {
    StringBuilder toAppend = new StringBuilder();
    for (int i = -1; i < n-1; i++) {
        toAppend.append(builder.charAt(n+i));
    }
    builder.append(toAppend.reverse());
    return builder;
}

String FindPassword2(Information information){
    String seed = information.seed();
    long length = seed.length();
    long pwStart = 100_000_000_000_000L + Integer.toUnsignedLong(information.pwStart());
    long counter = 1L;
    while (length < pwStart + information.pwLength()) {
        length += counter;
        counter++;
    }
    long maxStep = counter - 1;
    StringBuilder password = new StringBuilder();
    for (int i = -1; i < information.pwLength()-1; i++) {
        long idx = pwStart+i;
        password.append(charAt(seed, idx, maxStep, length));
    }
    return password.toString();
}
char charAt(String seed, long idx, long step, long curLen) {
    while (idx >= seed.length() && step >= 1) {
        long prevLen = curLen - step;
        if (idx >= prevLen){
            long offset = idx - prevLen;
            idx = (step - 1) + (step - 1) - offset;
        }
        curLen = prevLen;
        step--;
    }
    return seed.charAt((int) idx);
}