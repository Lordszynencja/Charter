package log.charter.services.mouseAndKeyboard;

import static log.charter.util.CollectionUtils.contains;
import static log.charter.util.CollectionUtils.map;
import static log.charter.util.ScalingUtils.xToPosition;

import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.util.List;

import log.charter.data.ChartData;
import log.charter.data.song.notes.ChordOrNote;
import log.charter.data.song.position.fractional.IConstantFractionalPosition;
import log.charter.data.song.position.time.Position;
import log.charter.data.song.position.virtual.IVirtualConstantPosition;
import log.charter.data.song.position.virtual.IVirtualPosition;
import log.charter.data.song.position.virtual.IVirtualPositionWithEnd;
import log.charter.data.types.PositionType;
import log.charter.data.undoSystem.UndoSystem;
import log.charter.gui.ChartPanel;
import log.charter.gui.CharterFrame;
import log.charter.gui.components.simple.ChartMap;
import log.charter.gui.panes.songEdits.VocalPane;
import log.charter.io.Logger;
import log.charter.services.ActionHandler;
import log.charter.services.CharterContext;
import log.charter.services.CharterContext.Initiable;
import log.charter.services.data.BeatsService;
import log.charter.services.data.ChartTimeHandler;
import log.charter.services.data.fixers.ArrangementFixer;
import log.charter.services.data.selection.Selection;
import log.charter.services.data.selection.SelectionManager;
import log.charter.services.editModes.ModeManager;
import log.charter.services.mouseAndKeyboard.ChartPanelMouseButtonPressReleaseHandler.MouseButtonPressReleaseData;

public class ChartPanelMouseHandler implements Initiable, MouseListener, MouseMotionListener, MouseWheelListener {
	private final ChartPanel parentChartPanel;
	public final ChartPanelMouseButtonPressReleaseHandler mouseButtonPressReleaseHandler;

	private ActionHandler actionHandler;
	private ArrangementFixer arrangementFixer;
	private BeatsService beatsService;
	private ChartData chartData;
	private CharterContext charterContext;
	private CharterFrame charterFrame;
	private ChartMap chartMap;
	private ChartTimeHandler chartTimeHandler;
	private KeyboardHandler keyboardHandler;
	private ModeManager modeManager;
	private SelectionManager selectionManager;
	private UndoSystem undoSystem;

	private boolean pressCancelsRelease = false;
	private boolean releaseCancelled = false;
	private int mouseX = -1;
	private int mouseY = -1;
	private long lastLeftClickTime = 0;
	private Integer lastClickId = null;

	public ChartPanelMouseHandler(final ChartPanel parentChartPanel) {
		this.parentChartPanel = parentChartPanel;
		mouseButtonPressReleaseHandler = new ChartPanelMouseButtonPressReleaseHandler(parentChartPanel);
	}

	@Override
	public void init() {
		charterContext.initObject(mouseButtonPressReleaseHandler);
	}

	/*
	 * invoked only when it wasn't dragged
	 */
	@Override
	public void mouseClicked(final MouseEvent e) {
		mouseMoved(e);

		if (releaseCancelled) {
			pressCancelsRelease = false;
			return;
		}
	}

	@Override
	public void mouseEntered(final MouseEvent e) {
		mouseMoved(e);
	}

	@Override
	public void mouseExited(final MouseEvent e) {
		mouseMoved(e);
	}

	@Override
	public void mousePressed(final MouseEvent e) {
		Logger.debug("Mouse pressed, key: " + e.getButton() + ", position: (" + e.getX() + "," + e.getY() + ")");

		try {
			if (e.getComponent() != null) {
				e.getComponent().requestFocus();
			}

			mouseMoved(e);

			if (chartData.isEmpty) {
				return;
			}

			cancelAllActions();
			if (pressCancelsRelease) {
				releaseCancelled = true;
				return;
			} else {
				pressCancelsRelease = true;
				releaseCancelled = false;
			}

			mouseButtonPressReleaseHandler.press(e);
		} catch (final Exception ex) {
			Logger.error("Exception on mouse pressed", ex);
		}
	}

