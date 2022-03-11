// Skeletal program for the "Image Threshold" assignment
// Written by:  Minglun Gong

import java.awt.*;
import java.awt.event.*;
import java.awt.image.*;
import java.io.*;
import java.util.Arrays;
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
		plotHistogram(generateHistogram(source.image));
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
			manualThreshold(new int[] {threshold,threshold,threshold},source.image);
		}else if ( ((Button)e.getSource()).getLabel().equals("Automatic Selection") ) {
			int[] threshold = auto_thresholdForChannel(source.image);
			manualThreshold(threshold,source.image);
		}else if ( ((Button)e.getSource()).getLabel().equals("Otsu's Method") ) {
			int[] i = otsuThreshold(source.image);
			manualThreshold(i,source.image);
		}else if ( ((Button)e.getSource()).getLabel().equals("Adaptive Mean-C") ) {
			int offset;
			try {
				offset = Integer.parseInt(texOffset.getText());
			} catch (Exception ex) {
				texOffset.setText("10");
				offset = 10;
			}
			adaptiveThreshold(offset,source.image);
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

	public int[] otsuThreshold(BufferedImage image) {
		int[][] histogram = generateHistogram(image);
		double[][] probabilty = new double[3][256];
		int[] total = new int[] {0,0,0};
		for (int i = 0; i < histogram[0].length; i++) {
			probabilty[0][i] = (double)histogram[0][i] / (double)(width * height);
			probabilty[1][i] = (double)histogram[1][i] / (double)(width * height);
			probabilty[2][i] = (double)histogram[2][i] / (double)(width * height);
		}
		for (int i = 0; i < histogram[0].length; i++) {
			total[0] += histogram[0][i];
			total[1] += histogram[1][i];
			total[2] += histogram[2][i];
		}
		double[] mean = new double[] {0,0,0};
		double[] variance = new double[] {0,0,0};
		double[] threshold = new double[] {0,0,0};
		double[] maxVariance = new double[] {0,0,0};
		for (int i = 0; i < histogram[0].length; i++) {
			mean[0] += i * probabilty[0][i];
			mean[1] += i * probabilty[1][i];
			mean[2] += i * probabilty[2][i];
		}
		for (int i = 0; i < histogram[0].length; i++) {
			variance[0] += (i - mean[0]) * (i - mean[0]) * probabilty[0][i];
			variance[1] += (i - mean[1]) * (i - mean[1]) * probabilty[1][i];
			variance[2] += (i - mean[2]) * (i - mean[2]) * probabilty[2][i];
		}
		for (int i = 0; i < histogram[0].length; i++) {
			threshold[0] += i * probabilty[0][i] * variance[0];
			threshold[1] += i * probabilty[1][i] * variance[1];
			threshold[2] += i * probabilty[2][i] * variance[2];
		}
		for (int i = 0; i < histogram[0].length; i++) {
			maxVariance[0] = Math.max(maxVariance[0], threshold[0]);
			maxVariance[1] = Math.max(maxVariance[1], threshold[1]);
			maxVariance[2] = Math.max(maxVariance[2], threshold[2]);
		}
		int[] result = new int[3];
		result[0] = (int)Math.round(maxVariance[0]);
		result[1] = (int)Math.round(maxVariance[1]);
		result[2] = (int)Math.round(maxVariance[2]);
		return result;

	}

	public void adaptiveThreshold(int offset,BufferedImage image ) {
		
	}

	public void plotHistogram(int [][]histogram) {
		plot.clearObjects();
		double scale = getMax(histogram) > 200 ? 200 * 1.0 / getMax(histogram) : 1;
			for (int i = 0; i < histogram.length; i++) {
				for(int j = 0; j < histogram[i].length - 1; j++){
					if(histogram[i][j] != 0){
						int y0 = (int) Math.round(histogram[i][j] * scale);
						if(i == 0){
							plot.addObject(new VerticalBar(Color.RED,j,y0 ));
						}
						else if(i == 1){
							plot.addObject(new VerticalBar(Color.GREEN,j,y0));

						}
						else if(i == 2){
							plot.addObject(new VerticalBar(Color.BLUE,j,y0 ));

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

	private void plotVerticleBar(Color color, int position, int length){
 		plot.addObject(new VerticalBar(color, position, length));
	}

	private void manualThreshold(int[] thresholds,BufferedImage img) {
		 int[][] Fred=new int [width][height];
		 int [][] FGreen=new int [width][height];
		 int [][] FBlue=new int [width][height];
		ImageCanvas image = new ImageCanvas(input.getWidth(),input.getHeight());

		for (int i = 0; i <width ; i++) {
			for (int j = 0; j <height ; j++) {
				Color clr=new Color(img.getRGB(i,j));
				if (clr.getRed()<thresholds[0]){
					Fred[i][j]=0;
				}else {
					Fred[i][j] = 255;
				}if (clr.getGreen()<thresholds[1]){
					FGreen[i][j]=0;
				}else {FGreen[i][j]=255;}

				if(clr.getBlue()<thresholds[2]){
						FBlue[i][j]=0;
					}else{
					FBlue[i][j]=255;
				}
				Color newClr=new Color(Fred[i][j],FGreen[i][j],FBlue[i][j]);
				image.image.setRGB(i,j,newClr.getRGB());
			}
		}
		target.resetImage(image.image);
		// int[][] ints = generateHistogram(target.image);
		// plotHistogram(ints);
	
		plot.clearObjects();
		plotVerticleBar(Color.RED, thresholds[0], 120);
		plotVerticleBar(Color.GREEN, thresholds[1], 120);
		plotVerticleBar(Color.BLUE, thresholds[2], 120);

	}
	private int autoThreshold(BufferedImage img) {
		int T = 128;
		int g1tot = 0,g2tot = 0;

		int[][] g1 = new int[width][height];
		int[][] g2 = new int[width][height];

		int prevT=0;
		while((T-prevT)>=0) {

			for (int i = 0; i < width; i++) {
				for (int j = 0; j < height; j++) {
					Color clr = new Color(img.getRGB(i, j));
					int grey = (clr.getRed() + clr.getGreen() + clr.getBlue()) / 3;
					if (grey < T) {
						g1[i][j] = grey;
					} else {
						g2[i][j] = grey;
					}
				/*if (clr.getRed() < T) {
					g1[i][j] = clr.getRed();
				} else {
					Fredg2[i][j] = clr.getRed();
				}
				if (clr.getGreen() < T) {
					FGreeng1[i][j] = clr.getGreen();
				} else {
					FGreeng2[i][j] = clr.getGreen();
				}
				if (clr.getBlue() < T) {
					FBlueg1[i][j] = clr.getBlue();
				} else {
					FBlueg2[i][j] = clr.getBlue();
				}*/
					g1tot = g1tot + g1[i][j];
					g2tot = g2tot + g2[i][j];
				}
			}
			int avgG1 = g1tot / (width * height);
			int avgG2 = g2tot / (width * height);
			prevT=T;
			T=(avgG1 + avgG2)/2;
		}
		return T;
	}

	private int[] auto_thresholdForChannel(BufferedImage img){
		int []chnT=new int[]{0,0,0};
		int RT = 128;
		int GT = 128;
		int BT = 128;

		int Rg1tot = 0,Rg2tot = 0;
		int Gg1tot = 0,Gg2tot = 0;

		int Bg1tot = 0,Bg2tot = 0;
		int[][] Rg1 = new int[width][height];
		int[][] Rg2 = new int[width][height];

		int[][] Gg1 = new int[width][height];
		int[][] Gg2 = new int[width][height];

		int[][] Bg1 = new int[width][height];
		int[][] Bg2 = new int[width][height];


		int RprevT=0;
		int GprevT=0;
		int BprevT=0;
		while((RT-RprevT)>=0) {
			for (int i = 0; i < width; i++) {
				for (int j = 0; j < height; j++) {
					Color clr = new Color(img.getRGB(i, j));
					int grey = clr.getRed();
					if (grey < RT) {
						Rg1[i][j] = grey;
					} else {
						Rg2[i][j] = grey;
					}
				/*if (clr.getRed() < T) {
					g1[i][j] = clr.getRed();
				} else {
					Fredg2[i][j] = clr.getRed();
				}
				if (clr.getGreen() < T) {
					FGreeng1[i][j] = clr.getGreen();
				} else {
					FGreeng2[i][j] = clr.getGreen();
				}
				if (clr.getBlue() < T) {
					FBlueg1[i][j] = clr.getBlue();
				} else {
					FBlueg2[i][j] = clr.getBlue();
				}*/
					Rg1tot = Rg1tot + Rg1[i][j];
					Rg2tot = Rg2tot + Rg2[i][j];
				}
			}
			int RavgG1 = Rg1tot / (width * height);
			int RavgG2 = Rg2tot / (width * height);
			RprevT=RT;
			RT=(RavgG1 + RavgG2)/2;
		}

		while((GT-GprevT)>=0) {
			for (int i = 0; i < width; i++) {
				for (int j = 0; j < height; j++) {
					Color clr = new Color(img.getRGB(i, j));
					int grey = clr.getGreen();
					if (grey < GT) {
						Gg1[i][j] = grey;
					} else {
						Gg2[i][j] = grey;
					}
				/*if (clr.getRed() < T) {
					g1[i][j] = clr.getRed();
				} else {
					Fredg2[i][j] = clr.getRed();
				}
				if (clr.getGreen() < T) {
					FGreeng1[i][j] = clr.getGreen();
				} else {
					FGreeng2[i][j] = clr.getGreen();
				}
				if (clr.getBlue() < T) {
					FBlueg1[i][j] = clr.getBlue();
				} else {
					FBlueg2[i][j] = clr.getBlue();
				}*/
					Gg1tot = Gg1tot + Gg1[i][j];
					Gg2tot = Gg2tot + Gg2[i][j];
				}
			}
			int GavgG1 = Gg1tot / (width * height);
			int GavgG2 = Gg2tot / (width * height);
			GprevT=GT;
			GT=(GavgG1 + GavgG2)/2;
		}
		while((BT-BprevT)>=0) {
			for (int i = 0; i < width; i++) {
				for (int j = 0; j < height; j++) {
					Color clr = new Color(img.getRGB(i, j));
					int grey = clr.getBlue();
					if (grey < BT) {
						Bg1[i][j] = grey;
					} else {
						Bg2[i][j] = grey;
					}
				/*if (clr.getRed() < T) {
					g1[i][j] = clr.getRed();
				} else {
					Fredg2[i][j] = clr.getRed();
				}
				if (clr.getGreen() < T) {
					FGreeng1[i][j] = clr.getGreen();
				} else {
					FGreeng2[i][j] = clr.getGreen();
				}
				if (clr.getBlue() < T) {
					FBlueg1[i][j] = clr.getBlue();
				} else {
					FBlueg2[i][j] = clr.getBlue();
				}*/
					Bg1tot = Bg1tot + Bg1[i][j];
					Bg2tot = Bg2tot + Bg2[i][j];
				}
			}
			int BavgG1 = Bg1tot / (width * height);
			int BavgG2 = Bg2tot / (width * height);
			BprevT=BT;
			BT=(BavgG1 + BavgG2)/2;
		}
		chnT[0]=RT;
		chnT[1]=GT;
		chnT[2]=BT;

		return chnT;
	}




	public static void main(String[] args) {
		new ImageThreshold(args.length==1 ? args[0] : "fingerprint.png");
	}
}
