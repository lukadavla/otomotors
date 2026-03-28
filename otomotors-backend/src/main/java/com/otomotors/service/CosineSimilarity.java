package com.otomotors.service;

final class CosineSimilarity {

	private CosineSimilarity() {
	}

	static double compute(double[] a, double[] b) {
		if (a.length != b.length || a.length == 0) {
			return Double.NaN;
		}
		double dot = 0;
		double na = 0;
		double nb = 0;
		for (int i = 0; i < a.length; i++) {
			double x = a[i];
			double y = b[i];
			dot += x * y;
			na += x * x;
			nb += y * y;
		}
		if (na == 0 || nb == 0) {
			return Double.NaN;
		}
		return dot / (Math.sqrt(na) * Math.sqrt(nb));
	}
}
