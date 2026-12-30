package com.phantompowers.compat;

/** Splits a packed ARGB colour into the 0-1 floats 1.20.1's model rendering takes. */
public final class Col {
	private Col() {}

	public static float r(int argb) {
		return (argb >> 16 & 255) / 255f;
	}

	public static float g(int argb) {
		return (argb >> 8 & 255) / 255f;
	}

	public static float b(int argb) {
		return (argb & 255) / 255f;
	}

	public static float a(int argb) {
		return (argb >>> 24) / 255f;
	}

	public static int argb(float r, float g, float b, float a) {
		return (int) (a * 255f + 0.5f) << 24 | (int) (r * 255f + 0.5f) << 16 | (int) (g * 255f + 0.5f) << 8 | (int) (b * 255f + 0.5f);
	}
}
