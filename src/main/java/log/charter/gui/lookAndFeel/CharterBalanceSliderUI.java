package log.charter.gui.lookAndFeel;

import static java.lang.Math.abs;
import static java.lang.Math.ceil;
import static log.charter.data.config.GraphicalConfig.inputSize;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

import javax.swing.JSlider;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import log.charter.data.config.ChartPanelColors.ColorLabel;
import log.charter.data.config.Config;
import log.charter.data.config.values.AudioConfig;
import log.charter.util.ColorUtils;

public class CharterBalanceSliderUI extends CharterSliderUI {
	public static class BalanceSliderListener implements ChangeListener, MouseListener {
		public static final int threshold = 10;

		private final JSlider slider;

		private boolean snapToBalanceIfClose = false;
		private boolean changed = false;

		public BalanceSliderListener(final JSlider slider) {
			this.slider = slider;
		}

		@Override
		public void mouseClicked(final MouseEvent e) {
		}

		@Override
		public void mousePressed(final MouseEvent e) {
			snapToBalanceIfClose = abs(AudioConfig.balance) > threshold;
			changed = false;
		}

		@Override
		public void mouseReleased(final MouseEvent e) {
			if (!snapToBalanceIfClose || !changed) {
				return;
			}

			if (abs(AudioConfig.balance) < threshold) {
				slider.setValue(0);
				slider.repaint();
			}
		}

		@Override
		public void mouseEntered(final MouseEvent e) {
		}

		@Override
		public void mouseExited(final MouseEvent e) {
		}

		private void setColorBasedOnBalance() {
			final Color centerColor = ColorLabel.AUDIO_BALANCE_CENTER.color();
			final Color limitColor = ColorLabel.AUDIO_BALANCE_LIMIT.color();
			final Color color = ColorUtils.mixSquared(centerColor, limitColor, abs(AudioConfig.balance / 100.0));
			slider.setForeground(color);
		}

		@Override
		public void stateChanged(final ChangeEvent e) {
			snapToBalanceIfClose |= abs(AudioConfig.balance) > threshold;
			changed = true;

			AudioConfig.balance = slider.getValue();
			Config.markChanged();
			System.out.println("Balance: " + (AudioConfig.balance < 0 ? -AudioConfig.balance + "% L"
					: AudioConfig.balance > 0 ? AudioConfig.balance + "% R" : "center"));
			setColorBasedOnBalance();
		}
	}

	private void paintHorizontal(final Graphics2D g2d) {
		final int trackWidth = trackWidth();
		final int x = (int) (trackRect.getCenterX() - trackWidth / 2);

		final int y1 = (int) trackRect.getCenterY();
		final int y0 = y1 - trackWidth * 2;

		g2d.setColor(ColorLabel.BASE_BORDER.color());
		g2d.fillRect(x, y0, trackWidth, y1 - y0);

		final int fontSize = (int) ceil(inputSize * 0.4);
		final int labelsY = (int) trackRect.getCenterY() - inputSize / 4;
		g2d.setFont(new Font(Font.MONOSPACED, 0, fontSize));
		g2d.setColor(ColorLabel.BASE_TEXT.color());
		g2d.drawString("L", (int) trackRect.getX(), labelsY);
		g2d.drawString("R", (int) (trackRect.getX() + trackRect.getWidth() - inputSize / 4), labelsY);
	}

	private void paintVertical(final Graphics2D g2d) {
		final int trackWidth = trackWidth();
		final int y = (int) (trackRect.getCenterY() - trackWidth / 2);

		final int x1 = (int) trackRect.getCenterX();
		final int x0 = x1 - trackWidth * 2;

		g2d.setColor(ColorLabel.BASE_BORDER.color());
		g2d.fillRect(x0, y, x1 - x0, trackWidth);
	}

	@Override
	public void paintTrack(final Graphics g) {
		final Graphics2D g2d = (Graphics2D) g;
		super.setupGraphics(g2d);

		if (slider.getOrientation() == JSlider.HORIZONTAL) {
			paintHorizontal(g2d);
		} else {
			paintVertical(g2d);
		}

		super.paintTrack(g);

	}
}
