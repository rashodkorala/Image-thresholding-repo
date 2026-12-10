# Image Thresholding (Java)

Interactive Java desktop app that converts images to black and white using several thresholding methods, written from scratch with `java.awt` and no image-processing libraries. Built for COMP 3301 (Visual Computing and Applications) at Memorial University of Newfoundland, starting from the course's skeleton code.

## Features

- **Histogram plot** of the loaded image, per colour channel
- **Manual selection**: apply a threshold typed in by the user
- **Automatic selection**: iterative threshold selection per channel (repeatedly averages the two pixel groups until the threshold settles)
- **Otsu's method**: picks the threshold that best separates dark and light pixels
- **Adaptive Mean-C**: thresholds each pixel against the mean of its neighbourhood minus an offset, which handles uneven lighting

## Files

| File | Purpose |
| --- | --- |
| `ImageThreshold.java` | Main window, histogram, and all thresholding methods |
| `ImageCanvas.java` | Image display component |
| `PlotCanvas2.java` | Histogram plotting component |
| `fingerprint.png`, `baboon.png`, `signal_hill.png` | Sample images |

## Run

```bash
javac *.java
java ImageThreshold fingerprint.png
```

Any PNG path can be passed as the argument.
