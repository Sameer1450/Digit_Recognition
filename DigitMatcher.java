/*
 /*
 * The DigitMatcher class implements logic to identify unlabeled digits.
 *
 * Implemented by:
 * @author Sameer Mansuri
 *
 * Based on starter code provided by:
 * Ana Paula Centeno, Tom Swope
 */
public class DigitMatcher {

	/* Array holding the dataset of training digits */
	private Digit[] digits;

	/*
	 * Constructor 
	 * Initializes the digits array with digits from a file
	 * @param file containing the digits
	 * 
	 * File format:
	 * Each line in the file represents one handwritten digit.
	 * Each of these handwritten digits has a label, which notates the 
	 * number that the digit represents, and the 784 pixels from a 28x28 image 
	 * in a single row of comma separated values. 
	 * 
	 * The data for the digit is represented by the comma separated values.
	 *    - The first value specifies that the digit's lable. 
	 *    - The next 784 values represent pixels. A 0 means that the pixel is white; a 1 means that the pixel is black.
	 * 
	 */
	public DigitMatcher(String trainingInputFile)  {
		StdIn.setFile(trainingInputFile);
		int n = StdIn.readInt();
		digits = new Digit[n];
		for (int i = 0; i < n; i++) {
			String[] values = StdIn.readString().split(",");
			int label = Integer.parseInt(values[0]);
			int[] pixels = new int[784];
			for (int j = 0; j < 784; j++) {
				pixels[j] = Integer.parseInt(values[j + 1]) == 0 ? 0 : 1;
			}
			digits[i] = new Digit(label, pixels);
		}
	}

	/*
	 * Computes how similar the parameter digit is to every digit in the digits array.
	 * 
	 * The similarity is calculated by taking the difference (percentage of pixels) 
	 * between the two digits. USE the computeSimilarity method from the Digit class.
	 *
	 * @param digit is the test digit that needs to be identified. 
	 */
	public void computeSimilarity ( Digit digit ) {
		for (Digit d : digits) {
			d.computeSimilarity(digit);
		}
	}

	/*
	 * Assumes computeSimilarity() has been called to calculate the similaty between
	 * a test/unknown digit and every digit in the digits array.
	 * 
	 * Returns the Digit from the dataset that is most similar to the parameter 
	 * digit of computeSimilarity().
	 * 
	 * The most similar digit has the largest similarity value.
	 * 
	 */
	public Digit mostSimilar() {
		Digit mostSimilar = digits[0];
		for (Digit d : digits) {
			if (d.getSimilarity() > mostSimilar.getSimilarity()) {
				mostSimilar = d;
			}
		}
		return mostSimilar;
	}

	/*
	 * Find the Digit from the digits array with the greatest similarity
	 * between the indices [l, h].
	 * 
	 * @param low lowest array index to consider during the search
	 * @param high highest array index to consider during the search
	 * @return the index (from digits array) of the Digit with greatest similarity.
	 */
	public int findGreatestSimilarity (int low, int high) {
		int bestIndex = low;
		for (int i = low + 1; i <= high; i++) {
			if (digits[i].getSimilarity() > digits[bestIndex].getSimilarity()) {
				bestIndex = i;
			}
		}
		return bestIndex;
	}

	/*
	 * Assumes computeSimilarity() has been called to calculate the similarity between
	 * a digit and every digit in the dataset of digits.
	 * 
	 * Rank the Digits in the digits dataset by similarity.
	 * 
	 * Reorders the digits dataset to contain the most similar digit at index 0, 
	 * the next most similar at index 1 and so on.
	 * 
	 * for each index i in the digits dataset
	 * 	   find the most similar digit between index i and the end of the array
	 *     swap digit at index i with the digit at the index where the most similar digit lies
	 */
	public void rankBySimilarity() {
		for (int i = 0; i < digits.length; i++) {
			int maxIdx = findGreatestSimilarity(i, digits.length - 1);
			Digit temp = digits[i];
			digits[i] = digits[maxIdx];
			digits[maxIdx] = temp;
		}
	}

	/*
	 * Depends on rankBySimilarity()
	 * 
	 * Steps: 
	 * 1. Find the k nearest neighbors based on similarity (k first items in digits array).
	 * 2. Of the k neighbors, finds the label that appears most often.
	 * 
	 * @param k 
	 * @return the label that occurs the most within the first k objects in digits.
	 */
	public int kNearestNeighbors (int k) {
		int[] freq = new int[10];
		for (int i = 0; i < k; i++) {
			freq[digits[i].getLabel()]++;
		}
		int maxLabel = 0;
		for (int i = 1; i < 10; i++) {
			if (freq[i] > freq[maxLabel]) {
				maxLabel = i;
			}
		}
		return maxLabel;
	}

	/*
	 * Depends on rankBySimilarity()
	 * 
	 * 1. Find the k nearest neighbors based on similarity.
	 * 2. For each of the k neighbors, compute the votes (based on similarity).
	 * 3. Find the label with the highest confidence level.
	 * 
	 * @param k 
	 * @return the label that occurs the most within the first k objects in digits.
	 */
	public int weightedKNearestNeighbors (int k) {
		double[] weights = new double[10];
		for (int i = 0; i < k; i++) {
			int label = digits[i].getLabel();
			weights[label] += digits[i].getSimilarity();
		}
		int bestLabel = 0;
		for (int i = 1; i < 10; i++) {
			if (weights[i] > weights[bestLabel]) {
				bestLabel = i;
			}
		}
		return bestLabel;
	}


	/*
	 * Returns the dataset of digits. (DO NOT REMOVE)
	 */
	public Digit[] getDigits() {
		return digits;
	}

	/*
	 * Prints the dataset of digits. (DO NOT REMOVE)
	 */
	public void printDigits() {
		for ( Digit digit : digits ) {
			System.out.println("Label: " + digit.getLabel());
			digit.printPixels();
			System.out.println();
		}
	}
}
