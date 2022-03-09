// Skeletal program for the "Image Threshold" assignment
// Written by:  Minglun Gong

import java.util.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.*;
import java.awt.geom.*;
import java.io.*;
import javax.imageio.*;

// Main class
public class ImageThreshold extends Frame implements ActionListener {
	BufferedImage input;
	int width, height;
	TextField texThres, texOffset;
	ImageCanvas source, target;
	PlotCanvas2 plot;
	// Constructor
	public ImageThreshold(String name) {
		super("Image Histogram");
		// load image
		try {
			input = ImageIO.read(new File(name));
		}
		catch ( Exception ex ) {
			ex.printStackTrace();
		}
		width = input.getWidth();
		height = input.getHeight();
		// prepare the panel for image canvas.
		Panel main = new Panel();
		source = new ImageCanvas(input);
		plot = new PlotCanvas2(256, 200);
		target = new ImageCanvas(width, height);
		//target.copyImage(input);
                target.resetImage(input);
		main.setLayout(new GridLayout(1, 3, 10, 10));
		main.add(source);
		main.add(plot);
		main.add(target);
		// prepare the panel for buttons.
		Panel controls = new Panel();
		controls.add(new Label("Threshold:"));
		texThres = new TextField("128", 2);
		controls.add(texThres);
		Button button = new Button("Manual Selection");
		button.addActionListener(this);
		controls.add(button);
		button = new Button("Automatic Selection");
		button.addActionListener(this);
		controls.add(button);
		button = new Button("Otsu's Method");
		button.addActionListener(this);
		controls.add(button);
		controls.add(new Label("Offset:"));
		texOffset = new TextField("10", 2);
		controls.add(texOffset);
		button = new Button("Adaptive Mean-C");
		button.addActionListener(this);
		controls.add(button);
		// add two panels
		add("Center", main);
		add("South", controls);
		addWindowListener(new ExitListener());
		setSize(width*2+400, height+100);
		setVisible(true);
		plotHistogram(source.image);
	}
	class ExitListener extends WindowAdapter {
		public void windowClosing(WindowEvent e) {
			System.exit(0);
		}
	}
	// Action listener for button click events
	public void actionPerformed(ActionEvent e) {
		// example -- compute the average color for the image
		if ( ((Button)e.getSource()).getLabel().equals("Manual Selection") ) {
			int threshold;
			try {
				threshold = Integer.parseInt(texThres.getText());
			} catch (Exception ex) {
				texThres.setText("128");
				threshold = 128;
			}
			plot.clearObjects();
			plot.addObject(new VerticalBar(Color.BLACK, threshold, 100));
		}
	}

	private int getMax(int[][] histogram) {
		int[] maxValues = new int[] {0,0,0};
		for (int i = 0; i < histogram[0].length; i++) {
			maxValues[0] = Math.max(maxValues[0], histogram[0][i]);
			maxValues[1] = Math.max(maxValues[1], histogram[1][i]);
			maxValues[2] = Math.max(maxValues[2], histogram[2][i]);
		}
		return Math.max(maxValues[0], Math.max(maxValues[1], maxValues[2]));
	}

	public void plotHistogram(BufferedImage img) {
		int[][] histogram = generateHistogram(img);
		plot.clearObjects();
		double scale = getMax(histogram) > 200 ? 200 * 1.0 / getMax(histogram) : 1;
			for (int i = 0; i < histogram.length; i++) {
				for(int j = 0; j < histogram[i].length - 1; j++){
					if(histogram[i][j] != 0){
						int y0 = (int) Math.round(histogram[i][j] * scale);
						int y1 = (int) Math.round(histogram[i][j+1] * scale);
						if(i == 0){
							plot.addObject(new LineSegment(Color.RED, j, y0, j+1, y1));
						}
						else if(i == 1){
							plot.addObject(new LineSegment(Color.GREEN, j, y0, j+1, y1));

						}
						else if(i == 2){
							plot.addObject(new LineSegment(Color.BLUE, j, y0, j+1, y1));

						}
					}
				}
			}
	}

	private int[][] generateHistogram(BufferedImage img) {
		int[][] h = new int[3][256];
		for(int i = 0; i < height; i++){
			for (int j = 0; j < width; j++) {
				h[0][new Color(img.getRGB(j, i)).getRed()]++;
				h[1][new Color(img.getRGB(j, i)).getGreen()]++;
				h[2][new Color(img.getRGB(j, i)).getBlue()]++;
			}
		}
		return h;
	}

	public static void main(String[] args) {
		new ImageThreshold(args.length==1 ? args[0] : "fingerprint.png");
	}
}
