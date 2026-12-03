package log.charter.gui.components.utils;

import static java.awt.event.KeyEvent.VK_BACK_SPACE;
import static java.awt.event.KeyEvent.VK_DELETE;
import static java.awt.event.KeyEvent.VK_DOWN;
import static java.awt.event.KeyEvent.VK_ENTER;
import static java.awt.event.KeyEvent.VK_ESCAPE;
import static java.awt.event.KeyEvent.VK_LEFT;
import static java.awt.event.KeyEvent.VK_RIGHT;
import static java.awt.event.KeyEvent.VK_UP;
import static java.lang.Math.ceil;
import static log.charter.data.config.GraphicalConfig.inputSize;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.image.BufferedImage;
import java.util.Set;
import java.util.function.Predicate;

import javax.swing.AbstractButton;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;

import log.charter.data.config.Localization.Label;
import log.charter.gui.components.simple.FieldWithLabel;

public class ComponentUtils {
	public enum ConfirmAnswer {
		YES, NO, CANCEL, EXIT;

		public static ConfirmAnswer fromJOptionPaneResult(final int result) {
			return switch (result) {
				case JOptionPane.YES_OPTION -> ConfirmAnswer.YES;
				case JOptionPane.NO_OPTION -> ConfirmAnswer.NO;
				case JOptionPane.CANCEL_OPTION -> ConfirmAnswer.CANCEL;
				default -> ConfirmAnswer.EXIT;
			};
		}
	}

	public static class KeyFilter implements KeyListener {
		private final Predicate<KeyEvent> filter;

		public KeyFilter(final Predicate<KeyEvent> filter) {
			this.filter = filter;
		}

		@Override
		public void keyTyped(final KeyEvent e) {

			if (!filter.test(e)) {
				e.consume();
			}
		}

		@Override
		public void keyPressed(final KeyEvent e) {
			if (!filter.test(e)) {
				e.consume();
			}
		}

		@Override
		public void keyReleased(final KeyEvent e) {
			if (!filter.test(e)) {
				e.consume();
			}
		}
	}

	public static final Set<Integer> editingKeyCodes = Set.of(//
			VK_DELETE, VK_BACK_SPACE, //
			VK_UP, VK_DOWN, VK_LEFT, VK_RIGHT, //
			VK_ESCAPE, VK_ENTER);

	private static boolean isInt(final char c) {
		return (c >= '0' && c <= '9') || c == '-';
	}

	public static final KeyFilter intFilter = new KeyFilter(e -> {
		final char c = e.getKeyChar();
		return isInt(c) || editingKeyCodes.contains(e.getKeyCode());
	});
	public static final KeyFilter numberFilter = new KeyFilter(e -> {
		final char c = e.getKeyChar();
		return isInt(c) || c == '.' || c == ',' || editingKeyCodes.contains(e.getKeyCode());
	});

	public static void setComponentSize(final Component component, final int w, final int h) {
		final Dimension size = new Dimension(w, h);
		component.setMinimumSize(size);
		component.setPreferredSize(size);
		component.setMaximumSize(size);
		component.setSize(size);
	}

	public static void setComponentBounds(final Component component, final int x, final int y, final int w,
			final int h) {
		component.setBounds(x, y, w, h);
		setComponentSize(component, w, h);
	}

	public static void setComponentBoundsWithValidateRepaint(final Component component, final int x, final int y,
			final int w, final int h) {
		setComponentBounds(component, x, y, w, h);
		component.validate();
		component.repaint();
	}

	public static void showPopup(final Component parent, final Label message, final String... messageParams) {
		if (messageParams.length > 0) {
			showPopup(parent, message.label().formatted((Object[]) messageParams));
		} else {
			showPopup(parent, message.label());
		}
	}

	public static int showOptionsPopup(final Component parent, final Label title, final Label message,
			final Label... options) {
		final String[] optionStrings = new String[options.length];
		for (int i = 0; i < options.length; i++) {
			optionStrings[i] = options[i].label();
		}

		return showOptionsPopup(parent, title, message, optionStrings);
	}