	private void leftClickGuitar(final MouseButtonPressReleaseData clickData) {
		if (clickData.pressHighlight.specialType != null) {
			chartTimeHandler.nextFractionalTime(clickData.pressHighlight.asConstantFraction());
			return;
		}
		if (!clickData.isXDrag() || keyboardHandler.scrollLock()) {
			selectionManager.click(parentChartPanel.editPlace(), clickData, keyboardHandler.ctrl(),
					keyboardHandler.shift());
			return;
		}

		if (clickData.pressHighlight.type == PositionType.EVENT_POINT) {
			dragPositions(PositionType.EVENT_POINT, clickData, chartData.eventPoints(parentChartPanel.editPlace()));
		}
		if (clickData.pressHighlight.type == PositionType.TONE_CHANGE) {
			dragPositions(PositionType.TONE_CHANGE, clickData, chartData.toneChanges(parentChartPanel.editPlace()));
		}
		if (clickData.pressHighlight.type == PositionType.FHP) {
			dragPositions(PositionType.FHP, clickData, chartData.fhps(parentChartPanel.editPlace()));
		}
		if (clickData.pressHighlight.type == PositionType.GUITAR_NOTE) {
			dragSounds(clickData, chartData.sounds(parentChartPanel.editPlace()));
		}
		if (clickData.pressHighlight.type == PositionType.HAND_SHAPE) {
			dragPositionsWithLength(PositionType.HAND_SHAPE, clickData,
					chartData.handShapes(parentChartPanel.editPlace()));
		}
	}

	private void leftClickShowlights(final MouseButtonPressReleaseData clickData) {
		if (!clickData.isXDrag() || keyboardHandler.scrollLock()) {
			selectionManager.click(parentChartPanel.editPlace(), clickData, keyboardHandler.ctrl(),
					keyboardHandler.shift());
		} else if (clickData.pressHighlight.type == PositionType.SHOWLIGHT) {
			dragPositions(PositionType.SHOWLIGHT, clickData, chartData.showlights());
		}
	}

	private void leftClickVocals(final MouseButtonPressReleaseData clickData, final boolean isDoubleClick) {
		if (!clickData.isXDrag() || keyboardHandler.scrollLock()) {
			selectionManager.click(parentChartPanel.editPlace(), clickData, keyboardHandler.ctrl(),
					keyboardHandler.shift());
		} else if (clickData.pressHighlight.type == PositionType.VOCAL) {
			dragPositionsWithLength(PositionType.VOCAL, clickData,
					chartData.vocals(parentChartPanel.editPlace()).vocals);
		}

		if (isDoubleClick && clickData.pressHighlight.vocal != null) {
			new VocalPane(clickData.pressHighlight.id, clickData.pressHighlight.vocal, chartData, charterFrame,
					selectionManager, undoSystem, parentChartPanel.editPlace());
		}
	}

	private boolean isLeftDoubleClick(final MouseButtonPressReleaseData clickData) {
		return lastClickId != null && lastClickId.equals(clickData.pressHighlight.id) //
				&& System.currentTimeMillis() - lastLeftClickTime < 300;
	}

	private void dragTempo(final MouseButtonPressReleaseData clickData) {
		final double to = xToPosition(clickData.releasePosition.x, chartTimeHandler.time());
		beatsService.dragTempo(chartData.songChart.beatsMap, parentChartPanel, clickData.pressHighlight, to);
	}

	private void handleClick(final MouseButtonPressReleaseData clickData) {
		switch (clickData.button) {
			case LEFT_BUTTON:
				final boolean doubleClick = isLeftDoubleClick(clickData);
				lastLeftClickTime = System.currentTimeMillis();
				lastClickId = clickData.pressHighlight.id;

				switch (parentChartPanel.editPlace().editMode) {
					case GUITAR -> leftClickGuitar(clickData);
					case TEMPO_MAP -> dragTempo(clickData);
					case SHOWLIGHTS -> leftClickShowlights(clickData);
					case VOCALS -> leftClickVocals(clickData, doubleClick);
					default -> {}
				}
				break;
			case RIGHT_BUTTON:
				modeManager.getHandler(parentChartPanel.editPlace().editMode).rightClick(parentChartPanel, clickData);
				break;
			default:
				break;
		}
	}

