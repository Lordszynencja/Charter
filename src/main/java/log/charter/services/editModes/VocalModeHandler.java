package log.charter.services.editModes;

import log.charter.data.ChartData;
import log.charter.data.song.position.FractionalPosition;
import log.charter.data.song.position.fractional.IConstantFractionalPositionWithEnd.ConstantFractionalPositionWithEnd;
import log.charter.data.types.PositionType;
import log.charter.data.undoSystem.UndoSystem;
import log.charter.gui.ChartPanel;
import log.charter.gui.CharterFrame;
import log.charter.gui.components.tabs.selectionEditor.CurrentSelectionEditor;
import log.charter.gui.panes.songEdits.VocalPane;
import log.charter.services.data.ChartItemsHandler;
import log.charter.services.data.fixers.ArrangementFixer;
import log.charter.services.data.selection.SelectionManager;
import log.charter.services.editModes.EditMode.EditPlace;
import log.charter.services.mouseAndKeyboard.ChartPanelMouseButtonPressReleaseHandler.MouseButtonPressReleaseData;

public class VocalModeHandler implements ModeHandler {
	private static final long scrollTimeoutForUndo = 1000;

	private ArrangementFixer arrangementFixer;
	private ChartData chartData;
	private ChartItemsHandler chartItemsHandler;
	private CharterFrame charterFrame;
	private CurrentSelectionEditor currentSelectionEditor;
	private SelectionManager selectionManager;
	private UndoSystem undoSystem;

	private long lastScrollTime = -scrollTimeoutForUndo;

	@Override
	public void rightClick(final ChartPanel chartPanel, final MouseButtonPressReleaseData clickData) {
		if (clickData.pressHighlight.type != PositionType.VOCAL) {
			return;
		}

		if (clickData.pressHighlight.vocal != null) {
			undoSystem.addUndo(chartPanel.editPlace());

			selectionManager.clear();
			chartData.vocals(chartPanel.editPlace()).removeNote(clickData.pressHighlight.id);
			return;
		}

		final FractionalPosition position = clickData.pressHighlight.toFraction(chartData.beats()).position();
		final FractionalPosition endPosition = chartData.beats().getMinEndPositionAfter(position)
				.toFraction(chartData.beats()).position();
		new VocalPane(new ConstantFractionalPositionWithEnd(position, endPosition), arrangementFixer, chartData,
				charterFrame, selectionManager, undoSystem, chartPanel.editPlace());
	}

	@Override
	public void changeLength(final EditPlace editPlace, final int change) {
		if (System.currentTimeMillis() - lastScrollTime > scrollTimeoutForUndo) {
			undoSystem.addUndo(editPlace);
		}

		chartItemsHandler.changePositionsWithLengthsByGrid(
				selectionManager.getSelectedElements(editPlace, PositionType.VOCAL), chartData.vocals().vocals, change);

		currentSelectionEditor.selectionChanged(false);
		lastScrollTime = System.currentTimeMillis();
	}

	@Override
	public void handleNumber(final ChartPanel chartPanel, final int number) {
	}

	@Override
	public void clearNumbers() {
	}
}
