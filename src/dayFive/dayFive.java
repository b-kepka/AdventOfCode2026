void main(){

}

static class Microwave {
    private Integer value = 0;
    private String display = value.toString();

    void Add(int a) {
        // [A]
        value += a;
        display = value.toString();
    }
    void Multiply(int a) {
        // [*A]
        value *= a;
        display = value.toString();
    }
    void Divide(int a) {
        // [/A]
        value /= a;
        display = value.toString();
    }
    void ChangeDigits(int a, int b) {
        // [A->B]
        display = display.replace(String.valueOf(a), String.valueOf(b));
        value = Integer.parseInt(display);
    }
    void toOctal(){
        // [oct]
        display = Integer.toOctalString(value);
        value = Integer.parseInt(display);
    }
    void backspace(){
        // [bksp]
        display = display.substring(0, display.length()-1);
        value = Integer.parseInt(display);
    }
}

/*
i need to get a list of numbers that i can get with at most three button pressess
(my input is the buttons that i can press)
then i sum the numbers and i get my answer.
 */