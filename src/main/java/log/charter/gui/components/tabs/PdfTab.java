package log.charter.gui.components.tabs;

import static java.lang.Math.pow;

import java.awt.Graphics;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JPanel;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;

import log.charter.gui.components.containers.CharterScrollPane;
import log.charter.io.Logger;
import log.charter.services.CharterContext;
import log.charter.services.CharterContext.Initiable;
import log.charter.services.mouseAndKeyboard.KeyboardHandler;

public class PdfTab extends CharterScrollPane implements Initiable {
	private static class PdfPanel extends JPanel implements MouseWheelListener, MouseMotionListener, MouseListener {
		private static final long serialVersionUID = -7093777781173090719L;

		private KeyboardHandler keyboardHandler;

		private String path;
		private PDDocument pdDocument;
		private PDFRenderer pdfRenderer;
		private List<Integer> pageHeights;
		private final Map<Integer, BufferedImage> renderedPages = new HashMap<>();

		private double dragFromY;
		private int dragFromMouseY;

		private double y;
		private int scalePower = 0;
		private double scale = 1;

		public PdfPanel() {
			super();

			addMouseListener(this);
			addMouseWheelListener(this);
			addMouseMotionListener(this);
		}

		@Override
		public void paint(final Graphics g) {
			if (pdfRenderer == null) {
				return;
			}

			final int x0 = getWidth() / 2;
			int y = (int) (this.y * scale);

			int page = 0;
			while (page < pdDocument.getNumberOfPages() && y + pageHeights.get(page) * scale <= 0) {
				y += pageHeights.get(page) * scale;
				page++;
			}

			while (page < pdDocument.getNumberOfPages() && y < getHeight()) {
				try {
					if (!renderedPages.containsKey(page)) {
						renderedPages.put(page, pdfRenderer.renderImage(page, (float) scale));
					}

					final BufferedImage pageImage = renderedPages.get(page);
					final int x = x0 - pageImage.getWidth() / 2;
					g.drawImage(pageImage, x, y, null);

					page++;
					y += pageImage.getHeight() + 1;
				} catch (final IOException e) {
					e.printStackTrace();
					clearDocument();
					return;
				}
			}
		}

		private void clearDocument() {
			if (pdDocument == null) {
				return;
			}

			try {
				pdDocument.close();
			} catch (final IOException e) {
				Logger.error("Couldn't close previous document", e);
			}
			path = null;
			pdDocument = null;
			pdfRenderer = null;

			pageHeights.clear();
			renderedPages.clear();

			y = 0;
		}

		private void calculatePageHeights() {
			pageHeights = new ArrayList<>();
			for (int i = 0; i < pdDocument.getNumberOfPages(); i++) {
				pageHeights.add((int) pdDocument.getPage(i).getCropBox().getHeight());
			}
		}

		public void setDocument(final File file) {
			clearDocument();

			try {
				path = file.getAbsolutePath();
				pdDocument = Loader.loadPDF(file);
				pdfRenderer = new PDFRenderer(pdDocument);
				calculatePageHeights();
			} catch (final IOException e) {
				path = null;
				pdDocument = null;
				pdfRenderer = null;
				Logger.error("Couldn't load document from " + file.getPath(), e);
			}
		}

		@Override
		public void mouseWheelMoved(final MouseWheelEvent e) {
			double scrolls = -e.getPreciseWheelRotation();
			if (keyboardHandler.shift()) {
				scrolls *= 4;
			}

			if (!keyboardHandler.ctrl()) {
				y += scrolls / scale * 10;
			} else {
				scalePower += scrolls;
				scale = pow(1.05, scalePower);
				renderedPages.clear();
			}
		}

		@Override
		public void mouseDragged(final MouseEvent e) {
			y = dragFromY + (e.getY() - dragFromMouseY) / scale;
		}

		@Override
		public void mouseMoved(final MouseEvent e) {
		}

		@Override
		public void mouseClicked(final MouseEvent e) {
		}

		@Override
		public void mousePressed(final MouseEvent e) {
			dragFromY = y;
			dragFromMouseY = e.getY();
		}

		@Override
		public void mouseReleased(final MouseEvent e) {
		}

		@Override
		public void mouseEntered(final MouseEvent e) {
		}

		@Override
		public void mouseExited(final MouseEvent e) {
		}
	}

	private static final long serialVersionUID = 1L;

	private CharterContext charterContext;

	private final PdfPanel panel;

	public PdfTab() {
		this(new PdfPanel());
	}

	private PdfTab(final PdfPanel panel) {
		super(panel);

		this.panel = panel;
	}

	@Override
	public void init() {
		charterContext.initObject(panel);
	}

	public void setDocument(final File file) {
		panel.setDocument(file);
	}

	public String getPath() {
		return panel.path;
	}

	public double getPositionY() {
		return panel.y;
	}

	public int getScalePower() {
		return panel.scalePower;
	}

	public void setPdf(final String path, final double y, final int scalePower) {
		if (path == null) {
			return;
		}

		setDocument(new File(path));
		if (panel.pdDocument != null) {
			panel.y = y;
			panel.scalePower = scalePower;
		}
	}
}
