package com.kukiage.client.client.math;
public class PercentCoordinater {
	int screen_width;
	int screen_height;

	public PercentCoordinater(int screen_width, int screen_height) {
		this.screen_width = screen_width;
		this.screen_height = screen_height;
	}

	public int x(int x_percent) {
		return x_percent * screen_width / 100;
	}

	public int y(int y_percent) {
		return y_percent * screen_height / 100;
	}

	public int cx(int width_px) {
		return x(50) - width_px / 2;
	}
	public int cy(int width_py) {
		return y(50) - width_py / 2;
	}

	public void onScreenResize(int screen_width, int screen_height) {
		this.screen_width = screen_width;
		this.screen_height = screen_height;
	}
}
