package log.charter.services.editModes;

import log.charter.gui.ChartPanel;
import log.charter.services.editModes.EditMode.EditPlace;
import log.charter.services.mouseAndKeyboard.ChartPanelMouseButtonPressReleaseHandler.MouseButtonPressReleaseData;

public class EmptyModeHandler implements ModeHandler {
	@Override
	public void rightClick(final ChartPanel chartPanel, final MouseButtonPressReleaseData clickData) {
	}

	@Override
	public void changeLength(final EditPlace editPlace, final int change) {
	}

	@Override
	public void handleNumber(final ChartPanel chartPanel, final int number) {
	}

	@Override
	public void clearNumbers() {
	}
}