	public static int showOptionsPopup(final Component parent, final Label title, final Label message,
			final String... options) {
		if (options.length == 0) {
			return -1;
		}

		return JOptionPane.showOptionDialog(parent, message.label(), title.label(), JOptionPane.OK_CANCEL_OPTION,
				JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
	}

	public static void showPopup(final Component parent, final String message) {
		JOptionPane.showMessageDialog(parent, message);
	}

	public static ConfirmAnswer askYesNo(final Component parent, final Label title, final Label message,
			final Object... messageParams) {
		final String formattedMessage = message.format(messageParams);
		final int result = JOptionPane.showConfirmDialog(parent, formattedMessage, title.label(),
				JOptionPane.YES_NO_OPTION);

		return ConfirmAnswer.fromJOptionPaneResult(result);
	}

	public static ConfirmAnswer askYesNoCancel(final Component parent, final Label title, final Label message,
			final Object... messageParams) {
		String formattedMessage = message.label();
		if (messageParams.length > 0) {
			formattedMessage = formattedMessage.formatted((Object[]) messageParams);
		}
		final int result = JOptionPane.showConfirmDialog(parent, formattedMessage, title.label(),
				JOptionPane.YES_NO_CANCEL_OPTION);

		return ConfirmAnswer.fromJOptionPaneResult(result);
	}

	public static String askForInput(final Component parent, final Label message, final String initialValue) {
		return JOptionPane.showInputDialog(parent, message.label(), initialValue);
	}

	public static class ComponentWithOffset {
		private final Component component;
		private final int offset;

		public ComponentWithOffset(final Component component, final int offset) {
			this.component = component;
			this.offset = offset;
		}

		public void setLocationFor(final int middle) {
			component.setLocation(getX(middle), component.getY());
		}

		public int getX(final int middle) {
			return middle - component.getWidth() / 2 - offset;
		}
	}

	private static void resize(final Container parent, final ComponentWithOffset... components) {
		final Insets insets = parent.getInsets();
		final int w = parent.getWidth() - insets.left - insets.right;
		final int middleX = w / 2;

		for (final ComponentWithOffset component : components) {
			component.setLocationFor(middleX);
		}
	}

	public static float defaultFontSize() {
		return (float) ceil(inputSize * 0.6f);
	}

	public static float defaultTextInputFontSize() {
		return (float) ceil((inputSize - 10) * 0.8);
	}

	public static void setDefaultFontSize(final Component c) {
		if (c.getFont() == null) {
			return;
		}

		final float fontSize = JTextField.class.isAssignableFrom(c.getClass()) ? defaultTextInputFontSize()
				: defaultFontSize();
		c.setFont(c.getFont().deriveFont(fontSize));
	}

	public static void resize(final FieldWithLabel<?> c, final int x, final int y, int labelLength,
			final int inputLength) {
		switch (c.labelPosition) {
			case LEFT:
			case LEFT_CLOSE:
				setComponentBounds(c, x, y, labelLength + inputLength, inputSize);
				setDefaultFontSize(c.label);
				setComponentBounds(c.label, 0, 0, labelLength, inputSize);
				setDefaultFontSize(c.field);
				setComponentBounds(c.field, labelLength, 0, inputLength, inputSize);
				break;
			case LEFT_PACKED:
				setDefaultFontSize(c.label);
				labelLength = c.getTextWidth();
				setComponentBounds(c.label, 0, 0, labelLength, inputSize);
				setDefaultFontSize(c.field);
				setComponentBounds(c.field, labelLength, 0, inputLength, inputSize);
				setComponentBounds(c, x, y, labelLength + inputLength, inputSize);
				break;
			case RIGHT:
			case RIGHT_CLOSE:
				setComponentBounds(c, x, y, labelLength + inputLength, inputSize);
				setDefaultFontSize(c.field);
				setComponentBounds(c.field, 0, 0, inputLength, inputSize);
				setDefaultFontSize(c.label);
				setComponentBounds(c.label, inputLength, 0, labelLength, inputSize);
				break;
			case RIGHT_PACKED:
				setDefaultFontSize(c.field);
				setComponentBounds(c.field, 0, 0, inputLength, inputSize);
				setDefaultFontSize(c.label);
				labelLength = c.getTextWidth();
				setComponentBounds(c.label, inputLength, 0, labelLength, inputSize);
				setComponentBounds(c, x, y, labelLength + inputLength, inputSize);
				break;
			default:
				break;
		}
	}

	public static void resize(final JLabel label, final Component field, final int x, final int y,
			final int labelLength, final int inputLength) {
		setDefaultFontSize(label);
		setComponentBounds(label, x, y, labelLength, inputSize);
		setDefaultFontSize(field);
		setComponentBounds(field, x + labelLength, y, inputLength, inputSize);
	}

	public static void resize(final Component c, final int x, final int y, final int length) {
		resize(c, x, y, length, inputSize);
	}

	public static void resize(final Component c, final int x, final int y, final int length, final int height) {
		setDefaultFontSize(c);
		setComponentBounds(c, x, y, length, height);
	}

	public static void addComponentCenteringOnResize(final Container parent, final ComponentWithOffset... components) {
		parent.addComponentListener(new ComponentListener() {
			@Override
			public void componentShown(final ComponentEvent e) {
				resize(parent, components);
			}

			@Override
			public void componentResized(final ComponentEvent e) {
				resize(parent, components);
			}

			@Override
			public void componentMoved(final ComponentEvent e) {
			}

			@Override
			public void componentHidden(final ComponentEvent e) {
			}
		});

		resize(parent, components);
	}

	public static void setIcon(final JLabel label, final BufferedImage icon) {
		if (icon == null) {
			return;
		}

		label.setText(null);
		label.setIcon(new ImageIcon(icon));
	}

	public static void setIcon(final AbstractButton button, final BufferedImage icon) {
		if (icon == null) {
			return;
		}

		button.setText(null);
		button.setIcon(new ImageIcon(icon));
	}

	public static void addLeftPressListener(final Component component, final Runnable onClick) {
		component.addMouseListener(new MouseListener() {

			@Override
			public void mouseClicked(final MouseEvent e) {
			}

			@Override
			public void mousePressed(final MouseEvent e) {
				if (e.getButton() == MouseEvent.BUTTON1) {
					onClick.run();
				}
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
		});
	}

	public static void addRightPressListener(final Component component, final Runnable onClick) {
		component.addMouseListener(new MouseListener() {

			@Override
			public void mouseClicked(final MouseEvent e) {
			}

			@Override
			public void mousePressed(final MouseEvent e) {
				if (e.getButton() == MouseEvent.BUTTON3) {
					onClick.run();
				}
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
		});
	}
}