	@Override
	public void mouseReleased(final MouseEvent e) {
		Logger.debug("Mouse released, key: " + e.getButton() + ", position: (" + e.getX() + "," + e.getY() + ")");

		try {
			mouseMoved(e);

			if (chartData.isEmpty) {
				return;
			}

			pressCancelsRelease = false;
			if (releaseCancelled) {
				return;
			}

			final MouseButtonPressReleaseData clickData = mouseButtonPressReleaseHandler.release(e);
			if (clickData == null) {
				return;
			}

			handleClick(clickData);

			mouseButtonPressReleaseHandler.remove(e);
			cancelAllActions();
			actionHandler.clearNumbers();

			chartMap.redraw();
		} catch (final Exception ex) {
			Logger.error("Exception on mouse released", ex);
		}
	}

	private void reselectDraggedPositions(final PositionType type,
			final List<? extends IVirtualConstantPosition> moved) {
		selectionManager.clear();
		selectionManager.addSelectionForPositions(parentChartPanel.editPlace(), type, moved);
	}

	private IVirtualConstantPosition findGridPositionClosestToX(final int x) {
		return chartData.beats().getPositionFromGridClosestTo(new Position(xToPosition(x, chartTimeHandler.time())));
	}

	private <T extends IVirtualPosition> void dragPositions(final PositionType type,
			final MouseButtonPressReleaseData clickData, final List<T> allPositions) {
		if (!clickData.pressHighlight.existingPosition) {
			return;
		}

		List<Selection<T>> selectedPositions = selectionManager.<T>accessor(parentChartPanel.editPlace(), type)
				.getSelectedWithTemporary(parentChartPanel);

		if (!contains(selectedPositions, s -> s.id == clickData.pressHighlight.id)) {
			selectionManager.clear();
			selectionManager.addSelection(parentChartPanel.editPlace(), type, clickData.pressHighlight.id);
			selectedPositions = selectionManager.<T>accessor(parentChartPanel.editPlace(), type)//
					.getSelectedWithTemporary(parentChartPanel);
		}
		if (selectedPositions.isEmpty()) {
			return;
		}

		final List<T> positions = map(selectedPositions, p -> p.selectable);
		undoSystem.addUndo(parentChartPanel.editPlace());

		final IConstantFractionalPosition dragFrom = clickData.pressHighlight.toFraction(chartData.beats());
		final IConstantFractionalPosition dragTo = findGridPositionClosestToX(clickData.releasePosition.x)
				.toFraction(chartData.beats());

		chartData.beats().movePositions(positions, dragFrom.movementTo(dragTo));

		allPositions.sort(IVirtualConstantPosition.comparator(chartData.beats()));

		reselectDraggedPositions(type, positions);
	}

	private <T extends IVirtualPositionWithEnd> void dragPositionsWithLength(final PositionType type,
			final MouseButtonPressReleaseData clickData, final List<T> allPositions) {
		if (!clickData.pressHighlight.existingPosition) {
			return;
		}

		List<Selection<T>> selectedPositions = selectionManager
				.<T>accessor(parentChartPanel.editPlace(), clickData.pressHighlight.type)//
				.getSelectedWithTemporary(parentChartPanel);

		if (!contains(selectedPositions, s -> s.id == clickData.pressHighlight.id)) {
			selectionManager.clear();
			selectionManager.addSelection(parentChartPanel.editPlace(), clickData.pressHighlight.type,
					clickData.pressHighlight.id);
			selectedPositions = selectionManager
					.<T>accessor(parentChartPanel.editPlace(), clickData.pressHighlight.type)//
					.getSelectedWithTemporary(parentChartPanel);
		}
		if (selectedPositions.isEmpty()) {
			return;
		}

		final List<T> positions = map(selectedPositions, p -> p.selectable);

		undoSystem.addUndo(parentChartPanel.editPlace());

		final IConstantFractionalPosition dragFrom = clickData.pressHighlight.toFraction(chartData.beats());
		final IConstantFractionalPosition dragTo = findGridPositionClosestToX(clickData.releasePosition.x)
				.toFraction(chartData.beats());
		chartData.beats().movePositions(positions, dragFrom.movementTo(dragTo));

		allPositions.sort(IVirtualConstantPosition.comparator(chartData.beats()));

		arrangementFixer.fixLengths(allPositions);

		reselectDraggedPositions(type, positions);
	}

