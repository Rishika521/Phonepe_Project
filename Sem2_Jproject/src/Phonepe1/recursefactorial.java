package Phonepe1;

public class recursefactorial {
	public static int factorial(int x) {
		if(x > 1) {
			return x * factorial(x-1);
		}
		else {
			return 1;
		}
	}

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		System.out.println("Factorial: "+factorial(5));  
		

	}

}