	private void dragSounds(final MouseButtonPressReleaseData clickData, final List<ChordOrNote> allPositions) {
		if (!clickData.pressHighlight.existingPosition) {
			return;
		}

		List<Selection<ChordOrNote>> selectedPositions = selectionManager
				.<ChordOrNote>accessor(parentChartPanel.editPlace(), clickData.pressHighlight.type)
				.getSelectedWithTemporary(parentChartPanel);

		if (!contains(selectedPositions, s -> s.id == clickData.pressHighlight.id)) {
			selectionManager.clear();
			selectionManager.addSelection(parentChartPanel.editPlace(), clickData.pressHighlight.type,
					clickData.pressHighlight.id);
			selectedPositions = selectionManager
					.<ChordOrNote>accessor(parentChartPanel.editPlace(), clickData.pressHighlight.type)//
					.getSelectedWithTemporary(parentChartPanel);
		}
		if (selectedPositions.isEmpty()) {
			return;
		}

		final List<ChordOrNote> positions = map(selectedPositions, p -> (ChordOrNote) p.selectable);
		undoSystem.addUndo(parentChartPanel.editPlace());

		final IConstantFractionalPosition dragFrom = clickData.pressHighlight.toFraction(chartData.beats());
		final IConstantFractionalPosition dragTo = findGridPositionClosestToX(clickData.releasePosition.x)
				.toFraction(chartData.beats());

		chartData.beats().moveSounds(positions, dragFrom.movementTo(dragTo));

		allPositions.sort(IConstantFractionalPosition::compareTo);

		arrangementFixer.fixNoteLengths(allPositions);

		reselectDraggedPositions(PositionType.GUITAR_NOTE, positions);
	}

	@Override
	public void mouseDragged(final MouseEvent e) {
		mouseMoved(e);
	}

	@Override
	public void mouseMoved(final MouseEvent e) {
		mouseX = e.getX();
		mouseY = e.getY();
	}

	public int getMouseX() {
		return mouseX;
	}

	public int getMouseY() {
		return mouseY;
	}

	public PositionType getMouseHoverPositionType() {
		return PositionType.fromY(chartData, parentChartPanel.editPlace(), mouseY);
	}

	public void cancelAllActions() {
		mouseButtonPressReleaseHandler.clear();
	}

	private void firstMouseWheelMoved(int change) {
		if (keyboardHandler.ctrl()) {
			if (keyboardHandler.shift()) {
				change *= 16;
			}
			actionHandler.changeZoom(change);
		} else {
			if (keyboardHandler.shift()) {
				change *= 4;
			}
			actionHandler.changeLength(parentChartPanel.editPlace(), change);
		}

		chartMap.redraw();
	}

	private void secondMouseWheelMoved(int change) {
		change *= 100;
		if (keyboardHandler.ctrl()) {
			change /= 10;
		}
		if (keyboardHandler.shift()) {
			change *= 10;
		}

		chartTimeHandler.nextTime(chartTimeHandler.time() + change);
	}

	@Override
	public void mouseWheelMoved(final MouseWheelEvent e) {
		final int change = -e.getWheelRotation();
		Logger.debug("Mouse wheel " + e.getButton() + " moved, rotation: " + change);

		switch (e.getButton()) {
			case 0:
				firstMouseWheelMoved(change);
				break;
			case 1:
				secondMouseWheelMoved(change);
				break;
			default:
				break;
		}
	}
}
